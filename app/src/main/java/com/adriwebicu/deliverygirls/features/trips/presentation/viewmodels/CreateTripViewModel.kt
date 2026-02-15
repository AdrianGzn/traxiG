package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.CreateTripUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetCurrentUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CreateTripViewModel(
    private val createTripUseCase: CreateTripUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<CreateTripUiState>(CreateTripUiState.Idle)
    val uiState: StateFlow<CreateTripUiState> = _uiState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun createTrip(tripData: TripData) {
        viewModelScope.launch {
            _uiState.value = CreateTripUiState.Loading
            val userResult = getCurrentUserUseCase()

            if (userResult.isFailure) {
                _uiState.value = CreateTripUiState.Error(
                    "No se pudo obtener el usuario logueado"
                )
                return@launch
            }

            val currentUser = userResult.getOrNull()!!

            val trip = Trip(
                id = 0,
                pickup_location = tripData.pickupLocation,
                pickup_latitude = 0.00,
                pickup_longitude = 0.00,
                dropoff_location = tripData.dropoffLocation,
                dropoff_latitude = 0.00,
                dropoff_longitude = 0.00,
                notes = tripData.notes,
                passenger_id = currentUser.id,
                driver_id = null,
                vehicle_id = null,
                status = "requested",
                fare = calculateFare(tripData.distance),
                distance_km = tripData.distance,
                duration_minutes = tripData.duration,
                requested_at = getCurrentTimestamp(),
                accepted_at = null,
                started_at = null,
                completed_at = null,
                cancelled_at = null
            )

            val result = createTripUseCase(trip)

            _uiState.value = if (result.isSuccess) {
                _snackbarMessage.value = "Viaje creado exitosamente"
                CreateTripUiState.Success(result.getOrNull() ?: trip)
            } else {
                CreateTripUiState.Error(
                    result.exceptionOrNull()?.message ?: "Error al crear el viaje"
                )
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

    private fun calculateFare(distance: Double): Double {
        return distance * 100
    }

    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss",
            Locale.getDefault()
        ).format(Date())
    }

    sealed class CreateTripUiState {
        object Idle : CreateTripUiState()
        object Loading : CreateTripUiState()
        data class Success(val trip: Trip) : CreateTripUiState()
        data class Error(val message: String) : CreateTripUiState()
    }

    data class TripData(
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
}
