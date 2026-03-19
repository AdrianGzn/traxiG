package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.PanicAlertDto
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripByIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.UpdateTripStatusUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.SendPanicAlertUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.models.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripDetailViewModel @Inject constructor(
    private val getTripByIdUseCase: GetTripByIdUseCase,
    private val updateTripStatusUseCase: UpdateTripStatusUseCase,
    private val deleteTripUseCase: DeleteTripUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val sendPanicAlertUseCase: SendPanicAlertUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<TripDetailUiState>(TripDetailUiState.Loading)
    val uiState: StateFlow<TripDetailUiState> = _uiState.asStateFlow()

    private val _isDriver = MutableStateFlow(false)
    val isDriver: StateFlow<Boolean> = _isDriver.asStateFlow()

    private var currentTrip: Trip? = null
    private var currentTripId: Int? = null

    fun loadTrip(tripId: String) {
        viewModelScope.launch {
            Log.d("TripDetailViewModel", "Cargando viaje con ID: $tripId")
            _uiState.value = TripDetailUiState.Loading

            try {
                val tripResult = getTripByIdUseCase(tripId)
                val userResult = getCurrentUserUseCase()

                if (tripResult.isFailure) {
                    val exception = tripResult.exceptionOrNull()
                    Log.e("TripDetailViewModel", "Error cargando viaje", exception)
                    _uiState.value = TripDetailUiState.Error("Error cargando información del viaje: ${exception?.message}")
                    return@launch
                }

                if (userResult.isFailure) {
                    val exception = userResult.exceptionOrNull()
                    Log.e("TripDetailViewModel", "Error obteniendo usuario", exception)
                    _uiState.value = TripDetailUiState.Error("Error obteniendo información del usuario: ${exception?.message}")
                    return@launch
                }

                val trip = tripResult.getOrNull()!!
                val user = userResult.getOrNull()!!

                Log.d("TripDetailViewModel", "Viaje cargado: ID=${trip.id}, estado=${trip.status}")
                Log.d("TripDetailViewModel", "Usuario: rol=${user.role}, id=${user.id}")

                currentTrip = trip
                currentTripId = trip.id

                _isDriver.value = user.role == UserRole.driver && trip.driver_id == user.id

                _uiState.value = TripDetailUiState.Success(trip)
            } catch (e: Exception) {
                Log.e("TripDetailViewModel", "Excepción inesperada", e)
                _uiState.value = TripDetailUiState.Error("Error inesperado: ${e.message}")
            }
        }
    }

    fun updateStatus(newStatus: String) {
        val tripId = currentTripId ?: return

        viewModelScope.launch {
            _uiState.value = TripDetailUiState.Loading

            val result = updateTripStatusUseCase(tripId.toString(), newStatus)

            result.onSuccess { updatedTrip ->
                currentTrip = updatedTrip
                currentTripId = updatedTrip.id
                _uiState.value = TripDetailUiState.Success(updatedTrip)
            }.onFailure { exception ->
                _uiState.value = TripDetailUiState.Error("Error al actualizar el estado del viaje: ${exception.message}")
                loadTrip(tripId.toString())
            }
        }
    }

    fun deleteTrip() {
        val tripId = currentTripId ?: return

        viewModelScope.launch {
            _uiState.value = TripDetailUiState.Loading
            val result = deleteTripUseCase(tripId.toString())

            if (result.isSuccess) {
                _uiState.value = TripDetailUiState.Deleted
            } else {
                _uiState.value = TripDetailUiState.Error("Error al eliminar el viaje")
            }
        }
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

    sealed class TripDetailUiState {
        object Loading : TripDetailUiState()
        data class Success(val trip: Trip) : TripDetailUiState()
        object Deleted : TripDetailUiState()
        data class Error(val message: String) : TripDetailUiState()
    }
}