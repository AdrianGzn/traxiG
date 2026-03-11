package com.adriwebicu.deliverygirls.features.users.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetAllDriversUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DriversViewModel @Inject constructor(
    private val getAllDriversUseCase: GetAllDriversUseCase
) : ViewModel() {

    private val _driversState = MutableStateFlow<DriversState>(DriversState.Loading)
    val driversState: StateFlow<DriversState> = _driversState.asStateFlow()

    private val _refreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    val refreshState: StateFlow<RefreshState> = _refreshState.asStateFlow()

    init {
        loadDrivers()
    }

    fun loadDrivers() {
        viewModelScope.launch {
            _driversState.value = DriversState.Loading
            val result = getAllDriversUseCase()
            result.onSuccess { drivers ->
                _driversState.value = DriversState.Success(drivers)
            }.onFailure { exception ->
                _driversState.value = DriversState.Error(exception.message ?: "Error al cargar los conductores")
            }
        }
    }

    fun refreshDrivers() {
        viewModelScope.launch {
            _refreshState.value = RefreshState.Loading
            val result = getAllDriversUseCase()
            result.onSuccess { drivers ->
                _driversState.value = DriversState.Success(drivers)
                _refreshState.value = RefreshState.Success
            }.onFailure { exception ->
                _refreshState.value = RefreshState.Error(exception.message ?: "Error al actualizar")
            }
        }
    }

    fun resetRefreshState() {
        _refreshState.value = RefreshState.Idle
    }

    sealed class DriversState {
        object Loading : DriversState()
        data class Success(val drivers: List<User>) : DriversState()
        data class Error(val message: String) : DriversState()
    }

    sealed class RefreshState {
        object Idle : RefreshState()
        object Loading : RefreshState()
        object Success : RefreshState()
        data class Error(val message: String) : RefreshState()
    }
}