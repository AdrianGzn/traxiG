package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetAvailableTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetMyTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.TakeTripUseCase
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripsUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripsViewModel @Inject constructor(
    private val getMyTripsUseCase: GetMyTripsUseCase,
    private val deleteTripUseCase: DeleteTripUseCase,
    private val takeTripUseCase: TakeTripUseCase,
    private val getAvailableTripsUseCase: GetAvailableTripsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripsUIState())
    val uiState: StateFlow<TripsUIState> = _uiState.asStateFlow()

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

            val result = getMyTripsUseCase()
            result.onSuccess { trips ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    trips = trips,
                    error = null
                )
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = exception.message ?: "Error al cargar los viajes"
                )
            }
        }
    }

    fun loadAvailableTrips() {
        viewModelScope.launch {
            val result = getAvailableTripsUseCase()
            result.onSuccess { trips ->
                _uiState.value = _uiState.value.copy(
                    availableTrips = trips,
                    error = null
                )
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    error = exception.message ?: "Error al cargar viajes disponibles"
                )
            }
        }
    }

    fun takeTrip(tripId: String) {
        viewModelScope.launch {
            val result = takeTripUseCase(tripId)
            result.onSuccess {
                loadTrips()
                loadAvailableTrips()
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    error = "Error al tomar el viaje: ${exception.message}"
                )
            }
        }
    }

    fun deleteTrip(tripId: String) {
        viewModelScope.launch {
            val result = deleteTripUseCase(tripId)
            result.onSuccess {
                loadTrips()
                loadAvailableTrips()
                _selectedTripForDelete.value = null
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    error = "Error al eliminar: ${exception.message}"
                )
                _selectedTripForDelete.value = null
            }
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