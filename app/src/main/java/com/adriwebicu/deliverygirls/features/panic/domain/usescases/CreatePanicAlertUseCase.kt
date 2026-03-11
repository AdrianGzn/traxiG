package com.adriwebicu.deliverygirls.features.panic.domain.usecases

import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import javax.inject.Inject

class CreatePanicAlertUseCase @Inject constructor(
    private val repository: PanicRepository
) {
    suspend operator fun invoke(
        driverLatitude: Double,
        driverLongitude: Double,
        passengerLatitude: Double,
        passengerLongitude: Double
    ): Result<PanicAlert> {
        return repository.createPanicAlert(
            driverLatitude = driverLatitude,
            driverLongitude = driverLongitude,
            passengerLatitude = passengerLatitude,
            passengerLongitude = passengerLongitude
        )
    }
}