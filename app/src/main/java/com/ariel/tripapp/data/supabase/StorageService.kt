// com/ariel/tripapp/data/supabase/StorageService.kt
package com.ariel.tripapp.data.supabase

import android.util.Log
import com.ariel.tripapp.utils.UploadType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.days

object StorageService {
    private const val BUCKET = "documents" // Nombre del bucket en Supabase Storage.

    // Sube un documento al bucket y devuelve su URL firmada (válida por 30 días).
    suspend fun uploadDocument(
        tripId: Int,
        eventId: Int?,
        fileBytes: ByteArray,
        filename: String,
        type: UploadType = UploadType.EVENT // Tipo de subida para construir la ruta.
    ): String? = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        try {
            val bucket = SupabaseClientProvider.storage.from(BUCKET)

            // Define la ruta del archivo en el bucket según el tipo.
            val path = when (type) {
                UploadType.EVENT -> "trips/$tripId/events/${eventId ?: 0}/$filename"
                UploadType.BOARDING_PASS -> "trips/$tripId/boarding_passes/$filename"
            }

            bucket.upload(path, fileBytes) { upsert = true } // Sube el archivo, reemplazando si existe.

            bucket.createSignedUrl(path = path, expiresIn = 30.days) // Genera URL firmada con validez de 30 días.
        } catch (e: Exception) {
            Log.e("StorageService", "Error al subir el archivo: ${e.message}", e)
            null
        }
    }

    // Elimina un documento del bucket.
    suspend fun deleteDocument(path: String): Boolean = withContext(Dispatchers.IO) { // Ejecuta en hilo de IO.
        try {
            val bucket = SupabaseClientProvider.storage.from(BUCKET)
            bucket.delete(path)
            true
        } catch (e: Exception) {
            Log.e("StorageService", "Error al eliminar el archivo: ${e.message}", e)
            false
        }
    }
}