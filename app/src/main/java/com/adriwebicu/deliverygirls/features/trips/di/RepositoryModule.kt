package com.adriwebicu.deliverygirls.features.trips.di

import com.adriwebicu.deliverygirls.features.trips.data.repositories.TripsRepositoryImpl
import com.adriwebicu.deliverygirls.features.trips.domain.repositories.TripRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTripRepository(
        tripsRepositoryImpl: TripsRepositoryImpl
    ): TripRepository
}