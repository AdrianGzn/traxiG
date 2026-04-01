package com.adriwebicu.deliverygirls.features.auth.data.repository

import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.core.firebase.FirebaseAuthManager
import com.adriwebicu.deliverygirls.core.firebase.model.LoginResponse
import com.adriwebicu.deliverygirls.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuthManager: FirebaseAuthManager,
    private val tokenManager: TokenManager
) : AuthRepository {
    override suspend fun login(email: String, password: String): LoginResponse {
        val response = firebaseAuthManager.login(email, password)

        val userId = firebaseAuthManager.getCurrentUserId()
        tokenManager.saveUserId(userId)
        tokenManager.saveUserRole(response.role)
        tokenManager.saveToken(response.access_token)

        return response
    }
}