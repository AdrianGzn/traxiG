package com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model

import com.google.gson.annotations.SerializedName
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert

data class PanicAlertDto(
    val driver_latitude: Double,
    val driver_longitude: Double,
    val passenger_latitude: Double,
    val passenger_longitude: Double
)

data class PanicResponseDto(
    val id: Int,
    val date: String,
    val status: String,
    val driver_id: Int,
    val driver_latitude: Double,
    val driver_longitude: Double,
    val driver_email: String?,
    val driver_phone: String?,
    val driver_name: String?,
    val passenger_id: Int,
    val passenger_latitude: Double,
    val passenger_longitude: Double,
    val passenger_email: String?,
    val passenger_phone: String?,
    val passenger_name: String?
) {
    fun toDomain(): PanicAlert = PanicAlert(
        id = id,
        date = date,
        status = status,
        driverId = driver_id,
        driverLatitude = driver_latitude,
        driverLongitude = driver_longitude,
        driverEmail = driver_email,
        driverPhone = driver_phone,
        driverName = driver_name,
        passengerId = passenger_id,
        passengerLatitude = passenger_latitude,
        passengerLongitude = passenger_longitude,
        passengerEmail = passenger_email,
        passengerPhone = passenger_phone,
        passengerName = passenger_name
    )
}

data class PanicStatusUpdateDto(
    val status: String
)

data class PanicSSEMessage(
    val type: String,
    val data: PanicResponseDto?,
    val timestamp: String,
    val message: String?
)