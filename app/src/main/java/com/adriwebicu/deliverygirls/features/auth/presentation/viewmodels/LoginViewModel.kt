package com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.LoginUseCase
import com.adriwebicu.deliverygirls.features.auth.presentation.ui.screens.LoginUIState
import kotlinx.coroutines.launch


class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val tokenManager: TokenManager
) : ViewModel() {
    var uiState = mutableStateOf<LoginUIState>(LoginUIState.Idle)
        private set

    fun login(email: String, password: String) {
        viewModelScope.launch {
            uiState.value = LoginUIState.Loading
            try {
                val response = loginUseCase(email, password)
                tokenManager.saveToken(response.access_token)

                uiState.value = LoginUIState.Success(response.access_token)
            } catch (e: Exception) {
                e.printStackTrace()
                uiState.value = LoginUIState.Error("Error: ${e.message}")
            }
        }
    }
}