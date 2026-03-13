package com.adriwebicu.deliverygirls.features.auth.presentation.ui.screens

sealed class LoginUIState {
    object Idle : LoginUIState()
    object Loading : LoginUIState()
    data class Success(
        val token: String,
        val role: String?,
        val userId: Int? = null,
        val username: String? = null
    ) : LoginUIState()
    data class Error(val message: String) : LoginUIState()
}