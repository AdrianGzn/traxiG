package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.core.notification.NotificationHelper
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.GetCurrentUserIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usecase.*
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripsUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripsViewModel @Inject constructor(
    private val getMyTripsUseCase: GetMyTripsUseCase,
    private val getAvailableTripsUseCase: GetAvailableTripsUseCase,
    private val acceptTripUseCase: AcceptTripUseCase,
    private val deleteTripUseCase: DeleteTripUseCase,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase,
    private val getCurrentUserRoleUseCase: GetCurrentUserRoleUseCase,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val _selectedTripForDelete = MutableStateFlow<Trip?>(null)
    val selectedTripForDelete: StateFlow<Trip?> = _selectedTripForDelete.asStateFlow()

    private val _isDriver = MutableStateFlow(false)
    val isDriver: StateFlow<Boolean> = _isDriver.asStateFlow()

    private var previousAvailableTripsCount = 0
    private var previousAvailableTripIds = setOf<Int>()

    private val _uiState = MutableStateFlow(TripsUIState())

    private val myTripsFlow = flow {
        emit(getMyTripsUseCase())
    }.flatMapLatest { it }

    private val availableTripsFlow = flow {
        emit(getAvailableTripsUseCase())
    }.flatMapLatest { it }

    val uiState: StateFlow<TripsUIState> = combine(
        _uiState,
        myTripsFlow,
        availableTripsFlow,
        _isDriver
    ) { state, myTrips, availableTrips, isDriver ->
        if (isDriver) {
            checkForNewAvailableTrips(availableTrips)
        }
        state.copy(
            trips = myTrips,
            availableTrips = if (isDriver) availableTrips else emptyList(),
            isLoading = false,
            isRefreshing = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TripsUIState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            val role = getCurrentUserRoleUseCase()
            _isDriver.value = role.equals("DRIVER", ignoreCase = true)
        }
    }

    private fun checkForNewAvailableTrips(availableTrips: List<Trip>) {
        val currentCount = availableTrips.size
        val currentIds = availableTrips.map { it.id }.toSet()

        if (previousAvailableTripsCount > 0 && currentCount > previousAvailableTripsCount) {
            val newTrips = availableTrips.filter { it.id !in previousAvailableTripIds }
            newTrips.forEach { trip ->
                notificationHelper.showNotification(
                    title = "Nuevo viaje disponible",
                    message = "${trip.pickup_location} → ${trip.dropoff_location}"
                )
            }
        }

        previousAvailableTripsCount = currentCount
        previousAvailableTripIds = currentIds
    }

    fun refreshTrips() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun acceptTrip(tripId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = acceptTripUseCase(tripId)
            if (result.isFailure) {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message) }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun deleteTrip(tripId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = deleteTripUseCase(tripId)
            if (result.isFailure) {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message) }
            }
            _selectedTripForDelete.value = null
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun selectTripForDelete(trip: Trip) {
        _selectedTripForDelete.value = trip
    }

    fun clearSelectedTrip() {
        _selectedTripForDelete.value = null
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}