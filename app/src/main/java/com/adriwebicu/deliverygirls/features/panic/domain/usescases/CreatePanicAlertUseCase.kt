package com.adriwebicu.deliverygirls.features.panic.domain.usecases

import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.core.firebase.FirebaseRealtimeManager
import com.adriwebicu.deliverygirls.features.panic.domain.repository.PanicRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class CreatePanicAlertUseCase @Inject constructor(
    private val repository: PanicRepository,
    private val tokenManager: TokenManager
) {
    suspend operator fun invoke(
        driverLatitude: Double,
        driverLongitude: Double,
        passengerLatitude: Double,
        passengerLongitude: Double
    ): Result<FirebaseRealtimeManager.PanicData> {
        return try {
            val currentUserId = tokenManager.getUserId() ?: throw Exception("User not logged in")
            val currentUserRole = tokenManager.getRole() ?: throw Exception("User role not found")

            val panicData = FirebaseRealtimeManager.PanicData(
                id = 0,
                date = getCurrentTimestamp(),
                status = "PENDING",
                driver_id = if (currentUserRole.equals("DRIVER", ignoreCase = true)) currentUserId else 0,
                driver_latitude = driverLatitude,
                driver_longitude = driverLongitude,
                passenger_id = if (currentUserRole.equals("PASSENGER", ignoreCase = true)) currentUserId else 0,
                passenger_latitude = passengerLatitude,
                passenger_longitude = passengerLongitude,
                trip_id = null
            )

            repository.createPanic(panicData)
            Result.success(panicData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())
    }
}