package com.adriwebicu.deliverygirls.features.users.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.models.UpdateUserRequest
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.UpdateCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.DeactivateCurrentUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val updateCurrentUserUseCase: UpdateCurrentUserUseCase,
    private val deactivateCurrentUserUseCase: DeactivateCurrentUserUseCase
) : ViewModel() {

    private val _userState = MutableStateFlow<UserState>(UserState.Loading)
    val userState: StateFlow<UserState> = _userState.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _deactivateState = MutableStateFlow<DeactivateState>(DeactivateState.Idle)
    val deactivateState: StateFlow<DeactivateState> = _deactivateState.asStateFlow()

    init {
        loadCurrentUser()
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            _userState.value = UserState.Loading
            val result = getCurrentUserUseCase()
            result.onSuccess { user ->
                _userState.value = UserState.Success(user)
            }.onFailure { exception ->
                _userState.value = UserState.Error(exception.message ?: "Error al cargar el perfil")
            }
        }
    }

    fun updateUser(email: String? = null, phone: String? = null, fullName: String? = null) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading
            val updateRequest = UpdateUserRequest(
                email = email,
                phone = phone,
                full_name = fullName
            )
            val result = updateCurrentUserUseCase(updateRequest)
            result.onSuccess { updatedUser ->
                _updateState.value = UpdateState.Success(updatedUser)
                _userState.value = UserState.Success(updatedUser)
            }.onFailure { exception ->
                _updateState.value = UpdateState.Error(exception.message ?: "Error al actualizar el perfil")
            }
        }
    }

    fun deactivateUser() {
        viewModelScope.launch {
            _deactivateState.value = DeactivateState.Loading
            val result = deactivateCurrentUserUseCase()
            result.onSuccess { message ->
                _deactivateState.value = DeactivateState.Success(message)
            }.onFailure { exception ->
                _deactivateState.value = DeactivateState.Error(exception.message ?: "Error al desactivar la cuenta")
            }
        }
    }

    fun resetUpdateState() {
        _updateState.value = UpdateState.Idle
    }

    fun resetDeactivateState() {
        _deactivateState.value = DeactivateState.Idle
    }

    sealed class UserState {
        object Loading : UserState()
        data class Success(val user: User) : UserState()
        data class Error(val message: String) : UserState()
    }

    sealed class UpdateState {
        object Idle : UpdateState()
        object Loading : UpdateState()
        data class Success(val user: User) : UpdateState()
        data class Error(val message: String) : UpdateState()
    }

    sealed class DeactivateState {
        object Idle : DeactivateState()
        object Loading : DeactivateState()
        data class Success(val message: String) : DeactivateState()
        data class Error(val message: String) : DeactivateState()
    }
}