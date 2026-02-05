package com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.mapper

import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsDto
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model.TripsResponse
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip


fun TripsDto.toDomain(): Trip {
    return Trip(
        exerciseId = exerciseId,
        name = name,
        gifUrl = gifUrl,
        targetMuscles = targetMuscles,
        instructions = instructions
    )
}


fun TripsResponse.toDomain(): List<Trip> {
    return data.map { it.toDomain() }
}
