package com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.LoginUseCase
import kotlinx.coroutines.launch

sealed class LoginUIState {
    object Idle : LoginUIState()
    object Loading : LoginUIState()
    data class Success(val token: String) : LoginUIState()
    data class Error(val message: String) : LoginUIState()
}

class LoginViewModel(private val loginUseCase: LoginUseCase) : ViewModel() {
    var uiState = mutableStateOf<LoginUIState>(LoginUIState.Idle)
        private set

    fun login(email: String, password: String) {
        viewModelScope.launch {
            uiState.value = LoginUIState.Loading
            try {
                val response = loginUseCase(email, password)
                uiState.value = LoginUIState.Success(response.access_token)
            } catch (e: Exception) {
                uiState.value = LoginUIState.Error("Credenciales inválidas")
            }
        }
    }
}
