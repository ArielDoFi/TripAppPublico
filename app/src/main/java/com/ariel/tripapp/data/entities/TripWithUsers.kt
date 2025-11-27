package com.ariel.tripapp.data.entities

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

// Clase que une un viaje con sus usuarios participantes
data class TripWithUsers(
    @Embedded val trip: Trip, // Entidad Trip embebida
    @Relation(
        parentColumn = "tripId",                   // Columna clave en Trip
        entityColumn = "userId",                  // Columna clave en User
        associateBy = Junction(UserTripCrossRef::class) // Relación muchos a muchos
    )
    val participants: List<User> // Lista de usuarios que participan en el viaje
)
