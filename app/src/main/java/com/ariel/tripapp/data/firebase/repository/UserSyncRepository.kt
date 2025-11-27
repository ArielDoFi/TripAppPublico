package com.ariel.tripapp.data.firebase.repository

import com.ariel.tripapp.data.dao.UserDao            // DAO para operaciones locales sobre la entidad User
import com.ariel.tripapp.data.entities.User         // Entidad User (modelo de datos)
import com.ariel.tripapp.data.firebase.services.UserFirebaseService // Servicio de Firebase para sincronizar usuarios
import kotlinx.coroutines.CoroutineScope            // Necesario para lanzar corrutinas desde funciones no suspend
import kotlinx.coroutines.Dispatchers               // Proporciona los distintos contextos de ejecución (IO, Main, etc.)
import kotlinx.coroutines.flow.collect               // Recolecta un Flow
import kotlinx.coroutines.flow.onEach                // Permite realizar una acción en cada emisión del Flow
import kotlinx.coroutines.launch                     // Lanza una corrutina
import kotlinx.coroutines.withContext                // Cambia de contexto de ejecución
import javax.inject.Inject                           // Para la inyección de dependencias con Dagger/Hilt
import javax.inject.Singleton                        // Marca el repositorio como singleton (una única instancia compartida)

@Singleton
class UserSyncRepository @Inject constructor(
    private val userDao: UserDao,                        // Acceso a la base de datos local Room
    private val firebase: UserFirebaseService            // Acceso a Firebase para usuarios
) {
    // Función suspendida que sincroniza un usuario específico desde Firebase hacia la base de datos local.
    suspend fun pullUser(userId: Int) = withContext(Dispatchers.IO) {
        val user = firebase.getUserById(userId)
        if (user != null) {
            userDao.insertUser(user)
        }
    }

    // Observa los cambios locales (Room) y los sube a Firebase en tiempo real
    fun observeLocalAndPush(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {                   // Se lanza en el dispatcher IO para operaciones de disco/red
            userDao.getAllUsersFlow()                    // Obtiene un Flow de todos los usuarios locales
                .onEach { users ->
                    users.forEach { firebase.save(it) }  // Por cada usuario, lo sube a Firebase
                }
                .collect()                               // Inicia la recolección del Flow (infinita mientras haya cambios)
        }
    }

    // Escucha los cambios desde Firebase y actualiza la base de datos local
    fun listenCloudAndApply(scope: CoroutineScope) {
        firebase.listen { cloudList ->                   // Cuando se detectan cambios en la nube (Firebase)
            scope.launch(Dispatchers.IO) {
                userDao.clearAll()                       // Se borra la tabla local para evitar duplicados
                cloudList.forEach { userDao.insertUser(it) } // Se insertan los nuevos usuarios
            }
        }
    }

    // Añade un usuario tanto a la base de datos local como a Firebase
    suspend fun add(user: User) {
        userDao.insertUser(user)                         // Inserta en Room
        firebase.save(user)                              // Guarda en Firebase
    }

    // Elimina un usuario tanto de la base de datos local como de Firebase
    suspend fun remove(user: User) {
        userDao.deleteUser(user)                         // Elimina en Room
        firebase.delete(user.userId)                     // Elimina en Firebase
    }
}
