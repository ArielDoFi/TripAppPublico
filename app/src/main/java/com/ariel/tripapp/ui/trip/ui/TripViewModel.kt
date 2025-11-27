// File: com/ariel/tripapp/ui/trip/ui/TripViewModel.kt
package com.ariel.tripapp.ui.trip.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ariel.tripapp.data.repository.DestinationRepository
import com.ariel.tripapp.data.repository.TripRepository
import com.ariel.tripapp.data.repository.UserRepository
import com.ariel.tripapp.ui.login.data.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class TripViewModel
@Inject
constructor(
        private val tripRepository: TripRepository,
        private val destinationRepository: DestinationRepository,
        private val userRepository: UserRepository,
        private val sessionManager: SessionManager // Injected SessionManager
) : ViewModel() {

    // Flow para acceder al ID del usuario actual.
    private val userIdFlow: Flow<Int> = sessionManager.userIdFlow.filterNotNull()

    // Estado del nombre del destino.
    private val _destinationName = mutableStateOf("")
    val destinationName: State<String> = _destinationName

    // Estado de la URL de la imagen del destino.
    private val _destinationImg = mutableStateOf("")
    val destinationImg: State<String> = _destinationImg

    // Estado de la descripción del viaje.
    private val _description = mutableStateOf("")
    val description: State<String> = _description

    // Estado de la fecha de inicio del viaje.
    private val _startDate = mutableStateOf(Date())
    val startDate: State<Date> = _startDate

    // Estado de la fecha de fin del viaje.
    private val _endDate = mutableStateOf(Date())
    val endDate: State<Date> = _endDate

    // Estado del nombre del usuario creador del viaje.
    private val _userName = mutableStateOf("")
    val userName: State<String> = _userName

    // Estado para el mensaje de error.
    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    // Lista de URLs de los billetes de embarque.
    private val _boardingPassUrls = mutableStateListOf<String>()
    val boardingPassUrls: List<String> = _boardingPassUrls

    // Lista de nombres de los participantes del viaje.
    private val _participants = mutableStateListOf<String>()
    val participants: List<String> = _participants

    // Carga los detalles de un viaje específico.
    fun loadTrip(tripId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val trip = tripRepository.getTripById(tripId)
            if (trip != null) {
                // Carga los detalles básicos del viaje.
                _description.value = trip.description
                _startDate.value = trip.startDate
                _endDate.value = trip.endDate

                // Carga las URLs de los billetes de embarque.
                _boardingPassUrls.clear()
                trip.boardingPassUrl?.let { _boardingPassUrls.addAll(it) }

                // Carga la información del destino.
                val dest = destinationRepository.getDestinationByIdOnce(trip.destinationId)
                if (dest != null) {
                    _destinationName.value = dest.name
                    _destinationImg.value = dest.imageUrl
                } else {
                    _destinationName.value = "Destino desconocido"
                }

                // Carga el nombre del creador del viaje.
                val creator = userRepository.getUserById(trip.creadorId)
                _userName.value = creator?.username ?: "Usuario"

                // Carga los nombres de los participantes del viaje.
                val participantNames = tripRepository.getParticipantNames(tripId)

                _participants.clear()
                _participants.addAll(participantNames)
            } else {
                _errorMessage.value = "Viaje no encontrado"
            }
        }
    }

    // Elimina un viaje.
    fun deleteTrip(tripId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val userId = userIdFlow.first() // Obtiene el ID del usuario actual.
                val trip = tripRepository.getTripById(tripId)
                if (trip != null) {
                    // Elimina el viaje y sus relaciones.
                    tripRepository.deleteTrip(trip)
                    tripRepository.recargarRelaciones(userId) // Recarga las relaciones del usuario.
                    destinationRepository.deleteDestinationById(
                            trip.destinationId
                    ) // Elimina el destino asociado.
                    onSuccess()
                } else {
                    _errorMessage.value = "Viaje no encontrado"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error al eliminar el viaje: ${e.message}"
                println("Error al eliminar el viaje: ${e.message}")
            }
        }
    }

    // Permite al usuario actual salir de un viaje.
    fun leaveTrip(tripId: Int, userId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                tripRepository.removeParticipant(tripId, userId)
            } catch (e: Exception) {
                // Opcional: manejar el error y mostrar un mensaje en la UI.
            }
        }
    }
}
