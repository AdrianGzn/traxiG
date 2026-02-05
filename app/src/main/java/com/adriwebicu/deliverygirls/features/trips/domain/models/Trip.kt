package com.adriwebicu.deliverygirls.features.trips.domain.models

data class Trip (
    val exerciseId: String,
    val name: String,
    val gifUrl: String,
    val targetMuscles: List<String>,
    val instructions: List<String>
)