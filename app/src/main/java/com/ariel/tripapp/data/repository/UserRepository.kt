package com.ariel.tripapp.data.repository

import com.ariel.tripapp.data.dao.UserDao
import com.ariel.tripapp.data.entities.User
import com.ariel.tripapp.data.firebase.services.UserFirebaseService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val userFirebaseService: UserFirebaseService
) {

    // Inserta un usuario.
    suspend fun insertUser(user: User) = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        userDao.insertUser(user)
    }

    // Obtiene un usuario por su correo electrónico.
    suspend fun getUserByEmail(email: String): User? = withContext(Dispatchers.IO) {
        val localUser = userDao.getUserByEmail(email)
        if (localUser != null) {
            return@withContext localUser
        } else {
            try {
                return@withContext userFirebaseService.fetchUserByEmail(email)
            } catch (e: Exception) {
                return@withContext null
            }
        }
    }

    // Obtiene un usuario por su ID.
    suspend fun getUserById(userId: Int): User? = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        userDao.getUserById(userId)
    }

    // Obtiene el nombre de usuario por su ID, buscando en Firebase si no está en local.
    suspend fun getUsernameById(userId: Int): String? = withContext(Dispatchers.IO) {
        val localUser = userDao.getUserById(userId)
        if (localUser != null) {
            return@withContext localUser.username
        } else {
            try {
                val firebaseUser = userFirebaseService.getUserById(userId)
                return@withContext firebaseUser?.username
            } catch (e: Exception) {
                return@withContext null
            }
        }
    }

    // Elimina un usuario.
    suspend fun deleteUser(user: User) = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        userDao.deleteUser(user)
    }

    // Actualiza la información de un usuario.
    suspend fun updateUser(user: User) = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        userDao.updateUser(user)
    }
}
