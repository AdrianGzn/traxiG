package com.adriwebicu.deliverygirls.features.users.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetUserByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserDetailViewModel @Inject constructor(
    private val getUserByIdUseCase: GetUserByIdUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _userState = MutableStateFlow<UserDetailState>(UserDetailState.Loading)
    val userState: StateFlow<UserDetailState> = _userState.asStateFlow()

    private val userId: Int = savedStateHandle.get<Int>("userId") ?: 0

    init {
        if (userId > 0) {
            loadUserDetails()
        } else {
            _userState.value = UserDetailState.Error("ID de usuario no válido")
        }
    }

    fun loadUserDetails() {
        viewModelScope.launch {
            _userState.value = UserDetailState.Loading
            val result = getUserByIdUseCase(userId)
            result.onSuccess { user ->
                _userState.value = UserDetailState.Success(user)
            }.onFailure { exception ->
                _userState.value = UserDetailState.Error(exception.message ?: "Error al cargar los detalles del usuario")
            }
        }
    }

    sealed class UserDetailState {
        object Loading : UserDetailState()
        data class Success(val user: User) : UserDetailState()
        data class Error(val message: String) : UserDetailState()
    }
}