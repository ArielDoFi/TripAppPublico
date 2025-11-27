package com.ariel.tripapp.data.firebase.services

import com.ariel.tripapp.data.entities.Destination
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DestinationFirebaseService @Inject constructor() {
    private val col = FirebaseFirestore.getInstance().collection("destinations")

    // Obtiene todas las destinaciones de Firebase
    suspend fun fetchAll(): List<Destination> =
        col.get().await()
            .documents
            .mapNotNull { it.toObject(Destination::class.java) }

    // Guarda o actualiza una destinación
    suspend fun save(destination: Destination) {
        col.document(destination.id.toString()).set(destination).await()
    }

    // Elimina una destinación por su ID
    suspend fun delete(destinationId: Int) {
        col.document(destinationId.toString()).delete().await()
    }

    // Obtiene varias destinaciones por una lista de IDs (con división en bloques de 30)
    suspend fun fetchDestinationsByIds(destinationIds: List<Int>): List<Destination> {
        if (destinationIds.isEmpty()) return emptyList()

        val destinations = mutableListOf<Destination>()
        destinationIds.chunked(30).forEach { chunk ->
            try {
                val querySnapshot = col
                    .whereIn(FieldPath.documentId(), chunk.map { it.toString() })
                    .get()
                    .await()
                destinations.addAll(querySnapshot.documents.mapNotNull { it.toObject(Destination::class.java) })
            } catch (e: Exception) {
                println("Error al obtener destinos por IDs: $chunk, error: ${e.message}")
            }
        }
        return destinations
    }

    // Escucha cambios en la colección de destinaciones
    fun listen(onChange: (List<Destination>) -> Unit) {
        col.addSnapshotListener { snap, _ ->
            val list = snap?.documents
                ?.mapNotNull { it.toObject(Destination::class.java) }
                ?: emptyList()
            onChange(list)
        }
    }
}
