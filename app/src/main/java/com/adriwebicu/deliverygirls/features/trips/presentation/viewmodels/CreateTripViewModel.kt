package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.CreateTripUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CreateTripViewModel(
    private val createTripUseCase: CreateTripUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CreateTripUiState>(CreateTripUiState.Idle)
    val uiState: StateFlow<CreateTripUiState> = _uiState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun createTrip(tripData: TripData) {
        viewModelScope.launch {
            _uiState.value = CreateTripUiState.Loading

            val trip = Trip(
                id = 0, // El backend asignará un ID
                pickup_location = tripData.pickupLocation,
                pickup_latitude = tripData.pickupLatitude,
                pickup_longitude = tripData.pickupLongitude,
                dropoff_location = tripData.dropoffLocation,
                dropoff_latitude = tripData.dropoffLatitude,
                dropoff_longitude = tripData.dropoffLongitude,
                notes = tripData.notes,
                passenger_id = 1, // Obtener del usuario actual (deberías usar una sesión real)
                driver_id = 0, // Asignar cuando un conductor acepte
                vehicle_id = 0,
                status = "pending",
                fare = calculateFare(tripData.distance),
                distance_km = tripData.distance,
                duration_minutes = tripData.duration,
                requested_at = getCurrentTimestamp(),
                accepted_at = "",
                started_at = "",
                completed_at = "",
                cancelled_at = ""
            )

            // CORRECCIÓN: Pasar el objeto Trip al caso de uso
            val result = createTripUseCase(trip)  // ¡Pasar 'trip' como parámetro!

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

    private fun calculateFare(distance: Int): Int {
        return distance * 100
    }

    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            .format(Date())
    }

    sealed class CreateTripUiState {
        object Idle : CreateTripUiState()
        object Loading : CreateTripUiState()
        data class Success(val trip: Trip) : CreateTripUiState()
        data class Error(val message: String) : CreateTripUiState()
    }

    data class TripData(
        val pickupLocation: String = "",
        val pickupLatitude: Int = 0,  // Deberías considerar usar Double para coordenadas
        val pickupLongitude: Int = 0,
        val dropoffLocation: String = "",
        val dropoffLatitude: Int = 0,
        val dropoffLongitude: Int = 0,
        val notes: String = "",
        val distance: Int = 0,
        val duration: Int = 0
    )
}