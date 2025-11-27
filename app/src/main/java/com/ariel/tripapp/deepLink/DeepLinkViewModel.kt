package com.ariel.tripapp.deepLink

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ariel.tripapp.data.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeepLinkViewModel @Inject constructor(
    private val tripRepository: TripRepository
) : ViewModel() {

    // Añade al usuario a un viaje específico y notifica el resultado.
    fun joinTrip(tripId: Int, userId: Int, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                tripRepository.addParticipant(tripId, userId)
                onComplete(true) // Indica que la operación fue exitosa.
            } catch (e: Exception) {
                Log.e("DeepLinkVM", "Error al unirse al viaje: ${e.message}")
                onComplete(false) // Indica que la operación falló.
            }
        }
    }
}