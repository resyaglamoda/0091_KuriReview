package com.example.kurireview.data.remote

import com.example.kurireview.data.local.TokenManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitClient(
    tokenManager: TokenManager
) {

    private fun createClientBuilder():
        OkHttpClient.Builder {

        return OkHttpClient.Builder()
            .connectTimeout(
                ApiConfig.CONNECT_TIMEOUT,
                TimeUnit.SECONDS
            )
            .readTimeout(
                ApiConfig.READ_TIMEOUT,
                TimeUnit.SECONDS
            )
            .writeTimeout(
                ApiConfig.WRITE_TIMEOUT,
                TimeUnit.SECONDS
            )
            .followRedirects(false)
            .followSslRedirects(false)
    }

    // Client publik untuk login, register, refresh, logout.
    private val publicClient =
        createClientBuilder()
            .retryOnConnectionFailure(false)
            .build()

    private val publicRetrofit =
        createRetrofit(publicClient)

    val publicAuthApi: AuthApiService =
        publicRetrofit.create(
            AuthApiService::class.java
        )

    // Client untuk endpoint yang membutuhkan JWT.
    private val authenticatedClient =
        createClientBuilder()
            .addInterceptor(
                AuthInterceptor(tokenManager)
            )
            .authenticator(
                TokenAuthenticator(
                    tokenManager,
                    publicAuthApi
                )
            )
            .build()

    val authenticatedRetrofit: Retrofit =
        createRetrofit(authenticatedClient)

    val authApi: AuthApiService =
        authenticatedRetrofit.create(
            AuthApiService::class.java
        )

    private fun createRetrofit(
        client: OkHttpClient
    ): Retrofit {

        return Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }
}