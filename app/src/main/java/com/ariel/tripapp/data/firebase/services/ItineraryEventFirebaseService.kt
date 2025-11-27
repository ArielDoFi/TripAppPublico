package com.ariel.tripapp.data.firebase.services

import com.ariel.tripapp.data.entities.ItineraryEvent
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ItineraryEventFirebaseService @Inject constructor() {
    private val col = FirebaseFirestore.getInstance().collection("itinerary_events")

    // Obtiene todos los eventos del itinerario
    suspend fun fetchAll(): List<ItineraryEvent> =
        col.get().await()
            .documents
            .mapNotNull { it.toObject(ItineraryEvent::class.java) }

    // Guarda o actualiza un evento
    suspend fun save(event: ItineraryEvent) {
        col.document(event.id.toString()).set(event).await()
    }

    // Elimina un evento por su ID
    suspend fun delete(eventId: Int) {
        col.document(eventId.toString()).delete().await()
    }

    // Obtiene eventos asociados a una lista de IDs de viaje (en bloques de 30)
    suspend fun fetchEventsForTripIds(tripIds: List<Int>): List<ItineraryEvent> {
        if (tripIds.isEmpty()) return emptyList()

        val events = mutableListOf<ItineraryEvent>()
        tripIds.chunked(30).forEach { chunk ->
            try {
                val querySnapshot = col
                    .whereIn("tripId", chunk)
                    .get()
                    .await()
                events.addAll(querySnapshot.documents.mapNotNull { it.toObject(ItineraryEvent::class.java) })
            } catch (e: Exception) {
                println("Error al obtener eventos para los viajes: $chunk, error: ${e.message}")
            }
        }
        return events
    }

    // Escucha cambios en los eventos del itinerario
    fun listen(onChange: (List<ItineraryEvent>) -> Unit) {
        col.addSnapshotListener { snap, _ ->
            val list = snap?.documents
                ?.mapNotNull { it.toObject(ItineraryEvent::class.java) }
                ?: emptyList()
            onChange(list)
        }
    }
}
