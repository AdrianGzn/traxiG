package com.adriwebicu.deliverygirls.features.panic.di

import com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.SseService
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.remote.api.PanicApi
import com.adriwebicu.deliverygirls.features.panic.data.repositories.PanicRepositoryImpl
import com.adriwebicu.deliverygirls.features.panic.domain.repositories.PanicRepository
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
    fun provideSseService(panicApi: PanicApi): SseService {
        return SseService(panicApi)
    }

    @Provides
    @Singleton
    fun providePanicRepository(
        panicApi: PanicApi,
        sseService: SseService
    ): PanicRepository {
        return PanicRepositoryImpl(panicApi, sseService)
    }
}