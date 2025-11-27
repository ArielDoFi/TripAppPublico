package com.ariel.tripapp.ui.trip.ui.filesScreen

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.documentfile.provider.DocumentFile
import androidx.hilt.navigation.compose.hiltViewModel
import com.ariel.tripapp.R
import com.ariel.tripapp.ui.theme.*

@Composable
fun BoardingPassSection(
    tripId: Int,
    fileViewModel: FileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    // Obtiene la lista de URLs de los billetes de embarque del ViewModel.
    val boardingPassUrls by remember { derivedStateOf { fileViewModel.boardingPassUrls } }
    // URL del billete a eliminar (para el diálogo de confirmación).
    var urlToDelete by remember { mutableStateOf<String?>(null) }
    // Controla la visibilidad del diálogo de confirmación de eliminación.
    var showDialog by remember { mutableStateOf(false) }
    // Mensaje de error a mostrar.
    val errorMessage by fileViewModel.errorMessage.collectAsState(initial = null)
    // Indica si se está subiendo un archivo.
    val isUploading by fileViewModel.isUploading.collectAsState()

    // Carga los billetes de embarque al iniciar o cuando cambia el ID del viaje.
    LaunchedEffect(tripId) {
        fileViewModel.loadBoardingPasses(tripId)
    }

    // Define el tema de Material para la sección de billetes de embarque.
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Primary, secondary = Secondary,
        background = DarkBackground, surface = DarkSurface,
        onPrimary = TextPrimary, onSecondary = TextPrimary,
        onBackground = TextPrimary, onSurface = TextPrimary,
        error = Color(0xFFFF6B6B), onError = Color.Black
    )) {
        Box(Modifier.fillMaxSize()) {

            // Indicador de carga que se superpone a la pantalla durante la subida.
            if (isUploading) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(DarkBackground.copy(alpha = 0.6f))
                        .zIndex(2f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Primary)
                        Spacer(Modifier.height(8.dp))
                        Text("Subiendo archivo...", color = TextPrimary)
                    }
                }
            }

            // Diálogo de confirmación para eliminar un billete.
            if (showDialog && urlToDelete != null) {
                AlertDialog(
                    onDismissRequest = { showDialog = false; urlToDelete = null },
                    title = { Text("Confirmar eliminación", color = TextPrimary) },
                    text = { Text("¿Deseas eliminar este billete?", color = TextSecondary) },
                    confirmButton = {
                        TextButton(onClick = {
                            fileViewModel.deleteBoardingPass(tripId, urlToDelete!!)
                            showDialog = false
                            urlToDelete = null
                        }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false; urlToDelete = null }) {
                            Text("Cancelar", color = Primary)
                        }
                    },
                    containerColor = DarkSurface
                )
            }

            // Muestra el mensaje de error si existe.
            errorMessage?.let { msg ->
                LaunchedEffect(msg) {
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    fileViewModel.clearError()
                }
            }

            // Muestra un mensaje si no hay billetes subidos.
            if (boardingPassUrls.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.DateRange, contentDescription = null,
                            tint = Primary, modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No hay billetes subidos", color = TextSecondary)
                    }
                }
            } else {
                // Lista los billetes de embarque.
                LazyColumn(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Transparent)
                        .padding(bottom = 70.dp), // Espacio para el FAB.
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(boardingPassUrls) { url ->
                        val uri = Uri.parse(url)
                        val name = uri.lastPathSegment?.substringAfterLast("/")?.substringBefore("?") ?: "Documento"
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {
                            Column(
                                Modifier.clickable {
                                    // Intent para abrir el PDF del billete.
                                    Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(uri, "application/pdf")
                                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    }.also(context::startActivity)
                                }
                            ) {
                                // Icono representativo del billete.
                                Image(
                                    painter = painterResource(R.drawable.ticket_icon),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                )
                                // Barra inferior con el nombre y botón de eliminar.
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(Primary.copy(alpha = 0.9f))
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(name, color = TextPrimary, modifier = Modifier.weight(1f))
                                    // Botón para iniciar el diálogo de eliminación.
                                    IconButton(onClick = {
                                        urlToDelete = url
                                        showDialog = true
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                // Degradado en la parte inferior para mejorar la visibilidad del FAB.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .align(Alignment.BottomCenter)
                        .zIndex(1f)
                        .background(Brush.verticalGradient(
                            colors = listOf(Color.Transparent, DarkBackground)
                        ))
                )
            }
        }
    }
}

@Composable
fun AddBoardingPassFab(
    tripId: Int,
    fileViewModel: FileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    // Lanzador para seleccionar un documento (PDF) para subir.
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            // Persiste los permisos para acceder al URI del documento.
            context.contentResolver.takePersistableUriPermission(
                it, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            // Llama al ViewModel para subir el billete.
            fileViewModel.uploadBoardingPass(tripId, it, context)
        }
    }

    // Botón flotante para añadir un nuevo billete de embarque.
    Box(
        Modifier
            .fillMaxSize()
            .padding(8.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        FloatingActionButton(
            onClick = { launcher.launch(arrayOf("application/pdf")) },
            containerColor = Primary,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
        }
    }
}