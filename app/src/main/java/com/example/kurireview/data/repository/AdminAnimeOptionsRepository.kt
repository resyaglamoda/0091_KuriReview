package com.example.kurireview.data.repository

import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.model.Genre
import com.example.kurireview.data.model.Studio
import com.example.kurireview.data.remote.StudioApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException

class AdminAnimeOptionsRepository(
    private val catalogRepository: CatalogRepository,
    private val studioApi: StudioApiService
) {

    suspend fun getGenres(): ApiResult<List<Genre>> {
        return catalogRepository.getGenres()
    }

    suspend fun getStudios(): ApiResult<List<Studio>> =
        withContext(Dispatchers.IO) {
            try {
                val response = studioApi.getStudios()
                val body = response.body()

                if (
                    response.isSuccessful &&
                    body?.success == true &&
                    body.data != null
                ) {
                    ApiResult.Success(body.data)
                } else {
                    val errorMessage = try {
                        response.errorBody()?.use {
                            JSONObject(it.string())
                                .optString("message")
                                .takeIf(String::isNotBlank)
                        }
                    } catch (_: Exception) {
                        null
                    }

                    ApiResult.Error(
                        message = errorMessage
                            ?: body?.message
                            ?: "Gagal memuat studio (${response.code()})",
                        code = response.code()
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: IOException) {
                ApiResult.Error(
                    "Tidak dapat terhubung ke server."
                )
            } catch (_: Exception) {
                ApiResult.Error(
                    "Terjadi kesalahan saat memuat studio."
                )
            }
        }
}