package com.ariel.tripapp.data.dao

import androidx.room.*
import com.ariel.tripapp.data.entities.ItineraryEvent
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface ItineraryEventDao {

    // Obtiene todos los eventos de un viaje dado su ID
    @Query("SELECT * FROM itinerary_events WHERE tripId = :tripId")
    suspend fun getEventsForTrip(tripId: Int): List<ItineraryEvent>

    // Recupera un evento específico por fecha e ID de viaje; retorna null si no existe
    @Query("SELECT * FROM itinerary_events WHERE tripId = :tripId AND date = :date")
    suspend fun getEventByDate(tripId: Int, date: Date): ItineraryEvent?

    // Inserta o actualiza un evento en la base de datos; devuelve el ID del registro
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: ItineraryEvent): Long

    // Elimina un evento concreto
    @Delete
    suspend fun delete(event: ItineraryEvent)

    // Borra todos los eventos de la tabla
    @Query("DELETE FROM itinerary_events")
    suspend fun clearAll()

    // Observa la lista completa de eventos como Flow para recibir actualizaciones en tiempo real
    @Query("SELECT * FROM itinerary_events")
    fun getAllEventsFlow(): Flow<List<ItineraryEvent>>

    // Obtiene eventos de varios viajes según una lista de tripIds (para sincronización)
    @Query("SELECT * FROM itinerary_events WHERE tripId IN (:tripIds)")
    suspend fun getEventsForTripIds(tripIds: List<Int>): List<ItineraryEvent>

    // Elimina eventos de los viajes cuyos IDs estén en la lista (para sincronización)
    @Query("DELETE FROM itinerary_events WHERE tripId IN (:tripIds)")
    suspend fun deleteEventsForTripIds(tripIds: List<Int>): Int
}
