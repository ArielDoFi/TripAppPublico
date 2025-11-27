package com.ariel.tripapp.ui.trip.ui.filesScreen

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ariel.tripapp.data.repository.TripRepository
import com.ariel.tripapp.data.supabase.StorageService
import com.ariel.tripapp.utils.UriUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.ariel.tripapp.utils.UploadType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FileViewModel @Inject constructor(
    private val tripRepository: TripRepository
) : ViewModel() {

    // Lista mutable de URLs de los billetes de embarque.
    private val _boardingPassUrls = mutableStateListOf<String>()
    val boardingPassUrls: SnapshotStateList<String> = _boardingPassUrls

    // Estado para el mensaje de error.
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Estado para indicar si se está subiendo un archivo.
    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading

    // Carga las URLs de los billetes de embarque de un viaje específico.
    fun loadBoardingPasses(tripId: Int) = viewModelScope.launch {
        tripRepository.getTripById(tripId)
            ?.boardingPassUrl
            .orEmpty()
            .let {
                _boardingPassUrls.clear()
                _boardingPassUrls.addAll(it)
            }
    }

    // Sube un billete de embarque a la nube y actualiza la lista de URLs.
    fun uploadBoardingPass(tripId: Int, uri: Uri, context: Context) {
        viewModelScope.launch {
            _isUploading.value = true
            try {
                // Lee los bytes del archivo desde el URI.
                val bytes = UriUtils.uriToByteArray(context, uri)
                if (bytes == null) {
                    _errorMessage.value = "No se pudo leer el archivo"
                    return@launch
                }
                val filename = UriUtils.getFileName(context, uri)

                // Sube el archivo a la nube y obtiene la URL.
                val url = StorageService.uploadDocument(
                    tripId = tripId,
                    eventId = 0, // No asociado a un evento específico.
                    fileBytes = bytes,
                    filename = filename,
                    type = UploadType.BOARDING_PASS
                )
                if (url == null) {
                    _errorMessage.value = "Error al subir a la nube"
                    return@launch
                }

                // Obtiene el viaje para actualizar su lista de billetes.
                val trip = tripRepository.getTripById(tripId)
                if (trip == null) {
                    _errorMessage.value = "Viaje no encontrado"
                    return@launch
                }

                // Añade la nueva URL a la lista de billetes del viaje y actualiza la base de datos.
                val updated = trip.boardingPassUrl.orEmpty().toMutableList().apply { add(url) }
                tripRepository.updateTrip(trip.copy(boardingPassUrl = updated))

                // Actualiza la lista local de URLs.
                _boardingPassUrls.clear()
                _boardingPassUrls.addAll(updated)
            } finally {
                _isUploading.value = false
            }
        }
    }

    // Elimina un billete de embarque de la nube y actualiza la lista de URLs.
    fun deleteBoardingPass(tripId: Int, url: String) {
        viewModelScope.launch {
            val base = "documents/"
            val path = url.substringAfter(base).substringBefore("?")
            if (path.isBlank()) return@launch

            // Intenta eliminar el archivo de la nube.
            val deleted = StorageService.deleteDocument(path)
            if (!deleted) {
                _errorMessage.value = "No se pudo eliminar en Supabase"
                return@launch
            }
            // Obtiene el viaje para actualizar su lista de billetes.
            val trip = tripRepository.getTripById(tripId)
            if (trip == null) {
                _errorMessage.value = "Viaje no encontrado"
                return@launch
            }
            // Remueve la URL de la lista de billetes del viaje y actualiza la base de datos.
            val updated = trip.boardingPassUrl.orEmpty().toMutableList().apply { remove(url) }
            tripRepository.updateTrip(trip.copy(boardingPassUrl = updated))
            // Actualiza la lista local de URLs.
            _boardingPassUrls.clear()
            _boardingPassUrls.addAll(updated)
            Log.d("StorageService", "Deleting document at path: $path")
        }
    }

    // Limpia el mensaje de error.
    fun clearError() {
        _errorMessage.value = null
    }
}