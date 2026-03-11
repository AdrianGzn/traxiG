package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.PanicAlertDto
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripByIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.UpdateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.SendPanicAlertUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.models.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class TripDetailViewModel(
    private val getTripByIdUseCase: GetTripByIdUseCase,
    private val updateTripUseCase: UpdateTripUseCase,
    private val deleteTripUseCase: DeleteTripUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val sendPanicAlertUseCase: SendPanicAlertUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<TripDetailUiState>(TripDetailUiState.Loading)
    val uiState: StateFlow<TripDetailUiState> = _uiState.asStateFlow()

    private val _isDriver = MutableStateFlow(false)
    val isDriver: StateFlow<Boolean> = _isDriver.asStateFlow()

    private var currentTrip: Trip? = null

    fun loadTrip(tripId: String) {
        viewModelScope.launch {
            _uiState.value = TripDetailUiState.Loading

            val tripResult = getTripByIdUseCase(tripId)
            val userResult = getCurrentUserUseCase()

            if (tripResult.isFailure || userResult.isFailure) {
                _uiState.value =
                    TripDetailUiState.Error("Error cargando información del viaje")
                return@launch
            }

            val trip = tripResult.getOrNull()!!
            val user = userResult.getOrNull()!!

            currentTrip = trip

            _isDriver.value =
                user.role == UserRole.driver &&
                        trip.driver_id == user.id

            _uiState.value = TripDetailUiState.Success(trip)
        }
    }

    fun updateStatus(newStatus: String) {
        val trip = currentTrip ?: return

        viewModelScope.launch {
            _uiState.value = TripDetailUiState.Loading

            val updatedTrip = trip.copy(status = newStatus)
            val result = updateTripUseCase(updatedTrip)

            _uiState.value = if (result.isSuccess) {
                currentTrip = result.getOrNull()
                TripDetailUiState.Success(currentTrip!!)
            } else {
                TripDetailUiState.Error("Error al actualizar el estado del viaje")
            }
        }
    }

    fun deleteTrip() {
        val trip = currentTrip ?: return

        viewModelScope.launch {
            _uiState.value = TripDetailUiState.Loading
            val result = deleteTripUseCase(trip.id.toString())

            _uiState.value = if (result.isSuccess) {
                TripDetailUiState.Deleted
            } else {
                TripDetailUiState.Error("Error al eliminar el viaje")
            }
        }
    }

    sealed class TripDetailUiState {
        object Loading : TripDetailUiState()
        data class Success(val trip: Trip) : TripDetailUiState()
        object Deleted : TripDetailUiState()
        data class Error(val message: String) : TripDetailUiState()
    }

    fun sendPanicAlert(latitude: Double, longitude: Double) {
        val trip = currentTrip ?: return

        viewModelScope.launch {
            val alert = PanicAlertDto(
                trip_id = trip.id,
                passenger_id = trip.passenger_id,
                driver_id = trip.driver_id,
                latitude = latitude,
                longitude = longitude,
                timestamp = System.currentTimeMillis().toString()
            )

            val result = sendPanicAlertUseCase(alert)
            if (result.isFailure) {
                _uiState.value = TripDetailUiState.Error("Error al enviar alerta de pánico")
            }
        }
    }

}

