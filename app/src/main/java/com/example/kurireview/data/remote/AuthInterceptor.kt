package com.example.kurireview.data.remote

import com.example.kurireview.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val originalRequest = chain.request()

        val accessToken = tokenManager.getAccessToken()

        val request = originalRequest.newBuilder()
            .apply {
                if (!accessToken.isNullOrBlank()) {
                    header(
                        "Authorization",
                        "Bearer $accessToken"
                    )
                }
            }
            .build()

        return chain.proceed(request)
    }
}