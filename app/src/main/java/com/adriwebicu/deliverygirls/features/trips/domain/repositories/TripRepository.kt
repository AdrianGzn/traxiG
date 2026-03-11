package com.adriwebicu.deliverygirls.features.trips.domain.repositories

import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.PanicAlertDto
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip

interface TripRepository {
    suspend fun getMyTrips(): List<Trip>
    suspend fun createNewTrip(trip: Trip): Trip
    suspend fun getTrips(): List<Trip>
    suspend fun getTripByID(id: String): Trip
    suspend fun putTrip(trip: Trip): Trip
    suspend fun deleteTrip(id: String): String
    suspend fun takeTrip(id: String): Trip
    suspend fun sendPanicAlert(alert: PanicAlertDto): Result<Unit>

}