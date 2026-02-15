package com.adriwebicu.deliverygirls.core.network

import com.adriwebicu.deliverygirls.core.auth.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import android.util.Log

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()

        val token = tokenManager.getToken()
        Log.d("AuthInterceptor", "TOKEN EN INTERCEPTOR: $token")

        token?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }

        return chain.proceed(requestBuilder.build())
    }

}