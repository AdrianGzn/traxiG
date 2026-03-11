package com.adriwebicu.deliverygirls.features.panic.data.repositories

import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.api.PanicApi
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.mapper.toDomain
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicAlertDto
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicStatusUpdateDto
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PanicRepositoryImpl @Inject constructor(
    private val api: PanicApi
) : PanicRepository {

    override suspend fun createPanicAlert(
        driverLatitude: Double,
        driverLongitude: Double,
        passengerLatitude: Double,
        passengerLongitude: Double
    ): Result<PanicAlert> {
        return try {
            val request = PanicAlertDto(
                driver_latitude = driverLatitude,
                driver_longitude = driverLongitude,
                passenger_latitude = passengerLatitude,
                passenger_longitude = passengerLongitude
            )

            Timber.d("Enviando alerta de pánico: $request")
            val response = api.createPanicAlert(request)
            Timber.d("Respuesta: $response")

            Result.success(response.toDomain())
        } catch (e: Exception) {
            Timber.e(e, "Error al enviar alerta de pánico")
            Result.failure(e)
        }
    }

    override suspend fun getAllPanics(): Result<List<PanicAlert>> {
        return try {
            val response = api.getAllPanics()
            Result.success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Timber.e(e, "Error al obtener todas las alertas")
            Result.failure(e)
        }
    }

    override suspend fun getMyPanics(): Result<List<PanicAlert>> {
        return try {
            val response = api.getMyPanics()
            Result.success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Timber.e(e, "Error al obtener mis alertas")
            Result.failure(e)
        }
    }

    override suspend fun getPanicById(panicId: Int): Result<PanicAlert> {
        return try {
            val response = api.getPanicById(panicId)
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Timber.e(e, "Error al obtener alerta por ID")
            Result.failure(e)
        }
    }

    override suspend fun updatePanicStatus(panicId: Int, status: String): Result<PanicAlert> {
        return try {
            val request = PanicStatusUpdateDto(status = status)
            Timber.d("Actualizando estado de pánico $panicId a $status")
            val response = api.updatePanicStatus(panicId, request)
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Timber.e(e, "Error al actualizar estado de pánico")
            Result.failure(e)
        }
    }
}