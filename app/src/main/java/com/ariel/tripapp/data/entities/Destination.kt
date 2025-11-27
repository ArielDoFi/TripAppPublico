package com.ariel.tripapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Define una tabla en la base de datos llamada "destinations".
@Entity(tableName = "destinations")
data class Destination(
    @PrimaryKey(autoGenerate = true) // La clave primaria se genera automáticamente.
    val id: Int = 0,
    val name: String = "", // Nombre del destino.
    val imageUrl: String = "" // URL de la imagen asociada al destino.
)
