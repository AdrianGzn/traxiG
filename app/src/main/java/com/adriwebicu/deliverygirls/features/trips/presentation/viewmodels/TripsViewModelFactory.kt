package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripsUseCase

class TripsViewModelFactory(
    private val getTripsUseCase: GetTripsUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TripsViewModel::class.java)) {
            return TripsViewModel(getTripsUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
