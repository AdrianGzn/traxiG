package com.adriwebicu.deliverygirls.features.trips.di

import com.adriwebicu.deliverygirls.features.auth.domain.usecase.GetCurrentUserIdUseCase
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.GetCurrentUserRoleUseCase
import com.adriwebicu.deliverygirls.features.trips.data.repository.TripRepositoryImpl
import com.adriwebicu.deliverygirls.features.trips.domain.repository.TripRepository
import com.adriwebicu.deliverygirls.features.trips.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TripModule {

    @Provides
    @Singleton
    fun provideTripRepository(repository: TripRepositoryImpl): TripRepository {
        return repository
    }

    @Provides
    @Singleton
    fun provideGetMyTripsUseCase(
        repository: TripRepository,
        getCurrentUserIdUseCase: GetCurrentUserIdUseCase
    ): GetMyTripsUseCase {
        return GetMyTripsUseCase(repository, getCurrentUserIdUseCase)
    }

    @Provides
    @Singleton
    fun provideGetAvailableTripsUseCase(repository: TripRepository): GetAvailableTripsUseCase {
        return GetAvailableTripsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetTripByIdUseCase(repository: TripRepository): GetTripByIdUseCase {
        return GetTripByIdUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideCreateTripUseCase(
        repository: TripRepository,
        getCurrentUserIdUseCase: GetCurrentUserIdUseCase
    ): CreateTripUseCase {
        return CreateTripUseCase(repository, getCurrentUserIdUseCase)
    }

    @Provides
    @Singleton
    fun provideUpdateTripStatusUseCase(repository: TripRepository): UpdateTripStatusUseCase {
        return UpdateTripStatusUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideAcceptTripUseCase(
        repository: TripRepository,
        getCurrentUserIdUseCase: GetCurrentUserIdUseCase
    ): AcceptTripUseCase {
        return AcceptTripUseCase(repository, getCurrentUserIdUseCase)
    }

    @Provides
    @Singleton
    fun provideDeleteTripUseCase(repository: TripRepository): DeleteTripUseCase {
        return DeleteTripUseCase(repository)
    }
}