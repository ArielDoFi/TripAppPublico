package com.ariel.tripapp.ui.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ariel.tripapp.data.entities.Trip
import com.ariel.tripapp.navigation.AppScreens
import com.ariel.tripapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    navController: NavController
) {
    // Observa la lista de viajes del ViewModel, inicializando con una lista vacía.
    val trips by viewModel.trips.observeAsState(emptyList())
    // Observa el nombre del usuario del ViewModel, inicializando con "Usuario".
    val userName by viewModel.userName.observeAsState("Usuario")

    // Define el tema de Material para la pantalla de inicio.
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
        Scaffold(
            containerColor = DarkBackground,
            topBar = { HomeTopBar(userName, viewModel, navController) }, // Barra superior de la pantalla de inicio.
            floatingActionButton = {
                // Botón flotante para crear un nuevo viaje.
                FloatingActionButton(
                    onClick = { navController.navigate(AppScreens.NewTrip.route) },
                    containerColor = Primary,
                    elevation = FloatingActionButtonDefaults.elevation(6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir viaje", tint = TextPrimary)
                }
            }
        ) { paddingValues ->
            // Muestra un mensaje si no hay viajes, o la lista de viajes.
            if (trips.isEmpty()) {
                HomeEmptyState(Modifier.padding(paddingValues))
            } else {
                LazyColumn(
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(trips) { trip ->
                        // Muestra cada viaje en una tarjeta.
                        TripCard(
                            trip = trip,
                            onClick = { navController.navigate("trip/${trip.tripId}") }, // Navega a los detalles del viaje.
                            onDelete = { viewModel.deleteTrip(it) }, // Llama a la función para eliminar el viaje.
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    userName: String,
    viewModel: HomeViewModel,
    navController: NavController
) {
    // Controla la expansión del menú de opciones.
    var expanded by remember { mutableStateOf(false) }
    TopAppBar(
        title = {
            Column {
                Text("Mis Viajes", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text("¡Hola, $userName!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        },
        colors = TopAppBarDefaults.smallTopAppBarColors(
            containerColor = DarkSurface,
            titleContentColor = TextPrimary,
            actionIconContentColor = TextPrimary
        ),
        actions = {
            // Botón para mostrar el menú de opciones.
            IconButton(onClick = { expanded = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = TextPrimary)
            }
            // Menú desplegable de opciones.
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("Cerrar sesión", color = TextPrimary) },
                    onClick = {
                        expanded = false
                        viewModel.logout {
                            navController.navigate(AppScreens.Login.route) {
                                popUpTo(AppScreens.Login.route) { inclusive = true } // Limpia la pila al cerrar sesión.
                            }
                        }
                    },
                    leadingIcon = { Icon(Icons.Default.Logout, contentDescription = null, tint = TextPrimary) }
                )
            }
        }
    )
}

@Composable
fun HomeEmptyState(modifier: Modifier = Modifier) {
    // Muestra un estado vacío si no hay viajes.
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(72.dp), tint = Primary)
            Spacer(Modifier.height(8.dp))
            Text("Aún no tienes viajes", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripCard(
    trip: Trip,
    onClick: () -> Unit,
    onDelete: (Trip) -> Unit,
    viewModel: HomeViewModel
) {
    // Controla la visibilidad del diálogo de confirmación de eliminación.
    var showDialog by remember { mutableStateOf(false) }
    // Formatea la fecha de inicio del viaje.
    val dateText = remember(trip) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(trip.startDate)
    }
    // Observa el nombre del destino del viaje.
    val destName by viewModel.getDestinationName(trip.destinationId).observeAsState(trip.description)

    Card(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick), // Hace que la tarjeta sea clickable.
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(destName, style = MaterialTheme.typography.titleLarge, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Fecha: $dateText", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            // Botón para mostrar el diálogo de eliminación.
            IconButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }

    // Diálogo de confirmación para eliminar un viaje.
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirmar eliminación", color = TextPrimary) },
            text = { Text("¿Seguro que quieres borrar este viaje?", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(trip) // Llama a la función para eliminar el viaje.
                    showDialog = false
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar", color = Primary)
                }
            },
            containerColor = DarkSurface
        )
    }
}