package com.adriwebicu.deliverygirls.features.trips.domain.usecase

import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTripByIdUseCase @Inject constructor(
    private val repository: TripRepository
) {
    operator fun invoke(tripId: Int): Flow<Trip> {
        return repository.getTripById(tripId)
    }
}