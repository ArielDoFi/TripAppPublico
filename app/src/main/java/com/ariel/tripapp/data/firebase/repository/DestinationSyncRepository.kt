package com.ariel.tripapp.data.firebase.repository

import com.ariel.tripapp.data.dao.DestinationDao
import com.ariel.tripapp.data.dao.TripDao
import com.ariel.tripapp.data.entities.Destination
import com.ariel.tripapp.data.firebase.services.DestinationFirebaseService
import com.ariel.tripapp.ui.login.data.session.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DestinationSyncRepository @Inject constructor(
    private val destinationDao: DestinationDao,
    private val firebase: DestinationFirebaseService,
    private val sessionManager: SessionManager,
    private val tripDao: TripDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    /**
     * Sincroniza destinos relevantes para un usuario.
     * 1. Obtiene IDs de destinos de los viajes del usuario.
     * 2. Descarga esos destinos desde Firebase.
     * 3. Borra locales que ya no existan en la nube.
     * 4. Inserta o actualiza los destinos obtenidos.
     */
    suspend fun syncDestinationsForUser(userId: Int) = withContext(Dispatchers.IO) {
        try {
            // Obtener viajes del usuario y extraer IDs de destinos relevantes
            val userTrips = tripDao.getTripsForUserFlow(userId).first()
            val relevantDestinationIds = userTrips
                .map { it.destinationId }
                .distinct()
                .filter { it != 0 }

            if (relevantDestinationIds.isEmpty()) {
                println("DestinationSyncRepository: No hay destinos relevantes para el usuario $userId.")
            }

            // Descargar destinos específicos desde Firebase
            val cloudDestinations = if (relevantDestinationIds.isNotEmpty()) {
                firebase.fetchDestinationsByIds(relevantDestinationIds)
            } else {
                emptyList()
            }

            // Obtener destinos locales que coinciden con los IDs relevantes
            val localRelevantDestinations = if (relevantDestinationIds.isNotEmpty()) {
                destinationDao.getDestinationsByIds(relevantDestinationIds)
            } else {
                emptyList()
            }

            // Determinar destinos a eliminar porque ya no existen en la nube
            val destinationIdsToUpsert = cloudDestinations.map { it.id }.toSet()
            val destinationsToDeleteFromLocal = localRelevantDestinations.filterNot { localDest ->
                destinationIdsToUpsert.contains(localDest.id)
            }

            if (destinationsToDeleteFromLocal.isNotEmpty()) {
                destinationDao.deleteDestinationsByIds(destinationsToDeleteFromLocal.map { it.id })
                println("DestinationSyncRepository: Eliminados ${destinationsToDeleteFromLocal.size} destinos locales para el usuario $userId.")
            }

            // Insertar o actualizar destinos descargados
            if (cloudDestinations.isNotEmpty()) {
                cloudDestinations.forEach { destinationDao.insertDestination(it) }
                println("DestinationSyncRepository: Upsert de ${cloudDestinations.size} destinos para el usuario $userId.")
            }
            println("DestinationSyncRepository: Sincronización completada para el usuario $userId.")
        } catch (e: Exception) {
            println("Error en DestinationSyncRepository.syncDestinationsForUser para userId $userId: ${e.message}")
        }
    }

    /**
     * Observa los cambios locales de destinos y los envía a Firebase.
     * Cada vez que la lista de destinos cambie, guarda cada destino en la nube.
     */
    fun observeLocalAndPush(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            destinationDao.getAllDestinationsFlow()
                .onEach { list ->
                    list.forEach { firebase.save(it) }
                }
                .launchIn(scope)
        }
    }

    /**
     * Agrega un destino local y lo guarda en Firebase.
     */
    suspend fun add(destination: Destination) {
        destinationDao.insertDestination(destination)
        firebase.save(destination)
    }

    /**
     * Elimina un destino local y lo borra de Firebase.
     */
    suspend fun remove(destination: Destination) {
        destinationDao.deleteDestination(destination)
        firebase.delete(destination.id)
    }
}
