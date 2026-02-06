package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.CreateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripByIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.UpdateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.CreateTripViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModel

class TripsViewModelFactory(
    private val getTripsUseCase: GetTripsUseCase,
    private val deleteTripUseCase: DeleteTripUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TripsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TripsViewModel(getTripsUseCase, deleteTripUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class TripDetailViewModelFactory(
    private val getTripByIdUseCase: GetTripByIdUseCase,
    private val updateTripUseCase: UpdateTripUseCase,
    private val deleteTripUseCase: DeleteTripUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TripDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TripDetailViewModel(getTripByIdUseCase, updateTripUseCase, deleteTripUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class CreateTripViewModelFactory(
    private val createTripUseCase: CreateTripUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreateTripViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CreateTripViewModel(createTripUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}