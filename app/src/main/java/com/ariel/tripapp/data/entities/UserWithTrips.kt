package com.ariel.tripapp.data.entities

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

// Clase que une un usuario con sus viajes asociados
data class UserWithTrips(
    @Embedded val user: User, // Entidad User embebida
    @Relation(
        parentColumn = "userId",                   // Columna clave en User
        entityColumn = "tripId",                   // Columna clave en Trip
        associateBy = Junction(UserTripCrossRef::class) // Relación muchos a muchos
    )
    val trips: List<Trip> // Lista de viajes en los que participa el usuario
)
