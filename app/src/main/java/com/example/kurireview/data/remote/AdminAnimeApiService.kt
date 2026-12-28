package com.example.kurireview.data.remote

import com.example.kurireview.data.model.AdminAnimeRequest
import com.example.kurireview.data.model.Anime
import com.example.kurireview.data.model.ApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminAnimeApiService {

    @GET("anime")
    suspend fun getAnimeList(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Anime>>>

    @GET("anime/{id}")
    suspend fun getAnimeDetail(
        @Path("id") animeId: String
    ): Response<ApiResponse<Anime>>

    @POST("admin/anime")
    suspend fun createAnime(
        @Body request: AdminAnimeRequest
    ): Response<ApiResponse<Anime>>

    @PUT("admin/anime/{id}")
    suspend fun updateAnime(
        @Path("id") animeId: String,
        @Body request: AdminAnimeRequest
    ): Response<ApiResponse<Anime>>

    @DELETE("admin/anime/{id}")
    suspend fun deleteAnime(
        @Path("id") animeId: String
    ): Response<ApiResponse<Anime>>
}