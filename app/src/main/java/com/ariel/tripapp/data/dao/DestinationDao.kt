package com.ariel.tripapp.data.dao

import androidx.room.*
import com.ariel.tripapp.data.entities.Destination
import kotlinx.coroutines.flow.Flow

// DAO para gestionar CRUD de Destination en la base de datos local
@Dao
interface DestinationDao {

    // Inserta o reemplaza un destino; retorna el ID generado o reemplazado
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDestination(destination: Destination): Long

    // Recupera un destino por su ID una sola vez; retorna null si no existe
    @Query("SELECT * FROM destinations WHERE id = :destinationId")
    suspend fun getDestinationByIdOnce(destinationId: Int): Destination?

    // Observa un destino por su ID como Flow para actualizaciones en tiempo real
    @Query("SELECT * FROM destinations WHERE id = :destinationId")
    fun getDestinationByIdFlow(destinationId: Int): Flow<Destination?>

    // Actualiza los datos de un destino existente
    @Update
    suspend fun updateDestination(destination: Destination)

    // Elimina un destino específico de la base de datos
    @Delete
    suspend fun deleteDestination(destination: Destination)

    // Elimina todos los destinos de la tabla
    @Query("DELETE FROM destinations")
    suspend fun clearAll()

    // Observa la lista completa de destinos como Flow para cambios continuos
    @Query("SELECT * FROM destinations")
    fun getAllDestinationsFlow(): Flow<List<Destination>>

    // Obtiene varios destinos por una lista de IDs (para sincronización)
    @Query("SELECT * FROM destinations WHERE id IN (:ids)")
    suspend fun getDestinationsByIds(ids: List<Int>): List<Destination>

    // Elimina destinos cuyo ID esté en la lista (para sincronización)
    @Query("DELETE FROM destinations WHERE id IN (:ids)")
    suspend fun deleteDestinationsByIds(ids: List<Int>): Int

    // Recupera todos los destinos en una lista (para sincronización)
    @Query("SELECT * FROM destinations")
    suspend fun getAllDestinations(): List<Destination>
}
