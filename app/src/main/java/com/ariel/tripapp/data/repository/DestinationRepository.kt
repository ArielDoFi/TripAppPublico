package com.ariel.tripapp.data.repository

import com.ariel.tripapp.data.dao.DestinationDao
import com.ariel.tripapp.data.entities.Destination
import com.ariel.tripapp.data.firebase.services.DestinationFirebaseService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton // Única instancia en la aplicación.
class DestinationRepository @Inject constructor(private val destinationDao: DestinationDao, private val destinationFirebase: DestinationFirebaseService) {

    // Inserta un destino y devuelve su ID.
    suspend fun insertDestination(destination: Destination): Long {
        return withContext(Dispatchers.IO) { // Operación en hilo de IO.
            destinationDao.insertDestination(destination)
        }
    }

    // Obtiene un destino por ID (única vez).
    suspend fun getDestinationByIdOnce(destinationId: Int): Destination? {
        return withContext(Dispatchers.IO) {
            destinationDao.getDestinationByIdOnce(destinationId)
        }
    }

    // Obtiene un destino por ID como un flujo de datos.
    fun getDestinationByIdFlow(destinationId: Int): Flow<Destination?> {
        return destinationDao.getDestinationByIdFlow(destinationId)
    }

    // Actualiza un destino.
    suspend fun updateDestination(destination: Destination) {
        withContext(Dispatchers.IO) {
            destinationDao.updateDestination(destination)
        }
    }

    // Elimina un destino.
    suspend fun deleteDestination(destination: Destination) {
        withContext(Dispatchers.IO) {
            destinationDao.deleteDestination(destination)
        }
    }

    // Elimina un destino por su ID.
    suspend fun deleteDestinationById(destinationId: Int) {
        return withContext(Dispatchers.IO) {
            val destination = destinationDao.getDestinationByIdOnce(destinationId)
            destination?.let {
                destinationFirebase.delete(destinationId)
                destinationDao.deleteDestination(it)
            }
        }
    }
}