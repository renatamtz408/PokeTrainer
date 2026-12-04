package com.example.poketrainer.data.remote

import com.example.poketrainer.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = runBlocking {
            tokenManager.token.first()
        }

        val requestToSend = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(requestToSend)
        val path = originalRequest.url.encodedPath
        if (response.code == 401 && !path.endsWith("/login") && !path.endsWith("/register")) {
            runBlocking { tokenManager.clear() }
        }
        return response
    }
}
