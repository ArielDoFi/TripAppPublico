package com.ariel.tripapp.ui.home.ui

import androidx.lifecycle.*
import com.ariel.tripapp.data.entities.Trip
import com.ariel.tripapp.data.repository.DestinationRepository
import com.ariel.tripapp.data.repository.TripRepository
import com.ariel.tripapp.ui.login.data.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val sessionManager: SessionManager,
    private val destinationRepository: DestinationRepository
) : ViewModel() {

    // Flujo del ID del usuario, emitiendo solo valores no nulos.
    private val userIdFlow: Flow<Int> = sessionManager.userIdFlow
        .filterNotNull()

    // Lista de viajes del usuario, actualizada automáticamente con cambios en la base de datos.
    val trips: LiveData<List<Trip>> = userIdFlow
        .flatMapLatest { uid -> tripRepository.getTripsByUserFlow(uid) }
        .asLiveData()

    // Nombre del usuario actual.
    val userName: LiveData<String> = sessionManager.userNameFlow
        .map { it ?: "Usuario" } // Usa "Usuario" si el nombre es nulo.
        .asLiveData()

    // Elimina un viaje y sus datos relacionados.
    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            try {
                val userId = userIdFlow.first() // Obtiene el ID del usuario actual.
                tripRepository.deleteTripCascade(trip) // Elimina en cascada (Supabase, Firebase, Room).
                tripRepository.recargarRelaciones(userId) // Recarga las relaciones del usuario.
                destinationRepository.deleteDestinationById(trip.destinationId) // Elimina el destino asociado.
            } catch (e: Exception) {
                println("Error al eliminar el viaje: ${e.message}") // Log de error.
            }
        }
    }

    // Cierra la sesión del usuario.
    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clearSession() // Limpia la información de la sesión.
            onComplete() // Llama al callback al completar el cierre de sesión.
        }
    }

    // Obtiene el nombre de un destino por su ID como un LiveData.
    fun getDestinationName(destinationId: Int): LiveData<String> {
        return destinationRepository.getDestinationByIdFlow(destinationId)
            .map { it?.name ?: "" } // Mapea el destino a su nombre, o cadena vacía si es nulo.
            .asLiveData()
    }
}