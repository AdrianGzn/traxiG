package com.adriwebicu.deliverygirls.features.trips.domain.usescases
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository

import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.PanicAlertDto

class SendPanicAlertUseCase(private val repository: TripRepository) {
    suspend operator fun invoke(alert: PanicAlertDto): Result<Unit> {
        return repository.sendPanicAlert(alert)
    }
}
