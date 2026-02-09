package com.adriwebicu.deliverygirls.core.network

import com.adriwebicu.deliverygirls.features.auth.data.model.LoginRequest
import com.adriwebicu.deliverygirls.features.auth.data.model.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}
