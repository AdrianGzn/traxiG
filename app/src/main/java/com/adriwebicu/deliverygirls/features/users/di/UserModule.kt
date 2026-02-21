package com.adriwebicu.deliverygirls.features.users.di

import com.adriwebicu.deliverygirls.core.di.AppContainer
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.TakeTripUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.UpdateCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.DeactivateCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetAllDriversUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetUserByIdUseCase
import com.adriwebicu.deliverygirls.features.users.presentation.viewmodels.UserProfileViewModelFactory
import com.adriwebicu.deliverygirls.features.users.presentation.viewmodels.UserDetailViewModelFactory
import com.adriwebicu.deliverygirls.features.users.presentation.viewmodels.DriversViewModelFactory

class UserModule(
    private val appContainer: AppContainer
) {

    // Use Cases providers
    private fun provideGetCurrentUserUseCase() =
        GetCurrentUserUseCase(appContainer.userRepository)

    private fun provideUpdateCurrentUserUseCase() =
        UpdateCurrentUserUseCase(appContainer.userRepository)

    private fun provideDeactivateCurrentUserUseCase() =
        DeactivateCurrentUserUseCase(appContainer.userRepository)

    private fun provideGetAllDriversUseCase() =
        GetAllDriversUseCase(appContainer.userRepository)

    private fun provideGetUserByIdUseCase() =
        GetUserByIdUseCase(appContainer.userRepository)

    // ViewModel Factories
    fun provideUserProfileViewModelFactory() =
        UserProfileViewModelFactory(
            getCurrentUserUseCase = provideGetCurrentUserUseCase(),
            updateCurrentUserUseCase = provideUpdateCurrentUserUseCase(),
            deactivateCurrentUserUseCase = provideDeactivateCurrentUserUseCase()
        )

    fun provideUserDetailViewModelFactory() =
        UserDetailViewModelFactory(
            getUserByIdUseCase = provideGetUserByIdUseCase()
        )

    fun provideDriversViewModelFactory() =
        DriversViewModelFactory(
            getAllDriversUseCase = provideGetAllDriversUseCase()
        )
    fun provideTakeTripUseCase(repository: TripRepository): TakeTripUseCase {
        return TakeTripUseCase(repository)
    }

}