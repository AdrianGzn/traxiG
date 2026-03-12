package com.adriwebicu.deliverygirls.core.network

import com.adriwebicu.deliverygirls.core.auth.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = tokenManager.getToken()

        Timber.d("AuthInterceptor - Token: $token")

        val requestBuilder = originalRequest.newBuilder()

        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
            Timber.d("AuthInterceptor - Header added: Bearer $token")
        } else {
            Timber.d("AuthInterceptor - No token available")
        }

        return chain.proceed(requestBuilder.build())
    }
}