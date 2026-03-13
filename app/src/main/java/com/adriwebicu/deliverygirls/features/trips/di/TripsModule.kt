package com.adriwebicu.deliverygirls.features.trips.di

import com.adriwebicu.deliverygirls.core.network.TripsApi
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.dao.TripDao
import com.adriwebicu.deliverygirls.features.trips.data.repositories.TripsRepositoryImpl
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.*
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
    fun provideTripRepository(api: TripsApi, dao: TripDao): TripRepository {
        return TripsRepositoryImpl(api, dao)
    }

    @Provides
    @Singleton
    fun provideGetMyTripsUseCase(repository: TripRepository): GetMyTripsUseCase {
        return GetMyTripsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideRefreshMyTripsUseCase(repository: TripRepository): RefreshMyTripsUseCase {
        return RefreshMyTripsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetTripByIdUseCase(repository: TripRepository): GetTripByIdUseCase {
        return GetTripByIdUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideCreateTripUseCase(repository: TripRepository): CreateTripUseCase {
        return CreateTripUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUpdateTripStatusUseCase(repository: TripRepository): UpdateTripStatusUseCase {
        return UpdateTripStatusUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideDeleteTripUseCase(repository: TripRepository): DeleteTripUseCase {
        return DeleteTripUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetAvailableTripsUseCase(repository: TripRepository): GetAvailableTripsUseCase {
        return GetAvailableTripsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSendPanicAlertUseCase(repository: TripRepository): SendPanicAlertUseCase {
        return SendPanicAlertUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideTakeTripUseCase(repository: TripRepository): TakeTripUseCase {
        return TakeTripUseCase(repository)
    }
}