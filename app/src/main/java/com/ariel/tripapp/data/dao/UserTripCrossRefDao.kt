package com.ariel.tripapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ariel.tripapp.data.entities.UserTripCrossRef
import kotlinx.coroutines.flow.Flow

// DAO para gestionar relaciones entre usuarios y viajes
@Dao
interface UserTripCrossRefDao {

    // Agrega un participante a un viaje; ignora si ya existe
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addParticipant(ref: UserTripCrossRef)

    // Elimina la relación de un usuario en un viaje específico
    @Query("DELETE FROM user_trip_cross_ref WHERE userId = :userId AND tripId = :tripId")
    suspend fun removeParticipant(userId: Int, tripId: Int)

    // Obtiene los IDs de usuarios participantes de un viaje
    @Query("SELECT userId FROM user_trip_cross_ref WHERE tripId = :tripId")
    suspend fun getParticipantIds(tripId: Int): List<Int>

    // Obtiene los nombres de usuarios participantes de un viaje
    @Query("SELECT username FROM user_trip_cross_ref WHERE tripId = :tripId")
    suspend fun getParticipantNames(tripId: Int): List<String>

    // Borra todas las relaciones usuario-viaje
    @Query("DELETE FROM user_trip_cross_ref")
    suspend fun clearAll()

    // Observa en tiempo real todas las relaciones usuario-viaje
    @Query("SELECT * FROM user_trip_cross_ref")
    fun getAllCrossRefsFlow(): Flow<List<UserTripCrossRef>>

    // Recupera todas las relaciones usuario-viaje una sola vez
    @Query("SELECT * FROM user_trip_cross_ref")
    suspend fun getAllCrossRefsOnce(): List<UserTripCrossRef>

    // Elimina todas las relaciones de participantes de un viaje dado
    @Query("DELETE FROM user_trip_cross_ref WHERE tripId = :tripId")
    suspend fun removeParticipantsByTripId(tripId: Int)

    // Obtiene la relación exacta entre un usuario y un viaje, o null si no existe
    @Query("SELECT * FROM user_trip_cross_ref WHERE userId = :userId AND tripId = :tripId")
    suspend fun getCrossRef(userId: Int, tripId: Int): UserTripCrossRef?

    // Obtiene los IDs de viajes en los que participa un usuario
    @Query("SELECT tripId FROM user_trip_cross_ref WHERE userId = :userId")
    suspend fun getTripIdsForUser(userId: Int): List<Int>

    // Elimina todas las relaciones de un usuario específico; retorna cantidad eliminada
    @Query("DELETE FROM user_trip_cross_ref WHERE userId = :userId")
    suspend fun deleteByUserId(userId: Int): Int

    // Recupera todas las relaciones de un usuario una sola vez
    @Query("SELECT * FROM user_trip_cross_ref WHERE userId = :userId")
    suspend fun getAllByUserIdOnce(userId: Int): List<UserTripCrossRef>
}
