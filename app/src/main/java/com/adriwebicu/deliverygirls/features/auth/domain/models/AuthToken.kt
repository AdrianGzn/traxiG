package com.adriwebicu.deliverygirls.features.auth.domain.models

data class AuthToken(
    val accessToken: String,
    val tokenType: String,
    val role: String
)