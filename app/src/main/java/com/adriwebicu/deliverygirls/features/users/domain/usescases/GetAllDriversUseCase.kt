package com.adriwebicu.deliverygirls.features.users.domain.usecases

import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.repositories.UserRepository

class GetAllDriversUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(): Result<List<User>> {
        return try {
            Result.success(repository.getAllDrivers())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}