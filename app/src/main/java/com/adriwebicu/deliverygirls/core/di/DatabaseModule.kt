package com.adriwebicu.deliverygirls.core.di

import android.content.Context
import androidx.room.Room
import com.adriwebicu.deliverygirls.core.database.AppDatabase
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.dao.PanicDao
import com.adriwebicu.deliverygirls.features.trips.data.datasourses.local.dao.TripDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "delivery_girls_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideTripDao(database: AppDatabase): TripDao {
        return database.tripDao()
    }

    @Provides
    fun providePanicDao(database: AppDatabase): PanicDao {
        return database.panicDao()
    }
}