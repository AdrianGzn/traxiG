package com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.mapper

import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.model.PanicResponseDto
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert

fun PanicResponseDto.toDomain(): PanicAlert {
    return PanicAlert(
        id = this.id,
        date = this.date,
        status = this.status,
        driverId = this.driver_id,
        driverLatitude = this.driver_latitude,
        driverLongitude = this.driver_longitude,
        driverEmail = this.driver_email,
        driverPhone = this.driver_phone,
        driverName = this.driver_name,
        passengerId = this.passenger_id,
        passengerLatitude = this.passenger_latitude,
        passengerLongitude = this.passenger_longitude,
        passengerEmail = this.passenger_email,
        passengerPhone = this.passenger_phone,
        passengerName = this.passenger_name
    )
}