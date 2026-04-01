package com.adriwebicu.deliverygirls.features.auth.domain.usecase

import com.adriwebicu.deliverygirls.core.firebase.model.LoginResponse
import com.adriwebicu.deliverygirls.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): LoginResponse {
        return repository.login(email, password)
    }
}