package com.adriwebicu.deliverygirls.core.di

import com.adriwebicu.deliverygirls.core.firebase.FirebaseAuthManager
import com.adriwebicu.deliverygirls.core.firebase.FirebaseRealtimeManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuthManager(): FirebaseAuthManager {
        return FirebaseAuthManager()
    }

    @Provides
    @Singleton
    fun provideFirebaseRealtimeManager(): FirebaseRealtimeManager {
        return FirebaseRealtimeManager()
    }
}