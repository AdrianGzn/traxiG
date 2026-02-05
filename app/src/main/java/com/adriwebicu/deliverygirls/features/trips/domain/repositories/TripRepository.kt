package com.adriwebicu.deliverygirls.features.trips.domain.repositories

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip

interface TripRepository {
    suspend fun getTrips(): List<Trip>
    suspend fun createNewTrip(): Trip
}