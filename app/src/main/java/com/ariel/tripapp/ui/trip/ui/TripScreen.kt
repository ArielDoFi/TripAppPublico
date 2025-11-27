package com.ariel.tripapp.ui.trip.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.ariel.tripapp.ui.login.data.session.SessionManager
import com.ariel.tripapp.ui.trip.ui.calendarScreen.CalendarScreen
import com.ariel.tripapp.ui.trip.ui.filesScreen.BoardingPassSection
import com.ariel.tripapp.ui.trip.ui.filesScreen.AddBoardingPassFab
import com.ariel.tripapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TripScreen(
    navController: NavController,
    tripId: Int,
    viewModel: TripViewModel = hiltViewModel()
) {
    // Carga los datos del viaje al iniciar la pantalla.
    LaunchedEffect(tripId) {
        viewModel.loadTrip(tripId)
    }
    // Formateador de fechas para mostrar en la UI.
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val formattedStartDate = dateFormat.format(viewModel.startDate.value)
    val formattedEndDate = dateFormat.format(viewModel.endDate.value)

    // Títulos de las pestañas para la navegación.
    val tabTitles = listOf("Detalles", "Billetes", "Calendario")
    // Estado para controlar la pestaña seleccionada.
    var selectedTabIndex by remember { mutableStateOf(0) }

    // Define el tema de Material para la pantalla del viaje.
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
        Scaffold(
            topBar = { TripTopBar(navController, viewModel, tripId) },
            bottomBar = {
                // Muestra el botón de invitar solo en la pestaña de detalles.
                if (selectedTabIndex == 0) {
                    AddUserButton(tripId = tripId)
                }
            },
            floatingActionButton = {
                // Muestra el FAB de añadir billete solo en la pestaña de billetes.
                if (selectedTabIndex == 1) {
                    AddBoardingPassFab(tripId)
                }
            },
            containerColor = DarkBackground
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Barra de pestañas para navegar entre las secciones del viaje.
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = DarkSurface
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        Tab(
                            text = { Text(title, color = TextPrimary) },
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Contenido dinámico basado en la pestaña seleccionada.
                when (selectedTabIndex) {
                    0 -> {
                        // Pestaña de Detalles del viaje.
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item {
                                TripImage(
                                    imageUrl = viewModel.destinationImg.value,
                                    destinationName = viewModel.destinationName.value,
                                    userName = viewModel.userName.value
                                )
                            }
                            item {
                                TripDetails(
                                    description = viewModel.description.value,
                                    formattedStartDate = formattedStartDate,
                                    formattedEndDate = formattedEndDate
                                )
                            }
                            item {
                                InvitedUsersCard(usernames = viewModel.participants)
                            }
                        }
                    }
                    1 -> {
                        // Pestaña de Billetes de embarque.
                        BoardingPassSection(tripId = tripId)
                    }
                    2 -> // Pestaña del Calendario del viaje.
                        CalendarScreen(
                            tripId = tripId,
                            startDate = viewModel.startDate.value,
                            endDate = viewModel.endDate.value
                        )
                }
            }
        }
    }
}

// Barra superior de la pantalla del viaje con opciones.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripTopBar(navController: NavController, viewModel: TripViewModel, tripId: Int) {
    val context = LocalContext.current
    // Obtiene el ID del usuario actual para la opción de salir del viaje.
    val sessionManager = remember { SessionManager(context) }
    val userId by sessionManager.userIdFlow.collectAsState(initial = null)
    // Estado para controlar la visibilidad del menú desplegable.
    var expanded by remember { mutableStateOf(false) }
    TopAppBar(
        title = { Text("Detalles del Viaje", color = TextPrimary) },
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Atrás",
                    tint = TextPrimary
                )
            }
        },
        actions = {
            // Botón para mostrar el menú de opciones.
            IconButton(onClick = { expanded = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = TextPrimary)
            }
            // Menú desplegable con opciones.
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(DarkSurface)
            ) {
                // Opción para eliminar el viaje (solo el creador debería ver esto).
                DropdownMenuItem(
                    text = { Text("Eliminar viaje", color = TextPrimary) },
                    onClick = {
                        viewModel.deleteTrip(tripId) { navController.popBackStack() }
                        expanded = false
                    },
                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = TextPrimary) }
                )
                // Opción para salir del viaje.
                DropdownMenuItem(
                    text = { Text("Salir del viaje", color = TextPrimary) },
                    onClick = {
                        expanded = false
                        navController.navigateUp()
                        userId?.let { uid ->
                            viewModel.leaveTrip(tripId, uid)
                        }
                    },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TextPrimary) }
                )
            }
        },
        colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = DarkSurface)
    )
}

// Botón para invitar a usuarios al viaje.
@Composable
fun AddUserButton(tripId: Int) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = {
                // Crea un enlace profundo para invitar a usuarios.
                val deepLink = "https://tripapp-6e535.web.app/invite?tripId=$tripId"
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, "¡Únete a mi viaje en TrippApp!\n$deepLink")
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(sendIntent, null))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Invitar", color = TextPrimary)
        }
    }
}

// Muestra la imagen del destino con un degradado y el nombre del destino.
@Composable
fun TripImage(imageUrl: String, destinationName: String, userName: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = "Imagen del destino",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Degradado en la parte inferior de la imagen.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, DarkBackground.copy(alpha = 0.9f))
                    )
                )
        )
        // Nombre del destino en la parte inferior izquierda.
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 24.dp)
                .background(color = DarkBackground.copy(alpha = 0.7f), shape = RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Text(
                text = destinationName,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        // Nombre del creador en la parte inferior derecha.
        Text(
            text = userName,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 14.sp,
            color = TextPrimary.copy(alpha = 0.8f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 24.dp)
                .background(DarkBackground.copy(alpha = 0.7f), shape = RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// Muestra los detalles del viaje como la descripción y las fechas.
@Composable
fun TripDetails(description: String, formattedStartDate: String, formattedEndDate: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(Primary.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Detalles del viaje",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Divider(
            color = TextPrimary.copy(alpha = 0.3f),
            thickness = 1.dp,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "Fecha del viaje",
                tint = Primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Fecha: $formattedStartDate - $formattedEndDate",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
        }
    }
}

// Muestra la lista de usuarios invitados al viaje.
@Composable
fun InvitedUsersCard(usernames: List<String>) {
    if (usernames.isEmpty()) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Fondo blureado para la tarjeta.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Primary.copy(alpha = 0.08f),
                            Primary.copy(alpha = 0.03f)
                        )
                    )
                )
                .blur(16.dp)
        )

        // Contenido principal de la tarjeta.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Participantes",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Lista de nombres de usuario de los participantes.
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
            ) {
                items(usernames, key = { it }) { username ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        // Icono de usuario genérico.
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Gray.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "User Icon",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = username,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}