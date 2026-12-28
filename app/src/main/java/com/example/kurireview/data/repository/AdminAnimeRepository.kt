package com.example.kurireview.data.repository

import com.example.kurireview.data.model.AdminAnimeRequest
import com.example.kurireview.data.model.Anime
import com.example.kurireview.data.model.ApiResponse
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.remote.AdminAnimeApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class AdminAnimeRepository(
    private val api: AdminAnimeApiService
) {

    suspend fun getAnimeList(
        search: String = ""
    ): ApiResult<List<Anime>> = safeCall {
        parseResponse(
            api.getAnimeList(
                search.trim().takeIf { it.isNotEmpty() }
            )
        )
    }

    suspend fun getAnimeDetail(
        animeId: String
    ): ApiResult<Anime> = safeCall {
        parseResponse(api.getAnimeDetail(animeId))
    }

    suspend fun createAnime(
        request: AdminAnimeRequest
    ): ApiResult<Anime> {
        validate(request)?.let {
            return ApiResult.Error(it)
        }

        return safeCall {
            parseResponse(api.createAnime(request))
        }
    }

    suspend fun updateAnime(
        animeId: String,
        request: AdminAnimeRequest
    ): ApiResult<Anime> {
        validate(request)?.let {
            return ApiResult.Error(it)
        }

        return safeCall {
            parseResponse(
                api.updateAnime(animeId, request)
            )
        }
    }

    suspend fun deleteAnime(
        animeId: String
    ): ApiResult<Anime> = safeCall {
        parseResponse(api.deleteAnime(animeId))
    }

    private fun validate(
        request: AdminAnimeRequest
    ): String? {
        if (
            request.title.isBlank() ||
            request.title.length > 200
        ) {
            return "Judul anime wajib diisi, maksimal 200 karakter."
        }

        if (
            request.genreId.isBlank() ||
            request.genreId.toLongOrNull()?.let { it <= 0L } != false
        ) {
            return "Pilih genre anime yang valid."
        }

        if (
            !request.studioId.isNullOrBlank() &&
            request.studioId.toLongOrNull()?.let { it <= 0L } != false
        ) {
            return "Studio tidak valid."
        }

        if (
            request.seasonYear != null &&
            request.seasonYear !in 1..9999
        ) {
            return "Tahun anime harus antara 1 sampai 9999."
        }

        if (
            request.airingStatus.isBlank() ||
            request.airingStatus.length > 30
        ) {
            return "Status tayang wajib diisi, maksimal 30 karakter."
        }

        if (
            request.synopsis != null &&
            request.synopsis.length > 50000
        ) {
            return "Sinopsis maksimal 50000 karakter."
        }

        return null
    }

    private fun <T> parseResponse(
        response: Response<ApiResponse<T>>
    ): ApiResult<T> {
        val body = response.body()

        if (
            response.isSuccessful &&
            body?.success == true &&
            body.data != null
        ) {
            return ApiResult.Success(body.data)
        }

        val errorMessage = try {
            response.errorBody()?.use { errorBody ->
                JSONObject(errorBody.string())
                    .optString("message")
                    .takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            null
        }

        return ApiResult.Error(
            message = errorMessage
                ?: body?.message
                ?: "Operasi anime gagal (${response.code()})",
            code = response.code()
        )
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
                "Tidak dapat terhubung ke server."
            )
        } catch (_: Exception) {
            ApiResult.Error(
                "Terjadi kesalahan saat mengelola anime."
            )
        }
    }
}