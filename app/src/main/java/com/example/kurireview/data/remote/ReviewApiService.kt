package com.example.kurireview.data.remote

import com.example.kurireview.data.model.ApiResponse
import com.example.kurireview.data.model.CreateReviewRequest
import com.example.kurireview.data.model.Review
import com.example.kurireview.data.model.UpdateReviewRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ReviewApiService {

    @GET("anime/{id}/reviews")
    suspend fun getAnimeReviews(
        @Path("id") animeId: String,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Review>>>

    @GET("reviews/me")
    suspend fun getMyReviews(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Review>>>

    @GET("reviews/{id}")
    suspend fun getReview(
        @Path("id") reviewId: String
    ): Response<ApiResponse<Review>>

    @POST("anime/{id}/reviews")
    suspend fun createReview(
        @Path("id") animeId: String,
        @Body request: CreateReviewRequest
    ): Response<ApiResponse<Review>>

    @PUT("reviews/{id}")
    suspend fun updateReview(
        @Path("id") reviewId: String,
        @Body request: UpdateReviewRequest
    ): Response<ApiResponse<Review>>

    @DELETE("reviews/{id}")
    suspend fun deleteReview(
        @Path("id") reviewId: String
    ): Response<ApiResponse<Review>>
}