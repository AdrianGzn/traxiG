package com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.LoginUseCase
import com.adriwebicu.deliverygirls.features.auth.presentation.ui.screens.LoginUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUIState>(LoginUIState.Idle)
    val uiState: StateFlow<LoginUIState> = _uiState.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = LoginUIState.Loading
            Timber.d("LoginViewModel - Attempting login for: $username")

            try {
                val response = loginUseCase(username, password)
                Timber.d("LoginViewModel - Login successful")

                val role = tokenManager.getRole()
                val userId = tokenManager.getUserId()
                Timber.d("LoginViewModel - Role: $role, UserId: $userId")

                _uiState.value = LoginUIState.Success(
                    token = response.access_token,
                    role = role,
                    userId = userId,
                    username = username
                )
            } catch (e: Exception) {
                Timber.e(e, "LoginViewModel - Login failed")
                _uiState.value = LoginUIState.Error("Error: ${e.message}")
            }
        }
    }

    fun clearState() {
        _uiState.value = LoginUIState.Idle
    }
}