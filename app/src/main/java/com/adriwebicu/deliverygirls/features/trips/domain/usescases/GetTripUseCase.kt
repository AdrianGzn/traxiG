package com.adriwebicu.deliverygirls.features.trips.domain.usescases

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetMyTripsUseCase(
    private val repository: TripRepository
) {
    operator fun invoke(): Flow<List<Trip>> {
        return repository.getMyTrips().map { trips ->
            trips.filter { it.dropoff_location.isNotBlank() }
        }
    }
}