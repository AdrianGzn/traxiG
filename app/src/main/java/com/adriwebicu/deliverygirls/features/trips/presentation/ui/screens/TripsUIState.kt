package com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip

data class TripsUIState (
    val isLoading: Boolean = false,
    val trips: List<Trip> = emptyList(),
    val availableTrips: List<Trip> = emptyList(),
    val error: String? = null,
    val isRefreshing: Boolean = false,
    val isFilterExpanded: Boolean = false
)