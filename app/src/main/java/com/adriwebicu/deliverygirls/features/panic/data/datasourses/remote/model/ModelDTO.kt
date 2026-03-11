package com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model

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
)

data class PanicStatusUpdateDto(
    val status: String
)