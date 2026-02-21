// TripsViewModel.kt (actualizado)
package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetAvailableTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetMyTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.TakeTripUseCase
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripsUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TripsViewModel(
    private val getTripsUseCase: GetMyTripsUseCase,
    private val deleteTripUseCase: DeleteTripUseCase,
    private val takeTripUseCase: TakeTripUseCase,
    private val getAvailableTripsUseCase: GetAvailableTripsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripsUIState())
    val uiState = _uiState.asStateFlow()

    private val _selectedTripForDelete = MutableStateFlow<Trip?>(null)
    val selectedTripForDelete: StateFlow<Trip?> = _selectedTripForDelete.asStateFlow()

    init {
        loadTrips()
        loadAvailableTrips()
    }

    fun loadTrips(isRefreshing: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = !isRefreshing,
                isRefreshing = isRefreshing,
                error = null
            )

            val result = getTripsUseCase()

            if (result.isSuccess) {
                val trips = result.getOrNull() ?: emptyList()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    trips = trips,
                    error = if (trips.isEmpty()) "No hay viajes disponibles" else null
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = result.exceptionOrNull()?.message ?: "Error al cargar los viajes"
                )
            }
        }
    }

    fun takeTrip(tripId: String) {
        viewModelScope.launch {
            val result = takeTripUseCase(tripId)
            if (result.isSuccess) {
                loadTrips()
            } else {
                _uiState.value = _uiState.value.copy(
                    error = "Error al tomar el viaje: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun loadAvailableTrips() {
        viewModelScope.launch {
            val result = getAvailableTripsUseCase()
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    availableTrips = result.getOrNull() ?: emptyList()
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    error = "Error al cargar viajes disponibles"
                )
            }
        }
    }

    fun deleteTrip(tripId: String) {
        viewModelScope.launch {
            val result = deleteTripUseCase(tripId)
            if (result.isSuccess) {
                loadTrips()
            } else {
                _uiState.value = _uiState.value.copy(
                    error = "Error al eliminar: ${result.exceptionOrNull()?.message}"
                )
            }
            _selectedTripForDelete.value = null
        }
    }

    fun selectTripForDelete(trip: Trip) {
        _selectedTripForDelete.value = trip
    }

    fun clearSelectedTrip() {
        _selectedTripForDelete.value = null
    }

    fun toggleFilter() {
        _uiState.value = _uiState.value.copy(
            isFilterExpanded = !_uiState.value.isFilterExpanded
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
