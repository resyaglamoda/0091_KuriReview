package com.example.kurireview.data.repository

import com.example.kurireview.data.model.AddWatchlistRequest
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.model.UpdateWatchlistRequest
import com.example.kurireview.data.model.WatchStatus
import com.example.kurireview.data.model.WatchlistItem
import com.example.kurireview.data.remote.WatchlistApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class WatchlistRepository(
    private val api: WatchlistApiService
) {

    suspend fun getWatchlist(
        search: String = "",
        status: String? = null
    ): ApiResult<List<WatchlistItem>> = safeCall {

        val response = api.getWatchlist(
            search = search.trim().takeIf { it.isNotEmpty() },
            status = status
        )

        parseResponse(response)
    }

    suspend fun getItem(
        itemId: String
    ): ApiResult<WatchlistItem> = safeCall {

        parseResponse(api.getItem(itemId))
    }

    suspend fun addAnime(
        animeId: String,
        status: String = WatchStatus.PLAN_TO_WATCH
    ): ApiResult<WatchlistItem> = safeCall {

        require(status in WatchStatus.all) {
            "Status watchlist tidak valid"
        }

        parseResponse(
            api.addItem(
                AddWatchlistRequest(
                    animeId = animeId,
                    watchStatus = status
                )
            )
        )
    }

    suspend fun updateStatus(
        itemId: String,
        status: String
    ): ApiResult<WatchlistItem> = safeCall {

        require(status in WatchStatus.all) {
            "Status watchlist tidak valid"
        }

        parseResponse(
            api.updateItem(
                itemId = itemId,
                request = UpdateWatchlistRequest(status)
            )
        )
    }

    suspend fun removeAnime(
        itemId: String
    ): ApiResult<WatchlistItem> = safeCall {

        parseResponse(api.deleteItem(itemId))
    }

    private fun <T> parseResponse(
        response: Response<com.example.kurireview.data.model.ApiResponse<T>>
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
                ?: "Watchlist request failed (${response.code()})",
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
                "Terjadi kesalahan pada Watchlist."
            )
        }
    }
}