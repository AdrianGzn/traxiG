
package com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.model

import com.google.gson.annotations.SerializedName
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert

data class PanicResponseDto(
    val id: Int,
    val date: String,
    val status: String,
    @SerializedName("driver_id") val driver_id: Int,
    @SerializedName("driver_latitude") val driver_latitude: Double,
    @SerializedName("driver_longitude") val driver_longitude: Double,
    @SerializedName("driver_email") val driver_email: String?,
    @SerializedName("driver_phone") val driver_phone: String?,
    @SerializedName("driver_name") val driver_name: String?,
    @SerializedName("passenger_id") val passenger_id: Int,
    @SerializedName("passenger_latitude") val passenger_latitude: Double,
    @SerializedName("passenger_longitude") val passenger_longitude: Double,
    @SerializedName("passenger_email") val passenger_email: String?,
    @SerializedName("passenger_phone") val passenger_phone: String?,
    @SerializedName("passenger_name") val passenger_name: String?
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

data class PanicAlertDto(
    val driver_latitude: Double,
    val driver_longitude: Double,
    val passenger_latitude: Double,
    val passenger_longitude: Double
)

data class PanicStatusUpdateDto(
    val status: String
)

data class PanicSSEMessage(
    val type: String,
    val data: PanicResponseDto?,
    val timestamp: String,
    val message: String?
)