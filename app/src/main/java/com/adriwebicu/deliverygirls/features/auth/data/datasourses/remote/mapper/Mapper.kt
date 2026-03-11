package com.adriwebicu.deliverygirls.features.auth.data.datasources.remote.mapper


import com.adriwebicu.deliverygirls.features.auth.data.datasourses.remote.model.LoginResponse
import com.adriwebicu.deliverygirls.features.auth.domain.models.AuthToken

fun LoginResponse.toDomain(): AuthToken {
    return AuthToken(
        accessToken = this.access_token,
        tokenType = this.token_type
    )
}