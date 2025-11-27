package com.ariel.tripapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Entidad que representa un usuario de la aplicación
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val userId: Int = 0,   // ID único generado automáticamente para cada usuario

    val email: String = "",   // Correo electrónico del usuario

    val password: String = "",   // Contraseña cifrada del usuario

    val username: String = ""   // Nombre de usuario visible en la app
)
