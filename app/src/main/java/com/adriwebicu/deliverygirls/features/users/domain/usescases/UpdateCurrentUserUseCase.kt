package com.adriwebicu.deliverygirls.features.users.domain.usecases

import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.models.UpdateUserRequest
import com.adriwebicu.deliverygirls.features.users.domain.repositories.UserRepository

class UpdateCurrentUserUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(updateData: UpdateUserRequest): Result<User> {
        return try {
            Result.success(repository.updateCurrentUser(updateData))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}