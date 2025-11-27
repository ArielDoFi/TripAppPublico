package com.ariel.tripapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.Index

// Entidad que representa la relación muchos a muchos entre usuarios y viajes
@Entity(
    tableName = "user_trip_cross_ref",
    primaryKeys = ["userId", "tripId"], // Clave compuesta de usuario y viaje
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,           // Relaciona con tabla Trip
            parentColumns = ["tripId"],     // Columna clave en Trip
            childColumns = ["tripId"],      // Columna en esta tabla
            onDelete = CASCADE              // Elimina en cascada si se borra el viaje
        )
    ],
    indices = [Index("tripId")]           // Índice para optimizar consultas por tripId
)
data class UserTripCrossRef(
    val userId: Int = 0,   // ID del usuario participante
    val tripId: Int = 0,   // ID del viaje en el que participa el usuario
    val username: String = "" // Nombre del usuario (caché para mostrar en UI sin traer todo el usuario)
)
