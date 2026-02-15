package com.adriwebicu.deliverygirls.features.users.domain.usecases

import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.repositories.UserRepository

class GetCurrentUserUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(): Result<User> {
        return try {
            Result.success(repository.getCurrentUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}