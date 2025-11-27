// com/ariel/tripapp/ui/trip/ui/calendarScreen/CalendarScreen.kt
@file:OptIn(ExperimentalMaterial3Api::class)

package com.ariel.tripapp.ui.trip.ui.calendarScreen

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ariel.tripapp.ui.theme.*
import com.ariel.tripapp.utils.UriUtils
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarScreen(
    tripId: Int,
    startDate: Date,
    endDate: Date,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    // Define el tema de Material para la pantalla del calendario.
    MaterialTheme(colorScheme = darkColorScheme(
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
    )) {
        val context = LocalContext.current

        // Carga los eventos al iniciar o cuando cambia el ID del viaje.
        LaunchedEffect(tripId) {
            viewModel.loadEvents(tripId)
        }

        // Genera la lista de fechas dentro del rango del viaje.
        val datesInRange = remember(startDate, endDate) {
            generateSequence(startDate) { prev ->
                Calendar.getInstance().apply {
                    time = prev
                    add(Calendar.DATE, 1)
                }.time.takeIf { it <= endDate }
            }.toList()
        }
        // Formateador para mostrar solo el día del mes.
        val dayFormat = SimpleDateFormat("dd", Locale.getDefault())

        Box(
            Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(16.dp)
        ) {
            Column {
                // Encabezado de la pantalla.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Calendario del viaje",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(16.dp))

                // Leyenda para indicar días con actividad.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(16.dp)
                            .background(Primary, RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Día con actividad", color = TextSecondary)
                }
                Spacer(Modifier.height(16.dp))

                // Grid que muestra los días del viaje.
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(datesInRange) { date ->
                        // Busca si hay un evento para el día actual.
                        val event = viewModel.events.find { isSameDay(it.date, date) }
                        val hasEvent = event != null
                        // Celdas individuales para cada día.
                        DayCell(
                            dayText = dayFormat.format(date),
                            hasEvent = hasEvent,
                            attachedDocs = event?.docs.orEmpty(), // Lista de documentos adjuntos al evento.
                            onClick = { viewModel.onDayClick(tripId, date) } // Acción al hacer clic en un día.
                        )
                    }
                }
            }

            // Diálogo para mostrar y editar la actividad de un día.
            if (viewModel.showDialog.value) {
                EventDialogWithDocs(
                    tripId = tripId,
                    date = viewModel.dialogDate.value!!,
                    description = viewModel.dialogDescription.value,
                    attachedDocs = viewModel.dialogDocs,
                    onDescriptionChange = { viewModel.dialogDescription.value = it },
                    onAddDoc = { uri ->
                        viewModel.uploadEventDocument(tripId, viewModel.dialogDate.value!!, uri, context)
                    },
                    onDeleteDoc = { docUrl -> viewModel.deleteEventDocument(docUrl) },
                    onSave = { viewModel.saveEvent(tripId) },
                    onDismiss = { viewModel.dismissDialog() }
                )
            }
        }
    }
}

/** Comprueba si dos objetos Date representan el mismo día calendario. */
fun isSameDay(date1: Date, date2: Date): Boolean {
    val cal1 = Calendar.getInstance().apply { time = date1 }
    val cal2 = Calendar.getInstance().apply { time = date2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
            && cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH)
            && cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
}

@Composable
private fun DayCell(
    dayText: String,
    hasEvent: Boolean,
    attachedDocs: List<String>,
    onClick: () -> Unit
) {
    val hasDocs = attachedDocs.isNotEmpty()
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (hasEvent || hasDocs) Primary else DarkSurface
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = dayText, color = TextPrimary, fontSize = 16.sp)
            // Indica visualmente si hay documentos adjuntos.
            if (hasDocs) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(10.dp)
                        .background(Secondary, RoundedCornerShape(50))
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventDialogWithDocs(
    tripId: Int,
    date: Date,
    description: String,
    attachedDocs: List<String>,
    onDescriptionChange: (String) -> Unit,
    onAddDoc: (Uri) -> Unit,
    onDeleteDoc: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val formatted = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)
    val context = LocalContext.current
    // Lanzador para seleccionar documentos (PDFs).
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? -> uri?.let(onAddDoc) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Actividad: $formatted", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 300.dp)
                    .padding(4.dp)
            ) {
                // Campo para la descripción de la actividad.
                TextField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    placeholder = { Text("¿Qué harás este día?", color = TextSecondary) },
                    textStyle = TextStyle(color = TextPrimary, fontSize = 16.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    maxLines = 6,
                    colors = TextFieldDefaults.textFieldColors(
                        focusedIndicatorColor = Secondary,
                        unfocusedIndicatorColor = TextSecondary,
                        cursorColor = Secondary,
                        containerColor = DarkSurface
                    )
                )

                Spacer(Modifier.height(12.dp))

                // Lista de documentos adjuntos.
                if (attachedDocs.isNotEmpty()) {
                    Text("Documentos adjuntos:", color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                    ) {
                        items(attachedDocs) { url ->
                            val uri = Uri.parse(url)
                            val name = uri.lastPathSegment?.substringAfterLast("/")?.substringBefore("?") ?: "Documento"
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        // Intent para abrir el PDF.
                                        Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(uri, "application/pdf")
                                            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
                                        }.also(context::startActivity)
                                    }
                                    .background(DarkSurface, RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Secondary)
                                Spacer(Modifier.width(8.dp))
                                Text(name, color = TextSecondary, modifier = Modifier.weight(1f), maxLines = 1)
                                // Botón para eliminar un documento adjunto.
                                IconButton(onClick = { onDeleteDoc(url) }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // Botón para adjuntar un nuevo PDF.
                Button(
                    onClick = { launcher.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    colors = ButtonDefaults.buttonColors(containerColor = Secondary)
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null, tint = TextPrimary)
                    Spacer(Modifier.width(4.dp))
                    Text("Adjuntar PDF", color = TextPrimary)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) { Text("Guardar", color = Primary) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        },
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    )
}