package com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.LoginUseCase
import com.adriwebicu.deliverygirls.core.auth.TokenManager

class LoginViewModelFactory(
    private val loginUseCase: LoginUseCase,
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(loginUseCase, tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}