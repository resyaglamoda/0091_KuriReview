package com.example.kurireview.data.remote

import com.example.kurireview.data.model.Anime
import com.example.kurireview.data.model.ApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface AnimeApiService {

    @GET("anime")
    suspend fun getAnime(
        @Query("search") search: String? = null,
        @Query("genreId") genreId: String? = null
    ): Response<ApiResponse<List<Anime>>>

    @GET("anime/{id}")
    suspend fun getAnimeDetail(
        @Path("id") animeId: String
    ): Response<ApiResponse<Anime>>
}