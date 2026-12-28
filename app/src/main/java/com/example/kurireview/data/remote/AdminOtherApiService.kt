package com.example.kurireview.data.remote

import com.google.gson.JsonObject
import retrofit2.Response
import okhttp3.MultipartBody
import retrofit2.http.*

interface AdminOtherApiService {

    @GET("genres")
    suspend fun genres(@Query("search") search: String? = null): Response<JsonObject>

    @POST("admin/genres")
    suspend fun addGenre(@Body body: JsonObject): Response<JsonObject>

    @PUT("admin/genres/{id}")
    suspend fun editGenre(@Path("id") id: String, @Body body: JsonObject): Response<JsonObject>

    @DELETE("admin/genres/{id}")
    suspend fun deleteGenre(@Path("id") id: String): Response<JsonObject>

    @GET("admin/users")
    suspend fun users(@Query("search") search: String? = null): Response<JsonObject>

    @POST("admin/users")
    suspend fun addUser(@Body body: JsonObject): Response<JsonObject>

    @PUT("admin/users/{id}")
    suspend fun editUser(@Path("id") id: String, @Body body: JsonObject): Response<JsonObject>

    @DELETE("admin/users/{id}")
    suspend fun deleteUser(@Path("id") id: String): Response<JsonObject>

    @GET("admin/reviews")
    suspend fun reviews(@Query("search") search: String? = null): Response<JsonObject>

    @PUT("reviews/{id}")
    suspend fun moderateReview(
        @Path("id") id: String,
        @Query("scope") scope: String = "admin",
        @Body body: JsonObject
    ): Response<JsonObject>

    @DELETE("reviews/{id}")
    suspend fun deleteReview(
        @Path("id") id: String,
        @Query("scope") scope: String = "admin"
    ): Response<JsonObject>

    @GET("admin/watchlists")
    suspend fun watchlists(
        @Query("search") search: String? = null
    ): Response<JsonObject>

    @POST("admin/users/{userId}/watchlist/items")
    suspend fun addWatchlist(
        @Path("userId") userId: String,
        @Body body: JsonObject
    ): Response<JsonObject>

    @PUT("watchlist/items/{id}")
    suspend fun editWatchlist(
        @Path("id") id: String,
        @Query("scope") scope: String = "admin",
        @Body body: JsonObject
    ): Response<JsonObject>

    @DELETE("watchlist/items/{id}")
    suspend fun deleteWatchlist(
        @Path("id") id: String,
        @Query("scope") scope: String = "admin"
    ): Response<JsonObject>

    @GET("studios")
    suspend fun studios(): Response<JsonObject>
    @Multipart
    @POST("admin/anime/{id}/poster")
    suspend fun uploadPoster(
        @Path("id") id: String,
        @Part poster: MultipartBody.Part
    ): Response<JsonObject>

    @DELETE("admin/anime/{id}/poster")
    suspend fun removePoster(
        @Path("id") id: String
    ): Response<JsonObject>
}