package com.adriwebicu.deliverygirls.features.panic.data.repositories

import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.api.PanicApi
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicAlertDto
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicSSEMessage
import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicStatusUpdateDto
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.HttpException
import timber.log.Timber
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton
import com.google.gson.Gson
import kotlinx.coroutines.flow.flowOn

@Singleton
class PanicRepositoryImpl @Inject constructor(
    private val panicApi: PanicApi,
    private val gson: Gson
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
            Result.success(response.toDomain())
        } catch (e: HttpException) {
            Result.failure(Exception("Error HTTP: ${e.code()} - ${e.message()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAllPanics(): Result<List<PanicAlert>> {
        return try {
            val response = panicApi.getAllPanics()
            Result.success(response.map { it.toDomain() })
        } catch (e: HttpException) {
            Result.failure(Exception("Error HTTP: ${e.code()} - ${e.message()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMyPanics(): Result<List<PanicAlert>> {
        return try {
            val response = panicApi.getMyPanics()
            Result.success(response.map { it.toDomain() })
        } catch (e: HttpException) {
            Result.failure(Exception("Error HTTP: ${e.code()} - ${e.message()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPanicById(panicId: Int): Result<PanicAlert> {
        return try {
            val response = panicApi.getPanicById(panicId)
            Result.success(response.toDomain())
        } catch (e: HttpException) {
            Result.failure(Exception("Error HTTP: ${e.code()} - ${e.message()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePanicStatus(panicId: Int, status: String): Result<PanicAlert> {
        return try {
            val updateDto = PanicStatusUpdateDto(status = status)
            val response = panicApi.updatePanicStatus(panicId, updateDto)
            Result.success(response.toDomain())
        } catch (e: HttpException) {
            Result.failure(Exception("Error HTTP: ${e.code()} - ${e.message()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observePanicAlerts(): Flow<PanicAlert> = callbackFlow {
        var isActive = true
        var reader: BufferedReader? = null

        try {
            val response = panicApi.connectToPanicSSE()

            if (!response.isSuccessful) {
                close(Exception("Error connecting to SSE: ${response.code()}"))
                return@callbackFlow
            }

            val responseBody = response.body() ?: run {
                close(Exception("Empty response body"))
                return@callbackFlow
            }

            reader = BufferedReader(InputStreamReader(responseBody.byteStream()))

            while (isActive) {
                val line = reader.readLine() ?: break

                if (line.startsWith("data: ")) {
                    val jsonData = line.substring(6)

                    try {
                        val message = gson.fromJson(jsonData, PanicSSEMessage::class.java)

                        if (message.type == "panic_alert" && message.data != null) {
                            trySend(message.data.toDomain())
                        } else if (message.type == "connected") {
                            Timber.d("SSE connected: ${message.message}")
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "Error parsing SSE message")
                    }
                }
            }
        } catch (e: Exception) {
            if (isActive) {
                close(e)
            }
        } finally {
            reader?.close()
        }

        awaitClose {
            isActive = false
            reader?.close()
        }
    }.flowOn(Dispatchers.IO)
}