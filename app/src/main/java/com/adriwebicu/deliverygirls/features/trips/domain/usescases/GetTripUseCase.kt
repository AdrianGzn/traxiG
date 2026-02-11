package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class GetMyTripsUseCase(
    private val repository: TripRepository
) {
    suspend operator fun invoke(): Result<List<Trip>> {
        return try {
            val trips = repository.getMyTrips()
            val filteredTrips = trips.filter { it.dropoff_location.isNotBlank() }

            if (filteredTrips.isEmpty()) {
                Result.success(emptyList())
            } else {
                Result.success(filteredTrips)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}