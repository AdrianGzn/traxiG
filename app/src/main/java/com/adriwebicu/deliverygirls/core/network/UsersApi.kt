package com.adriwebicu.deliverygirls.core.network

import com.adriwebicu.deliverygirls.features.users.data.datasourses.remote.model.UserDto
import com.adriwebicu.deliverygirls.features.users.data.datasourses.remote.model.UpdateUserRequestDto
import com.adriwebicu.deliverygirls.features.users.data.datasourses.remote.model.UserDeactivateResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsersApi {

    @GET("users/me")
    suspend fun getCurrentUser(): UserDto

    @PUT("users/me")
    suspend fun updateCurrentUser(@Body updateData: UpdateUserRequestDto): UserDto

    @DELETE("users/me")
    suspend fun deactivateCurrentUser(): UserDeactivateResponse

    @GET("users/drivers")
    suspend fun getAllDrivers(): List<UserDto>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: Int): UserDto
}