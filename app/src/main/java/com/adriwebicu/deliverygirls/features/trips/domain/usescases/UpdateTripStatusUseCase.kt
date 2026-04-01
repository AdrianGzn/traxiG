package com.adriwebicu.deliverygirls.features.trips.domain.usecase

import com.adriwebicu.deliverygirls.features.trips.domain.repository.TripRepository
import javax.inject.Inject

class UpdateTripStatusUseCase @Inject constructor(
    private val repository: TripRepository
) {
    suspend operator fun invoke(tripId: Int, status: String) {
        repository.updateTripStatus(tripId, status)
    }
}