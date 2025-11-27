package com.ariel.tripapp.data.dao

import androidx.room.*
import com.ariel.tripapp.data.entities.User
import com.ariel.tripapp.data.entities.UserWithTrips
import kotlinx.coroutines.flow.Flow

// DAO para manejar operaciones CRUD de la entidad User en la base de datos
@Dao
interface UserDao {

    // Inserta o reemplaza un usuario según su ID
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    // Recupera un usuario por su ID; devuelve null si no existe
    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUserById(userId: Int): User?

    // Obtiene un usuario por su correo electrónico; devuelve null si no existe
    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    // Actualiza los datos de un usuario existente
    @Update
    suspend fun updateUser(user: User)

    // Elimina un usuario específico
    @Delete
    suspend fun deleteUser(user: User)

    // Recupera un usuario junto con sus viajes asociados
    @Transaction
    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUserWithTrips(userId: Int): UserWithTrips?

    // Borra todos los registros de la tabla users
    @Query("DELETE FROM users")
    suspend fun clearAll()

    // Observa la lista completa de usuarios como Flow para cambios en tiempo real
    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<User>>
}
