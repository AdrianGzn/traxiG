package com.adriwebicu.deliverygirls.features.users.domain.usecases

import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.repositories.UserRepository

class GetUserByIdUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(userId: Int): Result<User> {
        return try {
            Result.success(repository.getUserById(userId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}