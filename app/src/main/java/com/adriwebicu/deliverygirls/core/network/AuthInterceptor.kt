package com.adriwebicu.deliverygirls.core.network

import com.adriwebicu.deliverygirls.core.auth.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()

        tokenManager.getToken()?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }

        val response = chain.proceed(requestBuilder.build())

        response.header("Authorization")?.let { header ->
            if (header.startsWith("Bearer ")) {
                tokenManager.saveToken(header.removePrefix("Bearer ").trim())
            }
        }

        return response
    }
}