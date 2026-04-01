package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripDetailViewModel @Inject constructor(
    private val getTripByIdUseCase: GetTripByIdUseCase,
    private val updateTripStatusUseCase: UpdateTripStatusUseCase,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase,
    private val getCurrentUserRoleUseCase: GetCurrentUserRoleUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val tripId: Int = savedStateHandle["tripId"] ?: 0

    private val _uiState = MutableStateFlow<TripDetailUiState>(TripDetailUiState.Loading)
    val uiState: StateFlow<TripDetailUiState> = _uiState.asStateFlow()

    private val _canEdit = MutableStateFlow(false)
    val canEdit: StateFlow<Boolean> = _canEdit.asStateFlow()

    fun loadTrip(tripId: Int) {
        viewModelScope.launch {
            val currentUserId = getCurrentUserIdUseCase()
            val currentUserRole = getCurrentUserRoleUseCase()

            getTripByIdUseCase(tripId).collect { trip ->
                val isDriver = currentUserRole.equals("DRIVER", ignoreCase = true)
                val isPassenger = currentUserRole.equals("PASSENGER", ignoreCase = true)
                val isMyTrip = (isDriver && trip.driver_id == currentUserId) || (isPassenger && trip.passenger_id == currentUserId)
                val canEditStatus = isDriver && trip.driver_id == currentUserId && trip.status !in listOf("COMPLETED", "CANCELLED")

                _canEdit.value = canEditStatus
                _uiState.value = TripDetailUiState.Success(trip, isMyTrip)
            }
        }
    }

    fun updateStatus(newStatus: String) {
        viewModelScope.launch {
            _uiState.value = TripDetailUiState.Loading
            val result = runCatching {
                updateTripStatusUseCase(tripId, newStatus)
            }

            result.onFailure { exception ->
                _uiState.value = TripDetailUiState.Error(exception.message ?: "Error al actualizar el estado")
            }
        }
    }

    sealed class TripDetailUiState {
        object Loading : TripDetailUiState()
        data class Success(val trip: Trip, val isMyTrip: Boolean) : TripDetailUiState()
        data class Error(val message: String) : TripDetailUiState()
        object Deleted : TripDetailUiState()
    }
}