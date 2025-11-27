package com.ariel.tripapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

// Entidad que representa un evento del itinerario de un viaje
@Entity(tableName = "itinerary_events")
data class ItineraryEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,                 // ID único generado automáticamente para cada evento

    val tripId: Int = 0,             // ID del viaje al que pertenece este evento

    val date: Date = Date(),         // Fecha del evento

    val description: String = "",    // Descripción breve del evento

    val docs: List<String>? = null   // Lista de URIs o rutas de documentos asociados
)
