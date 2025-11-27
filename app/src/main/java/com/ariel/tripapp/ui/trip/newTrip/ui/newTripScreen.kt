@file:OptIn(ExperimentalMaterial3Api::class)
package com.ariel.tripapp.ui.trip.newTrip.ui

import android.app.DatePickerDialog
import android.content.Context
import android.widget.DatePicker
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ariel.tripapp.ui.theme.DarkBackground
import com.ariel.tripapp.ui.theme.DarkSurface
import com.ariel.tripapp.ui.theme.Primary
import com.ariel.tripapp.ui.theme.Secondary
import com.ariel.tripapp.ui.theme.TextPrimary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NewTripScreen(
    navController: NavController,
    viewModel: NewTripViewModel = hiltViewModel()
) {
    // Define el tema de Material para la pantalla de nuevo viaje.
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Primary,
            secondary = Secondary,
            background = DarkBackground,
            surface = DarkSurface,
            onPrimary = TextPrimary,
            onSecondary = TextPrimary,
            onBackground = TextPrimary,
            onSurface = TextPrimary,
            error = Color(0xFFFF6B6B),
            onError = Color.Black
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            NewTripForm(
                modifier = Modifier.align(Alignment.Center),
                viewModel = viewModel,
                navController = navController
            )
        }
    }
}

@Composable
fun NewTripForm(
    modifier: Modifier,
    viewModel: NewTripViewModel,
    navController: NavController
) {
    // Observa el mensaje de error del ViewModel.
    val errorMessage by viewModel.errorMessage
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "NUEVO VIAJE",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Campos de entrada para la información del viaje.
        DestinationField(viewModel) // Campo para el destino.
        ImageUrlField(viewModel) // Campo para la URL de la imagen (opcional).
        DescriptionField(viewModel) // Campo para la descripción.

        // Campos para seleccionar las fechas de inicio y fin.
        DatePickerField(
            label = "Fecha de inicio",
            selectedDate = viewModel.startDate.value,
            onDateSelected = viewModel::setStartDate
        )
        DatePickerField(
            label = "Fecha de fin",
            selectedDate = viewModel.endDate.value,
            onDateSelected = { date ->
                // Valida que la fecha de fin no sea anterior a la de inicio.
                if (date.before(viewModel.startDate.value)) {
                    Toast.makeText(context, "La fecha de fin no puede ser anterior a la de inicio", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.setEndDate(date)
                }
            }
        )

        // Muestra el mensaje de error si existe.
        ErrorMessage(errorMessage)
        // Verifica si el formulario es válido para habilitar el botón de añadir.
        val isFormValid = viewModel.isFormValid()

        // Botón para añadir el nuevo viaje.
        AddTripButton(
            isEnabled = isFormValid,
            onNewTripSelected = {
                coroutineScope.launch {
                    viewModel.addTrip(
                        onSuccess = { navController.popBackStack() }, // Vuelve a la pantalla anterior.
                        onError = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() } // Muestra el error.
                    )
                }
            }
        )

        // Botón para volver a la pantalla anterior.
        BackButton(navController)
    }
}

@Composable
fun ErrorMessage(errorMessage: String?) {
    // Muestra un texto con el mensaje de error si no es nulo.
    errorMessage?.let {
        Text(
            text = it,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(8.dp)
        )
    }
}

@Composable
fun DatePickerField(
    label: String,
    selectedDate: Date,
    onDateSelected: (Date) -> Unit
) {
    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val displayed = remember(selectedDate) { dateFormat.format(selectedDate) }

    TextField(
        value = displayed,
        onValueChange = {},
        readOnly = true,
        label = { Text(label, color = MaterialTheme.colorScheme.onBackground) },
        textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onBackground),
        trailingIcon = {
            // Icono para abrir el selector de fechas.
            IconButton(onClick = {
                dateSelector(selectedDate, context, onDateSelected)
            }) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { dateSelector(selectedDate, context, onDateSelected) } // Permite abrir el selector al hacer clic en el campo.
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        colors = TextFieldDefaults.textFieldColors(
            containerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

private fun dateSelector(
    selectedDate: Date,
    context: Context,
    onDateSelected: (Date) -> Unit
) {
    val cal = Calendar.getInstance().apply { time = selectedDate }
    val dialog = DatePickerDialog(
        context,
        { _: DatePicker, y, m, d ->
            cal.set(y, m, d)
            onDateSelected(cal.time)
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    )

    dialog.apply {
        datePicker.calendarViewShown = true // Muestra el calendario directamente.
        setOnShowListener {
            // Cambia el color de los botones del diálogo.
            getButton(android.app.AlertDialog.BUTTON_POSITIVE)
                .setTextColor(Secondary.toArgb())
            getButton(android.app.AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(Primary.toArgb())
        }
        show()
    }
}

@Composable
fun DestinationField(viewModel: NewTripViewModel) {
    val destinationName by viewModel.destinationName
    TextField(
        value = destinationName,
        onValueChange = { viewModel.setDestinationName(it) },
        placeholder = { Text("Destino", color = MaterialTheme.colorScheme.onBackground) },
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onBackground),
        colors = TextFieldDefaults.textFieldColors(
            containerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
fun ImageUrlField(viewModel: NewTripViewModel) {
    val imageUrl by viewModel.destinationImage
    TextField(
        value = imageUrl,
        onValueChange = { viewModel.setDestinationImage(it) },
        placeholder = { Text("URL de la imagen (opcional)", color = MaterialTheme.colorScheme.onBackground) },
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onBackground),
        colors = TextFieldDefaults.textFieldColors(
            containerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
fun DescriptionField(viewModel: NewTripViewModel) {
    val desc by viewModel.description
    TextField(
        value = desc,
        onValueChange = { viewModel.setDescription(it) },
        placeholder = { Text("Descripción", color = MaterialTheme.colorScheme.onBackground) },
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        singleLine = false,
        textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onBackground),
        colors = TextFieldDefaults.textFieldColors(
            containerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
fun AddTripButton(
    isEnabled: Boolean,
    onNewTripSelected: () -> Unit
) {
    // Botón para añadir un nuevo viaje.
    Button(
        onClick = onNewTripSelected,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isEnabled) Primary else MaterialTheme.colorScheme.primary // Cambia el color si no está habilitado.
        ),
        enabled = isEnabled // Habilita el botón si el formulario es válido.
    ) {
        Text(
            text = "Añadir viaje",
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun BackButton(navController: NavController) {
    // Botón de texto para volver a la pantalla anterior.
    TextButton(
        onClick = { navController.popBackStack() },
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Text(
            text = "Volver",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}