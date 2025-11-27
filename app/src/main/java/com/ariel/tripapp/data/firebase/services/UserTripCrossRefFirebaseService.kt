package com.ariel.tripapp.data.firebase.services

import com.ariel.tripapp.data.entities.UserTripCrossRef
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserTripCrossRefFirebaseService @Inject constructor() {
    private val col = FirebaseFirestore.getInstance().collection("user_trip_cross_ref") // Colección para la relación usuario-viaje

    // Obtiene todas las relaciones usuario-viaje.
    suspend fun fetchAll(): List<UserTripCrossRef> =
        col.get().await()
            .documents
            .mapNotNull { it.toObject(UserTripCrossRef::class.java) }

    // Guarda una relación usuario-viaje.
    suspend fun save(ref: UserTripCrossRef) {
        val docId = "${ref.userId}_${ref.tripId}" // ID del documento compuesto por userId y tripId
        col.document(docId).set(ref).await()
    }

    // Elimina una relación usuario-viaje.
    suspend fun delete(ref: UserTripCrossRef) {
        val docId = "${ref.userId}_${ref.tripId}" // ID del documento compuesto por userId y tripId
        col.document(docId).delete().await()
    }

    // Obtiene todas las relaciones usuario-viaje para un usuario específico.
    suspend fun fetchAllByUserId(userId: Int): List<UserTripCrossRef> {
        return try {
            col.whereEqualTo("userId", userId)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(UserTripCrossRef::class.java) }
        } catch (e: Exception) {
            println("Error al obtener las relaciones para el usuario $userId, error: ${e.message}") // Registro de error
            emptyList()
        }
    }

    // Obtiene todas las relaciones usuario-viaje para un viaje específico.
    suspend fun fetchAllByTripId(tripId: Int): List<UserTripCrossRef> {
        return try {
            col.whereEqualTo("tripId", tripId)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(UserTripCrossRef::class.java) }
        } catch (e: Exception) {
            println("Error al obtener las relaciones para el viaje $tripId, error: ${e.message}")
            emptyList()
        }
    }

    // Escucha los cambios en todas las relaciones usuario-viaje.
    fun listen(callback: (List<UserTripCrossRef>) -> Unit): ListenerRegistration {
        return col.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, _ ->
            if (snapshot != null && !snapshot.metadata.hasPendingWrites()) {
                val list = snapshot.documents.mapNotNull { it.toObject(UserTripCrossRef::class.java) }
                callback(list)
            }
        }
    }

    // Escucha los cambios en las relaciones usuario-viaje para un usuario específico.
    fun listenForUser(userId: Int, callback: (List<UserTripCrossRef>) -> Unit): ListenerRegistration {
        return col.whereEqualTo("userId", userId)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    println("Error al escuchar las relaciones del usuario $userId: ${error.message}") // Registro de error
                    callback(emptyList())
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.metadata.hasPendingWrites()) {
                    val list = snapshot.documents.mapNotNull { document ->
                        try {
                            document.toObject(UserTripCrossRef::class.java)
                        } catch (e: Exception) {
                            println("Error al mapear el documento ${document.id} a UserTripCrossRef: ${e.message}") // Registro de error de mapeo
                            null // Excluir documentos problemáticos
                        }
                    }
                    callback(list)
                } else {
                    if (snapshot == null && error == null){
                        callback(emptyList()) // Sin datos y sin error
                    }
                    // Si snapshot no es nulo pero tiene escrituras pendientes, no se invoca el callback,
                    // esperando efectivamente a que se completen las escrituras.
                }
            }
    }
}