package com.example.kurireview.data.repository

import com.example.kurireview.data.model.Anime
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.model.Genre
import com.example.kurireview.data.remote.AnimeApiService
import com.example.kurireview.data.remote.GenreApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class CatalogRepository(
    private val animeApi: AnimeApiService,
    private val genreApi: GenreApiService
) {

    suspend fun getAnime(
        search: String = "",
        genreId: String? = null
    ): ApiResult<List<Anime>> = safeCall {

        val response = animeApi.getAnime(
            search = search.trim().takeIf { it.isNotEmpty() },
            genreId = genreId
        )

        val data = response.body()?.data

        if (
            response.isSuccessful &&
            response.body()?.success == true &&
            data != null
        ) {
            ApiResult.Success(data)
        } else {
            responseError(response)
        }
    }

    suspend fun getAnimeDetail(
        animeId: String
    ): ApiResult<Anime> = safeCall {

        val response = animeApi.getAnimeDetail(animeId)
        val anime = response.body()?.data

        if (
            response.isSuccessful &&
            response.body()?.success == true &&
            anime != null
        ) {
            ApiResult.Success(anime)
        } else {
            responseError(response)
        }
    }

    suspend fun getGenres(): ApiResult<List<Genre>> =
        safeCall {

            val response = genreApi.getGenres()
            val genres = response.body()?.data

            if (
                response.isSuccessful &&
                response.body()?.success == true &&
                genres != null
            ) {
                ApiResult.Success(genres)
            } else {
                responseError(response)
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
                "Unable to connect to the server. Please check your connection."
            )
        } catch (_: Exception) {
            ApiResult.Error(
                "Something went wrong. Please try again."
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
                ?: "Request failed (${response.code()})",
            code = response.code()
        )
    }
}