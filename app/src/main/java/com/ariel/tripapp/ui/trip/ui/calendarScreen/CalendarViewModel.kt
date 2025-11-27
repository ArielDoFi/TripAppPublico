package com.ariel.tripapp.ui.trip.ui.calendarScreen

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ariel.tripapp.data.entities.ItineraryEvent
import com.ariel.tripapp.data.repository.ItineraryRepository
import com.ariel.tripapp.data.supabase.StorageService
import com.ariel.tripapp.utils.UploadType
import com.ariel.tripapp.utils.UriUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val itineraryRepository: ItineraryRepository
) : ViewModel() {

    // Lista mutable de eventos del itinerario.
    val events = mutableStateListOf<ItineraryEvent>()
    // Controla la visibilidad del diálogo de eventos.
    val showDialog = mutableStateOf(false)
    // Fecha seleccionada para mostrar/editar en el diálogo.
    val dialogDate = mutableStateOf<Date?>(null)
    // Descripción del evento en el diálogo.
    val dialogDescription = mutableStateOf("")
    // Lista mutable de URLs de documentos adjuntos en el diálogo.
    val dialogDocs = mutableStateListOf<String>()

    // Carga los eventos del itinerario para un viaje específico.
    fun loadEvents(tripId: Int) {
        viewModelScope.launch {
            events.clear()
            events.addAll(itineraryRepository.getEvents(tripId))
        }
    }

    // Se llama cuando se hace clic en un día del calendario.
    fun onDayClick(tripId: Int, date: Date) {
        viewModelScope.launch {
            val existing = itineraryRepository.getEvent(tripId, date)
            dialogDate.value = date
            // Si existe un evento para ese día, carga su información en el diálogo.
            if (existing != null) {
                dialogDescription.value = existing.description
                dialogDocs.clear()
                dialogDocs.addAll(existing.docs.orEmpty())
            } else {
                // Si no existe, limpia los campos del diálogo.
                dialogDescription.value = ""
                dialogDocs.clear()
            }
            showDialog.value = true
        }
    }

    // Guarda o actualiza un evento del itinerario.
    fun saveEvent(tripId: Int) {
        val date = dialogDate.value ?: return
        val desc = dialogDescription.value.trim()
        viewModelScope.launch {
            val existing = itineraryRepository.getEvent(tripId, date)
            // Guarda el evento si hay descripción o documentos adjuntos.
            if (desc.isNotBlank() || dialogDocs.isNotEmpty()) {
                val event = ItineraryEvent(
                    id = existing?.id ?: 0,
                    tripId = tripId,
                    date = date,
                    description = desc,
                    docs = dialogDocs.toList()
                )
                itineraryRepository.upsert(event) // Inserta o actualiza el evento.
            } else if (existing != null) {
                itineraryRepository.delete(existing) // Elimina el evento si no hay descripción ni documentos.
            }
            loadEvents(tripId) // Recarga la lista de eventos.
            showDialog.value = false
        }
    }

    // Cierra el diálogo de eventos y limpia sus campos.
    fun dismissDialog() {
        showDialog.value = false
        dialogDate.value = null
        dialogDescription.value = ""
        dialogDocs.clear()
    }

    // Sube un documento (PDF) a Supabase y añade su URL a la lista de documentos del diálogo.
    fun uploadEventDocument(tripId: Int, date: Date, uri: Uri, context: Context) {
        viewModelScope.launch {
            // 1) Lee los bytes del Uri del documento.
            val bytes = UriUtils.uriToByteArray(context, uri)
            if (bytes == null) return@launch
            val filename = UriUtils.getFileName(context, uri)

            // 2) Determina el ID del evento (0 si es nuevo, o el ID existente).
            val existing = itineraryRepository.getEvent(tripId, date)
            val eventId = existing?.id ?: 0

            // 3) Sube el documento a Supabase y obtiene la URL.
            val url = StorageService.uploadDocument(tripId, eventId, bytes, filename, UploadType.EVENT)
            url?.let { dialogDocs.add(it) } // Añade la URL a la lista de documentos del diálogo.
        }
    }

    // Elimina una URL de documento de la lista local (la eliminación del almacenamiento se realiza al guardar).
    fun deleteEventDocument(url: String) {
        viewModelScope.launch {
            val base = "documents/"
            val path = url.substringAfter(base).substringBefore("?") // Extrae la ruta del archivo de la URL.
            val deleted = StorageService.deleteDocument(path) // Intenta eliminar el documento de Supabase.
            if (deleted) {
                dialogDocs.remove(url) // Si la eliminación en Supabase fue exitosa, remueve la URL de la lista local.
            }
        }
    }
}