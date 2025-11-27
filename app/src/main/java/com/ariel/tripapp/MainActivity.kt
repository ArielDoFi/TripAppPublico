package com.ariel.tripapp

import android.content.Intent
import android.os.Bundle
import android.util.Log // Import necesario
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.ariel.tripapp.data.firebase.repository.DestinationSyncRepository
import com.ariel.tripapp.data.firebase.repository.ItineraryEventSyncRepository
import com.ariel.tripapp.data.firebase.repository.TripSyncRepository
import com.ariel.tripapp.data.firebase.repository.UserSyncRepository
import com.ariel.tripapp.data.firebase.repository.UserTripCrossRefSyncRepository
import com.ariel.tripapp.navigation.AppNavigation
import com.ariel.tripapp.ui.login.data.session.SessionManager // Inyecta SessionManager
import com.ariel.tripapp.ui.theme.TripAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull // Necesario para filtrar valores null en el flujo
import kotlinx.coroutines.flow.first // Permite obtener el primer valor del flujo
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var tripSync: TripSyncRepository
    @Inject lateinit var userSync: UserSyncRepository
    @Inject lateinit var destSync: DestinationSyncRepository
    @Inject lateinit var eventSync: ItineraryEventSyncRepository
    @Inject lateinit var refSync: UserTripCrossRefSyncRepository
    @Inject lateinit var sessionManager: SessionManager // Inyecta SessionManager

    // Asegura que el deep-link espere hasta el primer sync
    private val initMutex = Mutex(locked = true)
    private var deepLinkTripId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleDeepLinkIntent(intent)

        // 0) Sincronización inicial bloqueante; al terminar liberamos el mutex
        lifecycleScope.launch {
            try {
                // Extrae usuarios de la nube primero
                // userSync.pullFromCloud() // REMOVED: No longer fetching all users.

                // Obtiene userId del flujo
                val userId = sessionManager.userIdFlow.filterNotNull().first()

                // Sincroniza el usuario logueado
                userSync.pullUser(userId)

                // Sincroniza datos en orden
                tripSync.syncTripsAndRelatedDataForUser(userId)
                refSync.pullForUser(userId) // Repositorio de relaciones usuario-viaje
                destSync.syncDestinationsForUser(userId)
                eventSync.syncEventsForUser(userId)

                // Llamada repetida para diagnóstico
                Log.d("MainActivitySync", "Intento de llamada redundante a refSync.pullForUser para userId: $userId")
                refSync.pullForUser(userId) // Segunda llamada
                Log.d("MainActivitySync", "Segunda llamada a refSync.pullForUser para userId: $userId completada.")

                println("MainActivity: Sincronización inicial ordenada completada para usuario $userId.")

            } catch (e: Exception) {
                println("MainActivity: Error durante sincronización inicial: ${e.message}")
                // Maneja errores, p.ej., registrándolos.
                // Según el caso, podrías notificar al usuario u otras acciones.
            } finally {
                initMutex.unlock() // Importante: permite que la UI avance
            }

            // 1) Iniciamos los listeners
            // Configura listeners tras sincronización inicial
            Log.d("MainActivitySync", "Omitiendo setup de observeLocalAndPush y listenCloudAndApply para pruebas.")
            tripSync.observeLocalAndPush(this)
            userSync.observeLocalAndPush(this)
            destSync.observeLocalAndPush(this)
            eventSync.observeLocalAndPush(this)
            refSync.observeLocalAndPush(this)

        }

        setContent {
            TripAppTheme {
                AppNavigation(deepLinkTripId, initMutex)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent) {
        deepLinkTripId = intent
            .data
            ?.getQueryParameter("tripId")
            ?.toIntOrNull()
    }
}
