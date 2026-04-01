package com.adriwebicu.deliverygirls.features.trips.domain.repository

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun getAllTrips(): Flow<List<Trip>>
    fun getTripsByDriver(driverId: Int): Flow<List<Trip>>
    fun getTripsByPassenger(passengerId: Int): Flow<List<Trip>>
    fun getAvailableTrips(): Flow<List<Trip>>
    fun getTripById(tripId: Int): Flow<Trip>
    suspend fun createTrip(trip: Trip): Trip
    suspend fun updateTripStatus(tripId: Int, status: String)
    suspend fun acceptTrip(tripId: Int, driverId: Int)
    suspend fun deleteTrip(tripId: Int)
}