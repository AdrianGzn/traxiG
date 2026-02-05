package com.adriwebicu.deliverygirls.features.trips.di

import com.adriwebicu.deliverygirls.core.di.AppContainer
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.GetTripsUseCase
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModelFactory

class TripsModule(
    private val appContainer: AppContainer
) {

    private fun provideGetTripsUseCase(): GetTripsUseCase {
        return GetTripsUseCase(appContainer.exerciseRepository)
    }

    fun provideTripsViewModelFactory(): TripsViewModelFactory {
        return TripsViewModelFactory(
            provideGetTripsUseCase()
        )
    }
}
