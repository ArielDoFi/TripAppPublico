package com.ariel.tripapp.data.firebase.services

import android.util.Log
import com.ariel.tripapp.data.entities.Trip
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripFirebaseService @Inject constructor() {
    private val col = FirebaseFirestore.getInstance().collection("trips")
    private val serviceScope = CoroutineScope(Dispatchers.IO) // Alcance para operaciones asíncronas

    // Obtiene todos los viajes.
    suspend fun fetchAll(): List<Trip> =
        try {
            col.get().await()
                .documents
                .mapNotNull { it.toObject(Trip::class.java) }
        } catch (e: Exception) {
            Log.e("TripFirebaseService", "Error al obtener todos los viajes: ${e.message}", e)
            emptyList()
        }

    // Guarda un viaje.
    suspend fun save(trip: Trip) {
        try {
            col.document(trip.tripId.toString()).set(trip).await()
        } catch (e: Exception) {
            Log.e("TripFirebaseService", "Error al guardar el viaje ${trip.tripId}: ${e.message}", e)
        }
    }

    // Obtiene un viaje por su ID.
    suspend fun getTripById(tripId: Int): Trip? {
        return try {
            val documentSnapshot = col.document(tripId.toString()).get().await()
            if (documentSnapshot.exists()) {
                documentSnapshot.toObject(Trip::class.java)
            } else {
                Log.d("TripFirebaseService", "El documento del viaje con ID $tripId no existe.")
                null
            }
        } catch (e: Exception) {
            Log.e("TripFirebaseService", "Error al obtener el viaje con ID $tripId: ${e.message}", e)
            null
        }
    }

    // Elimina un viaje por su ID.
    suspend fun delete(tripId: Int) {
        try {
            col.document(tripId.toString()).delete().await()
        } catch (e: Exception) {
            Log.e("TripFirebaseService", "Error al eliminar el viaje $tripId: ${e.message}", e)
        }
    }

    // Obtiene los viajes de un usuario específico.
    suspend fun getTripsForUser(userId: Int, userTripCrossRefFirebaseService: UserTripCrossRefFirebaseService): List<Trip> {
        return try {
            val crossRefs = userTripCrossRefFirebaseService.fetchAllByUserId(userId)
            if (crossRefs.isEmpty()) {
                return emptyList()
            }
            val tripIds = crossRefs.map { it.tripId.toString() }

            val trips = mutableListOf<Trip>()
            tripIds.chunked(30).forEach { chunk -> // Límite de Firestore para la consulta 'in'
                if (chunk.isNotEmpty()) {
                    val querySnapshot = col.whereIn(FieldPath.documentId(), chunk).get().await()
                    trips.addAll(querySnapshot.documents.mapNotNull { it.toObject(Trip::class.java) })
                }
            }
            trips
        } catch (e: Exception) {
            Log.e("TripFirebaseService", "Error al obtener los viajes para el usuario $userId: ${e.message}", e)
            emptyList()
        }
    }

    // Escucha los cambios en los viajes de un usuario específico.
    fun listen(userId: Int, userTripCrossRefFirebaseService: UserTripCrossRefFirebaseService, onChange: (List<Trip>) -> Unit): ListenerRegistration {
        return userTripCrossRefFirebaseService.listenForUser(userId) { crossRefs ->
            val tripIds = crossRefs.map { it.tripId.toString() }

            if (tripIds.isEmpty()) {
                onChange(emptyList())
            } else {
                serviceScope.launch {
                    try {
                        val trips = mutableListOf<Trip>()
                        tripIds.chunked(30).forEach { chunk ->
                            if (chunk.isNotEmpty()) {
                                val querySnapshot = col.whereIn(FieldPath.documentId(), chunk)
                                    .get()
                                    .await()
                                trips.addAll(querySnapshot.documents.mapNotNull { it.toObject(Trip::class.java) })
                            }
                        }
                        withContext(Dispatchers.Main) { // Asumiendo que onChange podría actualizar la UI
                            onChange(trips)
                        }
                    } catch (e: Exception) {
                        Log.e("TripFirebaseService", "Error al obtener los viajes en el listener para el usuario $userId: ${e.message}", e)
                        withContext(Dispatchers.Main) { // Asumiendo que onChange podría actualizar la UI
                            onChange(emptyList()) // Notificar con lista vacía en caso de error
                        }
                    }
                }
            }
        }
        // El ListenerRegistration devuelto es de userTripCrossRefFirebaseService.listenForUser
        // que escucha los cambios en UserTripCrossRef, no directamente en la colección Trips.
    }
}