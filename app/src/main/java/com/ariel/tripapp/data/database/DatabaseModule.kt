package com.ariel.tripapp.data.database

import android.content.Context
import androidx.room.Room
import com.ariel.tripapp.data.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // Provee la instancia única de AppDatabase usando Room
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "tripapp_database"
        ).build()

    // Provee el DAO para operaciones sobre usuarios
    @Provides
    fun provideUserDao(database: AppDatabase): UserDao =
        database.userDao()

    // Provee el DAO para operaciones sobre destinos
    @Provides
    fun provideDestinationDao(database: AppDatabase): DestinationDao =
        database.destinationDao()

    // Provee el DAO para operaciones sobre viajes
    @Provides
    fun provideTripDao(database: AppDatabase): TripDao =
        database.tripDao()

    // Provee el DAO para operaciones sobre eventos de itinerario
    @Provides
    fun provideItineraryEventDao(database: AppDatabase): ItineraryEventDao =
        database.itineraryEventDao()

    // Provee el DAO para gestionar la relación usuario–viaje
    @Provides
    fun provideUserTripCrossRefDao(database: AppDatabase): UserTripCrossRefDao =
        database.userTripCrossRefDao()
}
