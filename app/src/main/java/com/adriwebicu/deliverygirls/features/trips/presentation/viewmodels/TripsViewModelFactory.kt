package com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.LoginUseCase
import com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels.LoginViewModel
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.CreateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetAvailableTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripByIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetMyTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.TakeTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.UpdateTripStatusUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.SendPanicAlertUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetCurrentUserUseCase

class TripsViewModelFactory(
    private val getTripByIdUseCase: GetTripByIdUseCase,
    private val updateTripUseCase: UpdateTripStatusUseCase,
    private val getTripsUseCase: GetMyTripsUseCase,
    private val deleteTripUseCase: DeleteTripUseCase,
    private val takeTripUseCase: TakeTripUseCase,
    private val getAvailableTripsUseCase: GetAvailableTripsUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val sendPanicAlertUseCase: SendPanicAlertUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TripsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TripsViewModel(
                getTripsUseCase,
                deleteTripUseCase,
                takeTripUseCase,
                getAvailableTripsUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class TripDetailViewModelFactory(
    private val getTripByIdUseCase: GetTripByIdUseCase,
    private val updateTripUseCase: UpdateTripStatusUseCase,
    private val deleteTripUseCase: DeleteTripUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val sendPanicAlertUseCase: SendPanicAlertUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TripDetailViewModel(
            getTripByIdUseCase,
            updateTripUseCase,
            deleteTripUseCase,
            getCurrentUserUseCase,
            sendPanicAlertUseCase
        ) as T
    }
}

class CreateTripViewModelFactory(
    private val createTripUseCase: CreateTripUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreateTripViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CreateTripViewModel(
                createTripUseCase,
                getCurrentUserUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
