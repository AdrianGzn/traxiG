package com.adriwebicu.deliverygirls.features.users.data.repositories

import com.adriwebicu.deliverygirls.core.network.UsersApi
import com.adriwebicu.deliverygirls.features.users.data.datasourses.remote.mapper.toDomain
import com.adriwebicu.deliverygirls.features.users.data.datasourses.remote.model.UpdateUserRequestDto
import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.models.UpdateUserRequest
import com.adriwebicu.deliverygirls.features.users.domain.repositories.UserRepository

class UserRepositoryImpl(
    private val apiService: UsersApi
) : UserRepository {

    override suspend fun getCurrentUser(): User {
        return apiService.getCurrentUser().toDomain()
    }

    override suspend fun updateCurrentUser(updateData: UpdateUserRequest): User {
        val requestDto = UpdateUserRequestDto(
            email = updateData.email,
            phone = updateData.phone,
            full_name = updateData.full_name
        )
        return apiService.updateCurrentUser(requestDto).toDomain()
    }

    override suspend fun deactivateCurrentUser(): String {
        return apiService.deactivateCurrentUser().message
    }

    override suspend fun getAllDrivers(): List<User> {
        return apiService.getAllDrivers().map { it.toDomain() }
    }

    override suspend fun getUserById(userId: Int): User {
        return apiService.getUserById(userId).toDomain()
    }
}