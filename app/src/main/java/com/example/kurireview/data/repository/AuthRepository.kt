package com.example.kurireview.data.repository

import com.example.kurireview.data.local.TokenManager
import com.example.kurireview.data.model.*
import com.example.kurireview.data.remote.AuthApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class AuthRepository(
    private val publicApi: AuthApiService,
    private val authApi: AuthApiService,
    private val tokenManager: TokenManager
) {

    private val authMutex = Mutex()

    suspend fun login(
        email: String,
        password: String
    ): ApiResult<User> = authMutex.withLock {

        safeCall {

            val response = publicApi.login(
                LoginRequest(
                    email.trim(),
                    password
                )
            )

            val body = response.body()
            val data = body?.data

            if (response.isSuccessful &&
                body?.success == true &&
                data != null
            ) {

                tokenManager.saveTokens(
                    data.accessToken,
                    data.refreshToken
                )

                ApiResult.Success(data.user)

            } else {
                responseError(response)
            }
        }
    }

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): ApiResult<User> = authMutex.withLock {

        safeCall {

            val response = publicApi.register(
                RegisterRequest(
                    name.trim(),
                    email.trim(),
                    password
                )
            )

            val body = response.body()
            val user = body?.data

            if (response.isSuccessful &&
                body?.success == true &&
                user != null
            ) {
                ApiResult.Success(user)
            } else {
                responseError(response)
            }
        }
    }

    suspend fun getProfile(): ApiResult<User> =
        authMutex.withLock {

            safeCall {

                if (!tokenManager.hasSession()) {
                    return@safeCall ApiResult.Error(
                        "Silakan login terlebih dahulu",
                        401
                    )
                }

                val response = authApi.getProfile()
                val body = response.body()
                val user = body?.data

                if (response.isSuccessful &&
                    body?.success == true &&
                    user != null
                ) {
                    ApiResult.Success(user)
                } else {
                    responseError(response)
                }
            }
        }

    suspend fun hasSession(): Boolean =
        withContext(Dispatchers.IO) {
            tokenManager.hasSession()
        }

    suspend fun logout(): ApiResult<Unit> =
        authMutex.withLock {

            safeCall {

                val refreshToken =
                    synchronized(tokenManager) {

                        val token =
                            tokenManager.getRefreshToken()

                        tokenManager.clearTokens()

                        token
                    }

                if (refreshToken == null) {
                    return@safeCall ApiResult.Success(Unit)
                }

                val response = publicApi.logout(
                    RefreshRequest(refreshToken)
                )

                if (response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    ApiResult.Success(Unit)
                } else if (response.code() == 401) {
                    response.errorBody()?.close()
                    ApiResult.Success(Unit)
                } else {
                    responseError(response)
                }
            }
        }

    private suspend fun <T> safeCall(
        block: suspend () -> ApiResult<T>
    ): ApiResult<T> = withContext(Dispatchers.IO) {

        try {
            block()
        } catch (error: CancellationException) {
            throw error
        } catch (_: IOException) {
            ApiResult.Error(
                "Tidak dapat terhubung ke server. Periksa koneksi."
            )
        } catch (_: Exception) {
            ApiResult.Error(
                "Terjadi kesalahan. Silakan coba kembali."
            )
        }
    }

    private fun responseError(
        response: Response<*>
    ): ApiResult.Error {

        val message = try {

            val raw = response.errorBody()?.use {
                it.string()
            }

            if (raw.isNullOrBlank()) {
                null
            } else {
                JSONObject(raw)
                    .optString("message")
                    .takeIf { it.isNotBlank() }
            }

        } catch (_: Exception) {
            null
        }

        return ApiResult.Error(
            message = message
                ?: "Permintaan gagal (${response.code()})",
            code = response.code()
        )
    }
}