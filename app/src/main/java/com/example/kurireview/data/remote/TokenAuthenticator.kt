package com.example.kurireview.data.remote

import com.example.kurireview.data.local.TokenManager
import com.example.kurireview.data.model.RefreshRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: AuthApiService
) : Authenticator {

    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {

        // Mencegah refresh tanpa batas.
        if (responseCount(response) >= 2) {
            return null
        }

        val failedAuthorization =
            response.request.header("Authorization")
                ?: return null

        return synchronized(tokenManager) {

            val currentTokens =
                tokenManager.getTokens()
                    ?: return@synchronized null

            val currentAuthorization =
                "Bearer ${currentTokens.accessToken}"

            // Request lain mungkin sudah memperbarui token.
            if (failedAuthorization != currentAuthorization) {

                return@synchronized response.request
                    .newBuilder()
                    .header(
                        "Authorization",
                        currentAuthorization
                    )
                    .build()
            }

            try {

                val refreshResponse = refreshApi.refresh(
                    RefreshRequest(
                        currentTokens.refreshToken
                    )
                ).execute()

                if (!refreshResponse.isSuccessful) {

                    if (refreshResponse.code() in
                        listOf(400, 401, 403)
                    ) {
                        tokenManager.clearTokens()
                    }

                    refreshResponse.errorBody()?.close()

                    return@synchronized null
                }

                val body = refreshResponse.body()

                val newTokens = body?.data

                if (body?.success != true ||
                    newTokens == null
                ) {
                    return@synchronized null
                }

                tokenManager.saveTokens(
                    accessToken = newTokens.accessToken,
                    refreshToken = newTokens.refreshToken
                )

                response.request.newBuilder()
                    .header(
                        "Authorization",
                        "Bearer ${newTokens.accessToken}"
                    )
                    .build()

            } catch (_: IOException) {

                // Gangguan jaringan tidak menghapus sesi.
                null
            }
        }
    }

    private fun responseCount(
        response: Response
    ): Int {

        var count = 1

        var previous = response.priorResponse

        while (previous != null) {
            count++
            previous = previous.priorResponse
        }

        return count
    }
}