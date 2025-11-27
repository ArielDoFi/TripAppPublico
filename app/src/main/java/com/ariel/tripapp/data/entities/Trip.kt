package com.ariel.tripapp.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

// Entidad que representa un viaje y sus datos principales
@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true)
    val tripId: Int = 0,                  // ID único generado automáticamente

    @ColumnInfo(name = "creator_id")
    val creadorId: Int = 0,               // ID del usuario que creó el viaje

    val destinationId: Int = 0,           // ID del destino asociado

    @ColumnInfo(name = "start_date")
    val startDate: Date = Date(),         // Fecha de inicio del viaje

    @ColumnInfo(name = "end_date")
    val endDate: Date = Date(),           // Fecha de fin del viaje

    val description: String = "",         // Descripción o nombre del viaje

    @ColumnInfo(name = "boarding_pass_urls")
    val boardingPassUrl: List<String>? = null // Lista de URLs de tarjetas de embarque
)
