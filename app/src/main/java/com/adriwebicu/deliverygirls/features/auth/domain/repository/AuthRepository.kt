package com.adriwebicu.deliverygirls.features.auth.domain.repository

import com.adriwebicu.deliverygirls.features.auth.data.datasourses.remote.model.LoginResponse

interface AuthRepository {
    suspend fun login(email: String, password: String): LoginResponse
}
