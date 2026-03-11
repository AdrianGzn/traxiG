package com.adriwebicu.deliverygirls.features.panic.data.di

import com.adriwebicu.deliverygirls.features.panic.data.repositories.PanicRepositoryImpl
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PanicRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPanicRepository(
        panicRepositoryImpl: PanicRepositoryImpl
    ): PanicRepository
}