package com.adriwebicu.deliverygirls.features.auth.domain.usecase

import com.adriwebicu.deliverygirls.features.auth.domain.repository.AuthRepository
import com.adriwebicu.deliverygirls.features.auth.data.datasourses.remote.model.LoginResponse

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): LoginResponse {
        return repository.login(email, password)
    }
}
