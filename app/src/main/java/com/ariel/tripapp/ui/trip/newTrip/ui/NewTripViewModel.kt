package com.ariel.tripapp.ui.trip.newTrip.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.ariel.tripapp.data.entities.Destination
import com.ariel.tripapp.data.entities.Trip
import com.ariel.tripapp.data.repository.DestinationRepository
import com.ariel.tripapp.data.repository.TripRepository
import com.ariel.tripapp.ui.login.data.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class NewTripViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val destinationRepository: DestinationRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    // Lista de URLs de imágenes de stock.
    private val imagenes = listOf(
        "https://cdn.forbes.com.mx/2017/09/Viajar-no-tiene-por-qu%C3%A9-ser-un-problema-para-tus-negocios.-e1632418586990-640x360.jpg",
        "https://www.omintassistance.com.ar/blog/wp-content/uploads/2019/10/Nota-940x510.jpg",
        "https://saposyprincesas.elmundo.es/assets/2021/05/Viajar-dentro-y-fuera-de-Espana-Maldivas.jpg"
    )

    // Estado del nombre del destino.
    private val _destinationName = mutableStateOf("")
    val destinationName: State<String> = _destinationName

    // Estado de la URL de la imagen del destino.
    private val _destinationImage = mutableStateOf("")
    val destinationImage: State<String> = _destinationImage

    // Estado de la descripción del viaje.
    private val _description = mutableStateOf("")
    val description: State<String> = _description

    // Estado de la fecha de inicio del viaje.
    private val _startDate = mutableStateOf(Date())
    val startDate: State<Date> = _startDate

    // Estado de la fecha de fin del viaje.
    private val _endDate = mutableStateOf(Date())
    val endDate: State<Date> = _endDate

    // Estado del mensaje de error.
    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    // Actualiza el nombre del destino.
    fun setDestinationName(name: String) {
        _destinationName.value = name
    }

    // Actualiza la URL de la imagen del destino.
    fun setDestinationImage(image: String) {
        _destinationImage.value = image
    }

    // Actualiza la descripción del viaje.
    fun setDescription(desc: String) {
        _description.value = desc
    }

    // Actualiza la fecha de inicio del viaje.
    fun setStartDate(date: Date) {
        _startDate.value = date
        // Ajusta la fecha de fin si es anterior a la nueva fecha de inicio.
        if (_endDate.value.before(date)) {
            _endDate.value = date
        }
        _errorMessage.value = null
    }

    // Actualiza la fecha de fin del viaje.
    fun setEndDate(date: Date) {
        // Muestra un error si la fecha de fin es anterior a la de inicio.
        if (date.before(_startDate.value)) {
            _errorMessage.value = "La fecha de fin no puede ser anterior a la de inicio"
        } else {
            _endDate.value = date
            _errorMessage.value = null
        }
    }

    // Verifica si el formulario es válido.
    fun isFormValid(): Boolean {
        return destinationName.value.isNotBlank()
                && description.value.isNotBlank()
                && errorMessage.value == null
    }

    // Formatea la fecha de inicio.
    fun getFormattedStartDate(): String = dateFormat.format(_startDate.value)

    // Formatea la fecha de fin.
    fun getFormattedEndDate(): String = dateFormat.format(_endDate.value)

    // Obtiene una URL de imagen aleatoria de la lista de stock.
    private fun getRandomImage(): String = imagenes.random()

    // Intenta crear un nuevo viaje.
    fun addTrip(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            // Obtiene el ID del usuario actual.
            val userId = sessionManager.userIdFlow.first()
            if (userId == null) {
                onError("Usuario no identificado")
                return@launch
            }

            // Valida que los campos obligatorios estén llenos.
            if (_destinationName.value.isBlank() || _description.value.isBlank()) {
                onError("Completa los campos obligatorios")
                return@launch
            }

            // Si hay un mensaje de error previo (por las fechas), lo muestra.
            _errorMessage.value?.let { msg ->
                onError(msg)
                return@launch
            }

            // Si no se proporcionó una URL de imagen, usa una aleatoria.
            if (_destinationImage.value.isBlank()) {
                _destinationImage.value = getRandomImage()
            }

            try {
                // Crea un nuevo destino.
                val dest = Destination(
                    name = _destinationName.value,
                    imageUrl = _destinationImage.value
                )
                val destId = destinationRepository.insertDestination(dest).toInt() // Inserta y obtiene el ID.

                // Crea un nuevo viaje.
                val trip = Trip(
                    creadorId = userId,
                    destinationId = destId,
                    startDate = _startDate.value,
                    endDate = _endDate.value,
                    description = _description.value
                )
                val tripId = tripRepository.insertTrip(trip).toInt() // Inserta y obtiene el ID.

                // Añade al creador como participante del viaje.
                tripRepository.addParticipant(tripId, userId)

                onSuccess() // Llama al callback de éxito.
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Error al crear el viaje") // Llama al callback de error.
            }
        }
    }
}