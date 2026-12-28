package com.example.kurireview.di

import android.content.Context
import com.example.kurireview.data.local.TokenManager
import com.example.kurireview.data.remote.AnimeApiService
import com.example.kurireview.data.remote.GenreApiService
import com.example.kurireview.data.remote.RetrofitClient
import com.example.kurireview.data.repository.AuthRepository
import com.example.kurireview.data.repository.CatalogRepository
import com.example.kurireview.data.repository.ReviewRepository
import com.example.kurireview.data.repository.AdminAnimeRepository
import com.example.kurireview.data.remote.AdminAnimeApiService
import com.example.kurireview.data.remote.AdminOtherApiService
import com.example.kurireview.data.remote.StudioApiService
import com.example.kurireview.data.repository.AdminAnimeOptionsRepository
import com.example.kurireview.data.remote.ReviewApiService
import com.example.kurireview.data.repository.WatchlistRepository
import com.example.kurireview.data.remote.WatchlistApiService

class AppContainer(context: Context) {

    val tokenManager = TokenManager(
        context.applicationContext
    )

    val retrofitClient = RetrofitClient(tokenManager)

    val publicAuthApi = retrofitClient.publicAuthApi
    val authApi = retrofitClient.authApi

    val authRepository = AuthRepository(
        publicApi = publicAuthApi,
        authApi = authApi,
        tokenManager = tokenManager
    )

    val animeApi: AnimeApiService =
        retrofitClient.authenticatedRetrofit.create(
            AnimeApiService::class.java
        )

    val genreApi: GenreApiService =
        retrofitClient.authenticatedRetrofit.create(
            GenreApiService::class.java
        )

    val catalogRepository = CatalogRepository(
        animeApi = animeApi,
        genreApi = genreApi
    )

    val watchlistApi: WatchlistApiService =
        retrofitClient.authenticatedRetrofit.create(
            WatchlistApiService::class.java
        )

    val watchlistRepository = WatchlistRepository(
        api = watchlistApi
    )

    val reviewApi: ReviewApiService =
        retrofitClient.authenticatedRetrofit.create(
            ReviewApiService::class.java
        )

    val reviewRepository = ReviewRepository(
        api = reviewApi
    )

    val adminAnimeApi: AdminAnimeApiService =
        retrofitClient.authenticatedRetrofit.create(
            AdminAnimeApiService::class.java
        )

    val adminAnimeRepository = AdminAnimeRepository(
        api = adminAnimeApi
    )

    val studioApi: StudioApiService =
        retrofitClient.authenticatedRetrofit.create(
            StudioApiService::class.java
        )

    val adminAnimeOptionsRepository = AdminAnimeOptionsRepository(
        catalogRepository = catalogRepository,
        studioApi = studioApi
    )

    val adminOtherApi: AdminOtherApiService =
        retrofitClient.authenticatedRetrofit.create(
            AdminOtherApiService::class.java
        )
}