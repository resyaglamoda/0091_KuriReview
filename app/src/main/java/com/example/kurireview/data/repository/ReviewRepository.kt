package com.example.kurireview.data.repository

import com.example.kurireview.data.model.ApiResponse
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.model.CreateReviewRequest
import com.example.kurireview.data.model.Review
import com.example.kurireview.data.model.UpdateReviewRequest
import com.example.kurireview.data.remote.ReviewApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class ReviewRepository(
    private val api: ReviewApiService
) {

    suspend fun getAnimeReviews(
        animeId: String,
        search: String = ""
    ): ApiResult<List<Review>> = safeCall {
        parseResponse(
            api.getAnimeReviews(
                animeId = animeId,
                search = search.trim().takeIf { it.isNotEmpty() }
            )
        )
    }

    suspend fun getMyReviews(
        search: String = ""
    ): ApiResult<List<Review>> = safeCall {
        parseResponse(
            api.getMyReviews(
                search = search.trim().takeIf { it.isNotEmpty() }
            )
        )
    }

    suspend fun getReview(
        reviewId: String
    ): ApiResult<Review> = safeCall {
        parseResponse(api.getReview(reviewId))
    }

    suspend fun createReview(
        animeId: String,
        rating: Int,
        reviewText: String
    ): ApiResult<Review> {
        if (rating !in 1..10) {
            return ApiResult.Error("Rating harus 1 sampai 10")
        }
        if (reviewText.length > 10000) {
            return ApiResult.Error("Review maksimal 10000 karakter")
        }

        ReviewTextValidator.error(reviewText)?.let {
            return ApiResult.Error(it)
        }

        return safeCall {
            parseResponse(
                api.createReview(
                    animeId = animeId,
                    request = CreateReviewRequest(
                        rating = rating,
                        reviewText = reviewText.trim()
                            .takeIf { it.isNotEmpty() }
                    )
                )
            )
        }
    }

    suspend fun updateReview(
        reviewId: String,
        rating: Int,
        reviewText: String
    ): ApiResult<Review> {
        if (rating !in 1..10) {
            return ApiResult.Error("Rating harus 1 sampai 10")
        }
        if (reviewText.length > 10000) {
            return ApiResult.Error("Review maksimal 10000 karakter")
        }

        ReviewTextValidator.error(reviewText)?.let {
            return ApiResult.Error(it)
        }

        return safeCall {
            parseResponse(
                api.updateReview(
                    reviewId = reviewId,
                    request = UpdateReviewRequest(
                        rating = rating,
                        reviewText = reviewText.trim()
                            .takeIf { it.isNotEmpty() }
                    )
                )
            )
        }
    }

    suspend fun deleteReview(
        reviewId: String
    ): ApiResult<Review> = safeCall {
        parseResponse(api.deleteReview(reviewId))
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
                ?: "Review request failed (${response.code()})",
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
            ApiResult.Error("Tidak dapat terhubung ke server.")
        } catch (_: Exception) {
            ApiResult.Error("Terjadi kesalahan pada Review.")
        }
    }
}