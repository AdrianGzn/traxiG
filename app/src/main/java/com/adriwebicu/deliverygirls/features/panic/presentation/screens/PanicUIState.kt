package com.adriwebicu.deliverygirls.features.panic.presentation.screens

import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert

data class PanicUIState(
    val isLoading: Boolean = false,
    val myPanics: List<PanicAlert> = emptyList(),
    val lastPanicAlert: PanicAlert? = null,
    val error: String? = null
)