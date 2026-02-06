package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

class GetTripsUseCase(
    private val repository: TripRepository
) {

    suspend operator fun invoke(): Result<List<Trip>> {
        return try {
            val trips = repository.getMyTrips()
            val filteredTrips = trips.filter { it.dropoff_location.isNotBlank() }

            if (filteredTrips.isEmpty()) {
                Result.failure(Exception("No se encontraron ejercicios válidos"))
            } else {
                Result.success(filteredTrips)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}