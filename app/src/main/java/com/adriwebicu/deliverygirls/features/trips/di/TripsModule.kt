package com.adriwebicu.deliverygirls.features.trips.di

import com.adriwebicu.deliverygirls.core.di.AppContainer
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.CreateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripByIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetMyTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.UpdateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.CreateTripViewModelFactory
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModelFactory
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModelFactory

class TripsModule(
    private val appContainer: AppContainer
) {

    private fun provideGetTripsUseCase() =
        GetMyTripsUseCase(appContainer.exerciseRepository)

    private fun provideGetTripByIdUseCase() =
        GetTripByIdUseCase(appContainer.exerciseRepository)

    private fun provideCreateTripUseCase() =
        CreateTripUseCase(appContainer.exerciseRepository)

    private fun provideUpdateTripUseCase() =
        UpdateTripUseCase(appContainer.exerciseRepository)

    private fun provideDeleteTripUseCase() =
        DeleteTripUseCase(appContainer.exerciseRepository)

    fun provideTripsViewModelFactory() =
        TripsViewModelFactory(
            getTripsUseCase = provideGetTripsUseCase(),
            deleteTripUseCase = provideDeleteTripUseCase()
        )

    fun provideTripDetailViewModelFactory() =
        TripDetailViewModelFactory(
            getTripByIdUseCase = provideGetTripByIdUseCase(),
            updateTripUseCase = provideUpdateTripUseCase(),
            deleteTripUseCase = provideDeleteTripUseCase()
        )

    fun provideCreateTripViewModelFactory() =
        CreateTripViewModelFactory(
            createTripUseCase = provideCreateTripUseCase()
        )
}
