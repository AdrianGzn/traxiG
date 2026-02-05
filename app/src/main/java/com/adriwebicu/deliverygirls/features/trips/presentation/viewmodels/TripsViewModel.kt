package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripsUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TripsViewModel(
    private val getTripsUseCase: GetTripsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripsUIState())
    val uiState: StateFlow<TripsUIState> = _uiState

    init {
        loadTrips()
    }

    fun loadTrips() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            getTripsUseCase()
                .onSuccess { trips ->
                    _uiState.value = TripsUIState(trips = trips)
                }
                .onFailure { error ->
                    _uiState.value = TripsUIState(error = error.message)
                }
        }
    }
}
