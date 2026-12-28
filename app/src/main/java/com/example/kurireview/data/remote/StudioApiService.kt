package com.example.kurireview.data.remote

import com.example.kurireview.data.model.ApiResponse
import com.example.kurireview.data.model.Studio
import retrofit2.Response
import retrofit2.http.GET

interface StudioApiService {

    @GET("studios")
    suspend fun getStudios(): Response<ApiResponse<List<Studio>>>
}