package com.adriwebicu.deliverygirls.features.users.data.datasourses.remote.mapper

import com.adriwebicu.deliverygirls.features.users.data.datasourses.remote.model.UserDto
import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.models.UserRole

fun UserDto.toDomain(): User {
    return User(
        id = id,
        email = email,
        phone = phone,
        full_name = full_name,
        role = UserRole.fromString(role),
        is_active = is_active,
        profile_image = profile_image,
        created_at = created_at
    )
}
