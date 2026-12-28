package com.example.kurireview.data.remote

import com.example.kurireview.data.model.*
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface AuthApiService {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<User>>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    fun refresh(
        @Body request: RefreshRequest
    ): Call<ApiResponse<TokenData>>

    @POST("auth/logout")
    suspend fun logout(
        @Body request: RefreshRequest
    ): Response<ApiResponse<Unit>>

    @GET("users/me")
    suspend fun getProfile(): Response<ApiResponse<User>>
}