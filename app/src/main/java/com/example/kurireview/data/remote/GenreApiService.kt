package com.example.kurireview.data.remote

import com.example.kurireview.data.model.ApiResponse
import com.example.kurireview.data.model.Genre
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GenreApiService {

    @GET("genres")
    suspend fun getGenres(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Genre>>>
}