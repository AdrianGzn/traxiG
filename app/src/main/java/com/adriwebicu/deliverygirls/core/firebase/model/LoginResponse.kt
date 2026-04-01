package com.adriwebicu.deliverygirls.core.firebase.model

data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val role: String
)