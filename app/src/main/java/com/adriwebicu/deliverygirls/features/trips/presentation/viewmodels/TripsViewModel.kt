package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.*
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripsUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripsViewModel @Inject constructor(
    private val getMyTripsUseCase: GetMyTripsUseCase,
    private val refreshMyTripsUseCase: RefreshMyTripsUseCase,
    private val deleteTripUseCase: DeleteTripUseCase,
    private val takeTripUseCase: TakeTripUseCase,
    private val getAvailableTripsUseCase: GetAvailableTripsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripsUIState())

    private val _availableTrips = MutableStateFlow<List<Trip>>(emptyList())

    val uiState: StateFlow<TripsUIState> = combine(
        _uiState,
        getMyTripsUseCase(),
        _availableTrips
    ) { state, myTrips, availableTrips ->
        state.copy(
            trips = myTrips,
            availableTrips = availableTrips
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TripsUIState(isLoading = true)
    )

    private val _selectedTripForDelete = MutableStateFlow<Trip?>(null)
    val selectedTripForDelete: StateFlow<Trip?> = _selectedTripForDelete.asStateFlow()

    init {
        refreshTrips()
        loadAvailableTrips()
    }

    fun refreshTrips(isRefreshing: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefreshing && it.trips.isEmpty(),
                    isRefreshing = isRefreshing,
                    error = null
                )
            }

            val result = refreshMyTripsUseCase()

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun loadAvailableTrips() {
        viewModelScope.launch {
            val result = getAvailableTripsUseCase()
            result.onSuccess { trips ->
                _availableTrips.value = trips
                _uiState.update { it.copy(error = null) }
                println("📱 Viajes disponibles cargados: ${trips.size}")
            }.onFailure { exception ->
                _uiState.update { it.copy(error = exception.message ?: "Error al cargar disponibles") }
            }
        }
    }

    fun takeTrip(tripId: String) {
        viewModelScope.launch {
            val result = takeTripUseCase(tripId)
            result.onSuccess {
                refreshTrips(isRefreshing = true)
                loadAvailableTrips()
            }.onFailure { exception ->
                _uiState.update { it.copy(error = "Error al tomar el viaje: ${exception.message}") }
            }
        }
    }

    fun deleteTrip(tripId: String) {
        viewModelScope.launch {
            val result = deleteTripUseCase(tripId)
            result.onSuccess {
                refreshTrips(isRefreshing = true)
                loadAvailableTrips()
                _selectedTripForDelete.value = null
            }.onFailure { exception ->
                _uiState.update { it.copy(error = "Error al eliminar: ${exception.message}") }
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
        _uiState.update { it.copy(isFilterExpanded = !it.isFilterExpanded) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}