package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripByIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.UpdateTripUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TripDetailViewModel(
    private val getTripByIdUseCase: GetTripByIdUseCase,
    private val updateTripUseCase: UpdateTripUseCase,
    private val deleteTripUseCase: DeleteTripUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<TripDetailUiState>(TripDetailUiState.Loading)
    val uiState: StateFlow<TripDetailUiState> = _uiState.asStateFlow()

    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing.asStateFlow()

    private val _showDeleteDialog = MutableStateFlow(false)
    val showDeleteDialog: StateFlow<Boolean> = _showDeleteDialog.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var currentTrip: Trip? = null

    fun loadTrip(tripId: String) {
        viewModelScope.launch {
            _uiState.value = TripDetailUiState.Loading
            val result = getTripByIdUseCase(tripId)
            _uiState.value = if (result.isSuccess) {
                val trip = result.getOrNull()
                currentTrip = trip
                if (trip != null) {
                    TripDetailUiState.Success(trip)
                } else {
                    TripDetailUiState.Error("Viaje no encontrado")
                }
            } else {
                TripDetailUiState.Error(
                    result.exceptionOrNull()?.message ?: "Error al cargar el viaje"
                )
            }
        }
    }

    fun startEditing() {
        _isEditing.value = true
    }

    fun cancelEditing() {
        _isEditing.value = false
    }

    fun updateTrip(updatedTrip: Trip) {
        viewModelScope.launch {
            _uiState.value = TripDetailUiState.Loading
            val result = updateTripUseCase(updatedTrip)
            _uiState.value = if (result.isSuccess) {
                currentTrip = result.getOrNull()
                _snackbarMessage.value = "Viaje actualizado correctamente"
                _isEditing.value = false
                TripDetailUiState.Success(currentTrip ?: updatedTrip)
            } else {
                TripDetailUiState.Error(
                    result.exceptionOrNull()?.message ?: "Error al actualizar el viaje"
                )
            }
        }
    }

    fun showDeleteConfirmation() {
        _showDeleteDialog.value = true
    }

    fun confirmDelete(): Boolean {
        return currentTrip?.let { trip ->
            viewModelScope.launch {
                val result = deleteTripUseCase(trip.id.toString())
                if (result.isSuccess) {
                    _snackbarMessage.value = "Viaje eliminado correctamente"
                    // Navegar a la lista de viajes
                } else {
                    _snackbarMessage.value = "Error al eliminar el viaje"
                }
                _showDeleteDialog.value = false
            }
            true
        } ?: false
    }

    fun cancelDelete() {
        _showDeleteDialog.value = false
    }

    fun dismissSnackbar() {
        _snackbarMessage.value = null
    }

    sealed class TripDetailUiState {
        object Loading : TripDetailUiState()
        data class Success(val trip: Trip) : TripDetailUiState()
        data class Error(val message: String) : TripDetailUiState()
    }
}