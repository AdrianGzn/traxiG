package com.adriwebicu.deliverygirls.features.panic.data.mappers

import com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.model.PanicResponseDto
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert

fun PanicResponseDto.toPanicAlert(): PanicAlert {
    return PanicAlert(
        id = id,
        date = date,
        status = status,
        driverId = driver_id,
        driverLatitude = driver_latitude,
        driverLongitude = driver_longitude,
        driverEmail = driver_email ?: "",
        driverPhone = driver_phone ?: "",
        driverName = driver_name ?: "",
        passengerId = passenger_id,
        passengerLatitude = passenger_latitude,
        passengerLongitude = passenger_longitude,
        passengerEmail = passenger_email ?: "",
        passengerPhone = passenger_phone ?: "",
        passengerName = passenger_name ?: ""
    )
}