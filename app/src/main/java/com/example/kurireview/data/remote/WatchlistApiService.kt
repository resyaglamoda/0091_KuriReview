package com.example.kurireview.data.remote

import com.example.kurireview.data.model.ApiResponse
import com.example.kurireview.data.model.WatchlistItem
import com.example.kurireview.data.model.AddWatchlistRequest
import com.example.kurireview.data.model.UpdateWatchlistRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface WatchlistApiService {

    @GET("watchlist")
    suspend fun getWatchlist(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<WatchlistItem>>>

    @GET("watchlist/items/{id}")
    suspend fun getItem(
        @Path("id") itemId: String
    ): Response<ApiResponse<WatchlistItem>>

    @POST("watchlist/items")
    suspend fun addItem(
        @Body request: AddWatchlistRequest
    ): Response<ApiResponse<WatchlistItem>>

    @PUT("watchlist/items/{id}")
    suspend fun updateItem(
        @Path("id") itemId: String,
        @Body request: UpdateWatchlistRequest
    ): Response<ApiResponse<WatchlistItem>>

    @DELETE("watchlist/items/{id}")
    suspend fun deleteItem(
        @Path("id") itemId: String
    ): Response<ApiResponse<WatchlistItem>>
}