package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class GetTripByIdUseCase(
    private val repository: TripRepository
) {

    suspend operator fun invoke(tripId: String): Result<Trip> {
        return try {
            val trip = repository.getTripByID(tripId)
            Result.success(trip)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
