package com.adriwebicu.deliverygirls.features.trips.domain.usecase

import com.adriwebicu.deliverygirls.features.auth.domain.usecase.GetCurrentUserIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMyTripsUseCase @Inject constructor(
    private val repository: TripRepository,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase
) {
    suspend operator fun invoke(): Flow<List<Trip>> {
        val currentUserId = getCurrentUserIdUseCase()
        return repository.getTripsByPassenger(currentUserId)
    }
}