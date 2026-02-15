package com.adriwebicu.deliverygirls.features.users.data.datasourses.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Int,
    val email: String,
    val phone: String,
    val full_name: String,
    val role: String,
    val is_active: Boolean,
    val profile_image: String?,
    val created_at: String
)

@Serializable
data class UpdateUserRequestDto(
    val email: String? = null,
    val phone: String? = null,
    val full_name: String? = null
)

@Serializable
data class UserDeactivateResponse(
    val message: String
)