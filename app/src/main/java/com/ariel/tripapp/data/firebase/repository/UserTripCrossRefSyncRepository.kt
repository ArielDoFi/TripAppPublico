// Archivo: UserTripCrossRefSyncRepository.kt
package com.ariel.tripapp.data.firebase.repository

import android.util.Log
import com.ariel.tripapp.data.dao.UserTripCrossRefDao
import com.ariel.tripapp.data.dao.TripDao
import com.ariel.tripapp.data.dao.UserDao
import com.ariel.tripapp.data.entities.UserTripCrossRef
import com.ariel.tripapp.data.firebase.services.UserTripCrossRefFirebaseService
import com.ariel.tripapp.ui.login.data.session.SessionManager
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserTripCrossRefSyncRepository @Inject constructor(
    private val crossRefDao: UserTripCrossRefDao,
    private val firebase: UserTripCrossRefFirebaseService,
    private val userFirebase: com.ariel.tripapp.data.firebase.services.UserFirebaseService, // Inyectado para buscar nombres
    private val tripDao: TripDao,
    private val userDao: UserDao,
    sessionManager: SessionManager
) {
    private var listener: ListenerRegistration? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    // Observa cambios locales y los sube a Firebase (actualmente desactivado para pruebas)
    fun observeLocalAndPush(scope: CoroutineScope) {
        Log.d("CrossRefSync", "observeLocalAndPush llamado pero deshabilitado temporalmente.")
    }

    // Añade un cruce usuario-viaje en Room y Firebase
    suspend fun add(ref: UserTripCrossRef) {
        crossRefDao.addParticipant(ref)
        firebase.save(ref)
    }

    // Sincroniza los cruces de usuario desde Firebase a Room
    suspend fun pullForUser(userId: Int) = withContext(Dispatchers.IO) {
        Log.d("CrossRefSync", "pullForUser para userId: $userId")

        // 1. Obtener los viajes del usuario (donde userId == userId)
        val userSpecificCrossRefs = firebase.fetchAllByUserId(userId)
        Log.d("CrossRefSync", "Obtenidos ${userSpecificCrossRefs.size} viajes para el usuario desde Firebase.")

        // 2. Para cada viaje, obtener TODOS los participantes (donde tripId == trip.tripId)
        val allParticipantsCrossRefs = mutableListOf<UserTripCrossRef>()
        userSpecificCrossRefs.forEach { userRef ->
            val tripParticipants = firebase.fetchAllByTripId(userRef.tripId)
            allParticipantsCrossRefs.addAll(tripParticipants)
        }
        Log.d("CrossRefSync", "Obtenidos ${allParticipantsCrossRefs.size} participantes totales para los viajes del usuario.")

        // Eliminar duplicados si los hubiera
        val uniqueCrossRefs = allParticipantsCrossRefs.distinctBy { it.userId to it.tripId }

        // 3. Guardar en Room (enriqueciendo con username si es necesario)
        uniqueCrossRefs.forEach { crossRef ->
            try {
                var finalCrossRef = crossRef
                if (crossRef.username.isBlank()) {
                     // Intentamos obtener el usuario de Firebase para sacar el nombre
                     val user = userDao.getUserById(crossRef.userId) // Primero local
                     if (user != null) {
                         finalCrossRef = crossRef.copy(username = user.username)
                     } else {
                         // Si no está local, pedimos a Firebase
                         val firebaseUser = userFirebase.getUserById(crossRef.userId)
                         if (firebaseUser != null) {
                             finalCrossRef = crossRef.copy(username = firebaseUser.username)
                         }
                     }
                }
                crossRefDao.addParticipant(finalCrossRef)
            } catch (e: Exception) {
                Log.e("CrossRefSync", "Error al guardar crossRef: $crossRef", e)
            }
        }
        
        Log.d("CrossRefSync", "pullForUser completado para userId: $userId")
    }

    // Elimina un cruce usuario-viaje en Room y Firebase
    suspend fun remove(ref: UserTripCrossRef) {
        crossRefDao.removeParticipant(ref.userId, ref.tripId)
        firebase.delete(ref)
    }
}
