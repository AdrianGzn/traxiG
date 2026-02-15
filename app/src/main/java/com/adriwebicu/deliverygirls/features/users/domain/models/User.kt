package com.adriwebicu.deliverygirls.features.users.domain.models

data class User(
    val id: Int,
    val email: String,
    val phone: String,
    val full_name: String,
    val role: UserRole,
    val is_active: Boolean,
    val profile_image: String?,
    val created_at: String
)

enum class UserRole {
    passenger,
    driver,
    admin;

    companion object {
        fun fromString(role: String): UserRole = when (role.lowercase()) {
            "passenger" -> passenger
            "driver" -> driver
            "admin" -> admin
            else -> throw IllegalArgumentException("Rol de usuario no válido: $role")
        }
    }
}

data class UpdateUserRequest(
    val email: String? = null,
    val phone: String? = null,
    val full_name: String? = null
)

data class DeactivateUserResponse(
    val message: String
)