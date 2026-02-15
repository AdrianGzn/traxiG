package com.adriwebicu.deliverygirls.features.users.domain.usecases

import com.adriwebicu.deliverygirls.features.users.domain.repositories.UserRepository

class DeactivateCurrentUserUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(): Result<String> {
        return try {
            val response = repository.deactivateCurrentUser()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}