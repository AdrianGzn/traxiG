package com.adriwebicu.deliverygirls.core.di

import com.adriwebicu.deliverygirls.core.hardware.data.AndroidGpsManager
import com.adriwebicu.deliverygirls.core.hardware.data.AndroidSoundManager
import com.adriwebicu.deliverygirls.core.hardware.data.AndroidVibratorManager
import com.adriwebicu.deliverygirls.core.hardware.domain.GpsManager
import com.adriwebicu.deliverygirls.core.hardware.domain.SoundManager
import com.adriwebicu.deliverygirls.core.hardware.domain.VibratorManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HardwareModule {

    @Binds
    @Singleton
    abstract fun bindGpsManager(
        impl: AndroidGpsManager
    ): GpsManager

    @Binds
    @Singleton
    abstract fun bindVibratorManager(
        impl: AndroidVibratorManager
    ): VibratorManager

    @Binds
    @Singleton
    abstract fun bindSoundManager(
        impl: AndroidSoundManager
    ): SoundManager
}