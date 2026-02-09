package com.adriwebicu.deliverygirls.features.auth.data.repository

import com.adriwebicu.deliverygirls.core.network.AuthApi
import com.adriwebicu.deliverygirls.features.auth.data.model.LoginRequest
import com.adriwebicu.deliverygirls.features.auth.data.model.LoginResponse
import com.adriwebicu.deliverygirls.features.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(private val api: AuthApi) : AuthRepository {
    override suspend fun login(email: String, password: String): LoginResponse {
        return api.login(LoginRequest(email, password))
    }
}
