package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usecase.CreateTripUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateTripViewModel @Inject constructor(
    private val createTripUseCase: CreateTripUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CreateTripUiState>(CreateTripUiState.Idle)
    val uiState: StateFlow<CreateTripUiState> = _uiState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun createTrip(tripData: CreateTripData) {
        viewModelScope.launch {
            _uiState.value = CreateTripUiState.Loading

            val useCaseData = CreateTripUseCase.CreateTripData(
                pickupLocation = tripData.pickupLocation,
                pickupLatitude = tripData.pickupLatitude,
                pickupLongitude = tripData.pickupLongitude,
                dropoffLocation = tripData.dropoffLocation,
                dropoffLatitude = tripData.dropoffLatitude,
                dropoffLongitude = tripData.dropoffLongitude,
                notes = tripData.notes,
                distance = tripData.distance,
                duration = tripData.duration
            )

            val result = createTripUseCase(useCaseData)

            _uiState.value = if (result.isSuccess) {
                _snackbarMessage.value = "Viaje creado exitosamente"
                CreateTripUiState.Success(result.getOrNull()!!)
            } else {
                CreateTripUiState.Error(result.exceptionOrNull()?.message ?: "Error al crear el viaje")
            }
        }
    }

    fun resetState() {
        _uiState.value = CreateTripUiState.Idle
        _snackbarMessage.value = null
    }

    fun dismissSnackbar() {
        _snackbarMessage.value = null
    }

    data class CreateTripData(
        val pickupLocation: String = "",
        val pickupLatitude: Double = 0.0,
        val pickupLongitude: Double = 0.0,
        val dropoffLocation: String = "",
        val dropoffLatitude: Double = 0.0,
        val dropoffLongitude: Double = 0.0,
        val notes: String = "",
        val distance: Double = 0.0,
        val duration: Int = 0
    )

    sealed class CreateTripUiState {
        object Idle : CreateTripUiState()
        object Loading : CreateTripUiState()
        data class Success(val trip: Trip) : CreateTripUiState()
        data class Error(val message: String) : CreateTripUiState()
    }
}