// File: com/ariel/tripapp/data/repository/TripRepository.kt
package com.ariel.tripapp.data.repository

import android.util.Log
import com.ariel.tripapp.data.dao.ItineraryEventDao
import com.ariel.tripapp.data.dao.TripDao
import com.ariel.tripapp.data.dao.UserTripCrossRefDao
import com.ariel.tripapp.data.entities.Trip
import com.ariel.tripapp.data.entities.UserTripCrossRef
import com.ariel.tripapp.data.firebase.repository.UserTripCrossRefSyncRepository
import com.ariel.tripapp.data.firebase.services.ItineraryEventFirebaseService
import com.ariel.tripapp.data.firebase.services.TripFirebaseService
import com.ariel.tripapp.data.firebase.services.UserTripCrossRefFirebaseService
import com.ariel.tripapp.data.supabase.StorageService
import com.ariel.tripapp.ui.login.data.session.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripRepository @Inject constructor(
    private val tripDao: TripDao,
    private val itineraryDao: ItineraryEventDao,
    private val crossRefDao: UserTripCrossRefDao,
    private val tripFirebase: TripFirebaseService,
    private val userTripCrossRefFirebaseService: UserTripCrossRefFirebaseService,
    private val crossRefSync: UserTripCrossRefSyncRepository,
    private val itineraryFirebase: ItineraryEventFirebaseService,
    private val sessionManager: SessionManager
) {

    // Inserta un viaje y devuelve su ID.
    suspend fun insertTrip(trip: Trip): Long = withContext(Dispatchers.IO) {
        tripDao.insertTrip(trip)
    }

    // Obtiene un viaje por su ID.
    suspend fun getTripById(tripId: Int): Trip? = withContext(Dispatchers.IO) {
        tripDao.getTripById(tripId)
    }

    // Obtiene los IDs de los participantes de un viaje.
    suspend fun getParticipantIds(tripId: Int): List<Int> = withContext(Dispatchers.IO) {
        crossRefDao.getParticipantIds(tripId)
    }

    // Obtiene los nombres de los participantes de un viaje.
    suspend fun getParticipantNames(tripId: Int): List<String> = withContext(Dispatchers.IO) {
        crossRefDao.getParticipantNames(tripId)
    }

    // Actualiza la información de un viaje.
    suspend fun updateTrip(trip: Trip) = withContext(Dispatchers.IO) {
        tripDao.updateTrip(trip)
    }

    // Elimina un viaje (sin eliminar datos relacionados).
    suspend fun deleteTrip(trip: Trip) = withContext(Dispatchers.IO) {
        try {
            tripFirebase.delete(trip.tripId)
        } catch (e: Exception) {
            Log.e("TripRepository", "Error al borrar en Firebase: ${e.message}")
        }
        tripDao.deleteTrip(trip)
    }

    // Asegura que un viaje esté en local (descargando de Firebase si es necesario y el usuario tiene acceso).
    private suspend fun ensureTripLocal(tripId: Int, userId: Int): Trip? = withContext(Dispatchers.IO) {
        tripDao.getTripById(tripId)?.let {
            return@withContext it
        }

        val cloudTrip = try {
            tripFirebase.getTripById(tripId)
        } catch (e: Exception) {
            Log.e("TripRepository", "Error al obtener el viaje $tripId de Firebase: ${e.message}")
            null
        }

        cloudTrip?.let { trip ->
            val crossRef = try {
                crossRefDao.getCrossRef(userId, trip.tripId)
            } catch (e: Exception) {
                Log.e("TripRepository", "Error al verificar el acceso del usuario $userId al viaje ${trip.tripId}: ${e.message}")
                null
            }

            if (crossRef != null) {
                tripDao.insertTrip(trip)
                Log.d("TripRepository", "Viaje $tripId obtenido de Firebase e insertado localmente para el usuario $userId.")
                return@withContext trip
            } else {
                Log.w("TripRepository", "El usuario $userId no tiene acceso al viaje $tripId. No se inserta localmente.")
                return@withContext null
            }
        } ?: run {
            Log.d("TripRepository", "No se encontró el viaje $tripId en Firebase.")
            return@withContext null
        }
    }

    // Añade un participante a un viaje.
    suspend fun addParticipant(tripId: Int, userId: Int) = withContext(Dispatchers.IO) {
        val ref = UserTripCrossRef(userId, tripId)
        userTripCrossRefFirebaseService.save(ref)
        try { crossRefDao.addParticipant(ref) } catch (_: Exception) {} // Ignora duplicados
    }

    // Elimina un participante de un viaje.
    suspend fun removeParticipant(tripId: Int, userId: Int) = withContext(Dispatchers.IO) {
        val ref = UserTripCrossRef(userId, tripId)
        userTripCrossRefFirebaseService.delete(ref)
        crossRefDao.removeParticipant(userId, tripId)
    }

    // Elimina un viaje y todos sus datos relacionados (Supabase Storage, Firebase, Room).
    suspend fun deleteTripCascade(trip: Trip) = withContext(Dispatchers.IO) {
        // Borra boarding passes de Supabase Storage
        trip.boardingPassUrl.orEmpty().forEach { url ->
            val path = url.substringAfter("documents/").substringBefore("?")
            StorageService.deleteDocument(path)
        }
        // Borra eventos del itinerario (Supabase Storage, Firebase, Room)
        itineraryDao.getEventsForTrip(trip.tripId).forEach { event ->
            event.docs.orEmpty().forEach { url ->
                val path = url.substringAfter("documents/").substringBefore("?")
                StorageService.deleteDocument(path)
            }
            try { itineraryFirebase.delete(event.id) } catch (_: Exception) {}
            itineraryDao.delete(event)
        }
        // Borra relaciones usuario-viaje (Firebase y Room)
        crossRefDao.getParticipantIds(trip.tripId).map { uid ->
            UserTripCrossRef(uid, trip.tripId)
        }.forEach { ref ->
            try { userTripCrossRefFirebaseService.delete(ref) } catch (_: Exception) {}
        }
        crossRefDao.removeParticipantsByTripId(trip.tripId)
        // Borra el viaje (Firebase y Room)
        try { tripFirebase.delete(trip.tripId) } catch (_: Exception) {}
        tripDao.deleteTrip(trip)
    }

    // Fuerza la recarga de las relaciones de viaje del usuario actual desde Firebase.
    suspend fun recargarRelaciones(userId: Int) {
        Log.d("TripRepository", "Recargando relaciones para el usuario $userId.")
        crossRefSync.pullForUser(userId) // Sincroniza las relaciones del usuario desde Firebase.
    }

    // Sincroniza los viajes del usuario desde Firebase a la base de datos local.
    suspend fun syncUserTrips(userId: Int) = withContext(Dispatchers.IO) {
        Log.d("TripRepository", "Iniciando sincronización de viajes para el usuario $userId.")

        // 1. Actualiza las referencias de UserTripCrossRef desde Firebase.
        try {
            recargarRelaciones(userId)
        } catch (e: Exception) {
            Log.e("TripRepository", "Error al recargar relaciones durante la sincronización para el usuario $userId: ${e.message}", e)
        }

        // 2. Obtiene los viajes del usuario desde Firebase.
        try {
            Log.d("TripRepository", "Obteniendo viajes del usuario desde Firebase para el usuario $userId.")
            val userTrips = tripFirebase.getTripsForUser(userId, userTripCrossRefFirebaseService)

            if (userTrips.isEmpty()) {
                Log.d("TripRepository", "No se encontraron viajes en Firebase para el usuario $userId. Sincronización completa.")
            } else {
                Log.d("TripRepository", "El usuario $userId tiene ${userTrips.size} viajes en Firebase para sincronizar.")
                // 3. Guarda/actualiza cada viaje en la base de datos local.
                userTrips.forEach { trip ->
                    try {
                        tripDao.insertTrip(trip) // Maneja la inserción o reemplazo si ya existe.
                        Log.d("TripRepository", "Viaje ${trip.tripId} sincronizado y guardado localmente para el usuario $userId.")
                    } catch (e: Exception) {
                        Log.e("TripRepository", "Error al guardar el viaje ${trip.tripId} localmente para el usuario $userId: ${e.message}", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("TripRepository", "Error al obtener o procesar los viajes del usuario desde Firebase para el usuario $userId: ${e.message}", e)
        }

        Log.d("TripRepository", "Sincronización de viajes completada para el usuario $userId.")
    }

    // Flujo de viajes para un usuario específico.
    fun getTripsByUserFlow(userId: Int): Flow<List<Trip>> =
        tripDao.getTripsForUserFlow(userId)
}