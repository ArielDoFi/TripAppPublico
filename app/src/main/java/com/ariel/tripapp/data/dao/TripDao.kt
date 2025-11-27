package com.ariel.tripapp.data.dao

import androidx.room.*
import com.ariel.tripapp.data.entities.Trip
import com.ariel.tripapp.data.entities.TripWithUsers
import kotlinx.coroutines.flow.Flow

// DAO para manejar operaciones CRUD de Trip en la base de datos local
@Dao
interface TripDao {

    // Inserta o reemplaza un viaje y devuelve su ID
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: Trip): Long

    // Obtiene un viaje por su ID; retorna null si no existe
    @Query("SELECT * FROM trips WHERE tripId = :tripId")
    suspend fun getTripById(tripId: Int): Trip?

    // Recupera un viaje junto con sus usuarios relacionados
    @Transaction
    @Query("SELECT * FROM trips WHERE tripId = :tripId")
    suspend fun getAllTripsWithUsers(tripId: Int): TripWithUsers?

    // Actualiza los datos de un viaje existente
    @Update
    suspend fun updateTrip(trip: Trip)

    // Elimina un viaje específico
    @Delete
    suspend fun deleteTrip(trip: Trip)

    // Borra un viaje según su ID
    @Query("DELETE FROM trips WHERE tripId = :id")
    suspend fun deleteById(id: Int)

    // Obtiene la lista de viajes en los que participa un usuario
    @Transaction
    @Query(
        """
        SELECT * FROM trips
        INNER JOIN user_trip_cross_ref ON trips.tripId = user_trip_cross_ref.tripId
        WHERE user_trip_cross_ref.userId = :userId
        """
    )
    suspend fun getTripsForUser(userId: Int): List<TripWithUsers>

    // Elimina todos los viajes de la tabla
    @Query("DELETE FROM trips")
    suspend fun clearAll()

    // Observa todos los viajes como Flow para recibir actualizaciones en tiempo real
    @Query("SELECT * FROM trips")
    fun getAllTripsFlow(): Flow<List<Trip>>

    // Observa los viajes de un usuario específico como Flow
    @Query(
        """
        SELECT * FROM trips
        INNER JOIN user_trip_cross_ref ON trips.tripId = user_trip_cross_ref.tripId
        WHERE user_trip_cross_ref.userId = :userId
        """
    )
    fun getTripsForUserFlow(userId: Int): Flow<List<Trip>>
}
