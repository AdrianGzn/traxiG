package com.adriwebicu.deliverygirls.features.panic.data.repositories

import com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.SseService
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.api.PanicApi
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.model.PanicAlertDto
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.model.PanicStatusUpdateDto
import com.adriwebicu.deliverygirls.features.panic.data.mappers.toPanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import kotlinx.coroutines.flow.Flow
import timber.log.Timber
import javax.inject.Inject

class PanicRepositoryImpl @Inject constructor(
    private val panicApi: PanicApi,
    private val sseService: SseService
) : PanicRepository {

    override suspend fun createPanicAlert(
        driverLatitude: Double,
        driverLongitude: Double,
        passengerLatitude: Double,
        passengerLongitude: Double
    ): Result<PanicAlert> {
        return try {
            val dto = PanicAlertDto(
                driver_latitude = driverLatitude,
                driver_longitude = driverLongitude,
                passenger_latitude = passengerLatitude,
                passenger_longitude = passengerLongitude
            )
            val response = panicApi.createPanicAlert(dto)
            Result.success(response.toPanicAlert())
        } catch (e: Exception) {
            Timber.e(e, "Error creating panic alert")
            Result.failure(e)
        }
    }

    override suspend fun getAllPanics(): Result<List<PanicAlert>> {
        return try {
            val response = panicApi.getAllPanics()
            Result.success(response.map { it.toPanicAlert() })
        } catch (e: Exception) {
            Timber.e(e, "Error getting all panics")
            Result.failure(e)
        }
    }

    override suspend fun getMyPanics(): Result<List<PanicAlert>> {
        return try {
            val response = panicApi.getMyPanics()
            Result.success(response.map { it.toPanicAlert() })
        } catch (e: Exception) {
            Timber.e(e, "Error getting my panics")
            Result.failure(e)
        }
    }

    override suspend fun getPanicById(panicId: Int): Result<PanicAlert> {
        return try {
            val response = panicApi.getPanicById(panicId)
            Result.success(response.toPanicAlert())
        } catch (e: Exception) {
            Timber.e(e, "Error getting panic by id")
            Result.failure(e)
        }
    }

    override suspend fun updatePanicStatus(panicId: Int, status: String): Result<PanicAlert> {
        return try {
            val updateDto = PanicStatusUpdateDto(status = status)
            val response = panicApi.updatePanicStatus(panicId, updateDto)
            Result.success(response.toPanicAlert())
        } catch (e: Exception) {
            Timber.e(e, "Error updating panic status")
            Result.failure(e)
        }
    }

    override fun observePanicAlerts(): Flow<PanicAlert> {
        Timber.d("PanicRepository - 🔵 Starting SSE observation")
        val flow = sseService.connect()
        Timber.d("PanicRepository - 🔵 SSE flow created: $flow")
        return flow
    }
}