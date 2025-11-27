package com.ariel.tripapp.data.database

import android.content.Context
import androidx.room.*
import com.ariel.tripapp.data.Converters
import com.ariel.tripapp.data.dao.*
import com.ariel.tripapp.data.entities.*

@Database(
    entities = [
        User::class,
        Destination::class,
        Trip::class,
        ItineraryEvent::class,
        UserTripCrossRef::class    // Entidad de cruce para relaciones usuario-viaje
    ],
    version = 2,                  // Versión actual de la base de datos (incrementada por cambios en UserTripCrossRef)
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // Devuelve el DAO para gestionar usuarios
    abstract fun userDao(): UserDao

    // Devuelve el DAO para gestionar destinos
    abstract fun destinationDao(): DestinationDao

    // Devuelve el DAO para gestionar viajes
    abstract fun tripDao(): TripDao

    // Devuelve el DAO para gestionar eventos de itinerario
    abstract fun itineraryEventDao(): ItineraryEventDao

    // Devuelve el DAO para gestionar la tabla de cruce usuario-viaje
    abstract fun userTripCrossRefDao(): UserTripCrossRefDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null  // Instancia única de la base de datos

        // Retorna la instancia de AppDatabase; la crea si no existe
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tripapp_database"
                )
                .fallbackToDestructiveMigration() // Permite recrear la BD si cambia el esquema
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
