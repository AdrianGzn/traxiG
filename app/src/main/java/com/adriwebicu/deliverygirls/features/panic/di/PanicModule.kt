package com.adriwebicu.deliverygirls.features.panic.di

import com.adriwebicu.deliverygirls.features.panic.data.datasources.remote.api.PanicApi
import com.adriwebicu.deliverygirls.features.panic.data.repositories.PanicRepositoryImpl
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.CreatePanicAlertUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.GetAllPanicsUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.GetMyPanicsUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.GetPanicByIdUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.ObservePanicAlertsUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.UpdatePanicStatusUseCase
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PanicModule {

    @Provides
    @Singleton
    fun providePanicRepository(
        panicApi: PanicApi,
        gson: Gson
    ): PanicRepository {
        return PanicRepositoryImpl(panicApi, gson)
    }

    @Provides
    @Singleton
    fun provideCreatePanicAlertUseCase(
        repository: PanicRepository
    ): CreatePanicAlertUseCase {
        return CreatePanicAlertUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetAllPanicsUseCase(
        repository: PanicRepository
    ): GetAllPanicsUseCase {
        return GetAllPanicsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetMyPanicsUseCase(
        repository: PanicRepository
    ): GetMyPanicsUseCase {
        return GetMyPanicsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetPanicByIdUseCase(
        repository: PanicRepository
    ): GetPanicByIdUseCase {
        return GetPanicByIdUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUpdatePanicStatusUseCase(
        repository: PanicRepository
    ): UpdatePanicStatusUseCase {
        return UpdatePanicStatusUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideObservePanicAlertsUseCase(
        repository: PanicRepository
    ): ObservePanicAlertsUseCase {
        return ObservePanicAlertsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }
}