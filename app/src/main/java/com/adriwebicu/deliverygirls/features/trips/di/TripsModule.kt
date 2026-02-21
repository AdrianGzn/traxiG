package com.adriwebicu.deliverygirls.features.trips.di

import com.adriwebicu.deliverygirls.core.di.AppContainer
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.CreateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetAvailableTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetMyTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripByIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.TakeTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.UpdateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.CreateTripViewModelFactory
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModelFactory
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModelFactory
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetCurrentUserUseCase

class TripsModule(
    private val appContainer: AppContainer
) {

    /* ========= USE CASES ========= */

    private fun provideGetTripsUseCase() =
        GetMyTripsUseCase(appContainer.tripRepository)

    private fun provideGetTripByIdUseCase() =
        GetTripByIdUseCase(appContainer.tripRepository)

    private fun provideCreateTripUseCase() =
        CreateTripUseCase(appContainer.tripRepository)

    private fun provideUpdateTripUseCase() =
        UpdateTripUseCase(appContainer.tripRepository)

    private fun provideDeleteTripUseCase() =
        DeleteTripUseCase(appContainer.tripRepository)

    private fun provideGetCurrentUserUseCase() =
        GetCurrentUserUseCase(appContainer.userRepository)

    private fun provideGetAvailableTripsUseCase() =
        GetAvailableTripsUseCase(appContainer.tripRepository)


    /* ========= VIEWMODEL FACTORIES ========= */

    fun provideTripsViewModelFactory() =
        TripsViewModelFactory(
            getTripsUseCase = provideGetTripsUseCase(),
            deleteTripUseCase = provideDeleteTripUseCase(),
            takeTripUseCase = provideTakeTripUseCase(),
            getAvailableTripsUseCase = provideGetAvailableTripsUseCase()
        )

    fun provideTripDetailViewModelFactory() =
        TripDetailViewModelFactory(
            getTripByIdUseCase = provideGetTripByIdUseCase(),
            updateTripUseCase = provideUpdateTripUseCase(),
            deleteTripUseCase = provideDeleteTripUseCase(),
            getCurrentUserUseCase = provideGetCurrentUserUseCase()
        )



    fun provideCreateTripViewModelFactory() =
        CreateTripViewModelFactory(
            createTripUseCase = provideCreateTripUseCase(),
            getCurrentUserUseCase = provideGetCurrentUserUseCase()
        )
    private fun provideTakeTripUseCase() =
        TakeTripUseCase(appContainer.tripRepository)

}
