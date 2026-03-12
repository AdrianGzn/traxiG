package com.adriwebicu.deliverygirls.features.panic.domain.repositories

import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import kotlinx.coroutines.flow.Flow

interface PanicRepository {
    suspend fun createPanicAlert(
        driverLatitude: Double,
        driverLongitude: Double,
        passengerLatitude: Double,
        passengerLongitude: Double
    ): Result<PanicAlert>

    suspend fun getAllPanics(): Result<List<PanicAlert>>

    suspend fun getMyPanics(): Result<List<PanicAlert>>

    suspend fun getPanicById(panicId: Int): Result<PanicAlert>

    suspend fun updatePanicStatus(panicId: Int, status: String): Result<PanicAlert>

    fun observePanicAlerts(): Flow<PanicAlert>
}