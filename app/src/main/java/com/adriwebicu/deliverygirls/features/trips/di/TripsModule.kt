package com.adriwebicu.deliverygirls.features.trips.di

import com.adriwebicu.deliverygirls.core.di.AppContainer
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.CreateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.DeleteTripUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripByIdUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.UpdateTripUseCase
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.CreateTripViewModelFactory
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModelFactory
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModelFactory

class TripsModule(
    private val appContainer: AppContainer
) {

    // Casos de uso
    private fun provideGetTripsUseCase(): GetTripsUseCase {
        return GetTripsUseCase(appContainer.exerciseRepository)
    }

    private fun provideGetTripByIdUseCase(): GetTripByIdUseCase {
        return GetTripByIdUseCase(appContainer.exerciseRepository)
    }

    private fun provideCreateTripUseCase(): CreateTripUseCase {
        return CreateTripUseCase(appContainer.exerciseRepository)
    }

    private fun provideUpdateTripUseCase(): UpdateTripUseCase {
        return UpdateTripUseCase(appContainer.exerciseRepository)
    }

    private fun provideDeleteTripUseCase(): DeleteTripUseCase {
        return DeleteTripUseCase(appContainer.exerciseRepository)
    }

    // Factories de ViewModels
    fun provideTripsViewModelFactory(): TripsViewModelFactory {
        return TripsViewModelFactory(
            getTripsUseCase = provideGetTripsUseCase(),
            deleteTripUseCase = provideDeleteTripUseCase()
        )
    }

    fun provideTripDetailViewModelFactory(): TripDetailViewModelFactory {
        return TripDetailViewModelFactory(
            getTripByIdUseCase = provideGetTripByIdUseCase(),
            updateTripUseCase = provideUpdateTripUseCase(),
            deleteTripUseCase = provideDeleteTripUseCase()
        )
    }

    fun provideCreateTripViewModelFactory(): CreateTripViewModelFactory {
        return CreateTripViewModelFactory(
            createTripUseCase = provideCreateTripUseCase()
        )
    }
}