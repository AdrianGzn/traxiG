package com.adriwebicu.deliverygirls.features.trips.data.datasourses.remote.model

data class TripsResponse(
    val data: List<TripsDto>
)

data class TripsDto(
    val exerciseId: String,
    val name: String,
    val gifUrl: String,
    val targetMuscles: List<String>,
    val instructions: List<String>
)
