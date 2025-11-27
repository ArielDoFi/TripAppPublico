// file: com/ariel/tripapp/data/repository/ItineraryRepository.kt
package com.ariel.tripapp.data.repository

import android.util.Log
import com.ariel.tripapp.data.dao.ItineraryEventDao
import com.ariel.tripapp.data.entities.ItineraryEvent
import com.ariel.tripapp.data.firebase.services.ItineraryEventFirebaseService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ItineraryRepository @Inject constructor(
    private val dao: ItineraryEventDao,
    private val firebase: ItineraryEventFirebaseService
) {
    // Obtiene los eventos de un viaje específico.
    suspend fun getEvents(tripId: Int) = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        dao.getEventsForTrip(tripId)
    }

    // Obtiene un evento específico por fecha para un viaje.
    suspend fun getEvent(tripId: Int, date: Date) = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        dao.getEventByDate(tripId, date)
    }

    // Inserta o actualiza un evento del itinerario.
    suspend fun upsert(event: ItineraryEvent) = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        dao.upsert(event)
    }

    // Elimina un evento del itinerario.
    suspend fun delete(event: ItineraryEvent) = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        dao.delete(event)

        try {
            firebase.delete(event.id)
        } catch (e: Exception) {
            Log.e("ItineraryRepo", "Error al borrar el evento en Firebase: ${e.message}")
        }
    }
}