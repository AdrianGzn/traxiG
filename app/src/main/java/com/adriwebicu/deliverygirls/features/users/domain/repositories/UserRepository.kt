package com.adriwebicu.deliverygirls.features.users.domain.repositories

import com.adriwebicu.deliverygirls.features.users.domain.models.UpdateUserRequest
import com.adriwebicu.deliverygirls.features.users.domain.models.User


interface UserRepository {
    suspend fun getCurrentUser(): User
    suspend fun updateCurrentUser(updateData: UpdateUserRequest): User
    suspend fun deactivateCurrentUser(): String
    suspend fun getAllDrivers(): List<User>
    suspend fun getUserById(id: Int): User
}