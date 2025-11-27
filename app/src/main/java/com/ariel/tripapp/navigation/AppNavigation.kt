package com.ariel.tripapp.navigation

import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import com.ariel.tripapp.ui.welcome.WelcomeScreen
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.ariel.tripapp.deepLink.DeepLinkViewModel
import com.ariel.tripapp.ui.home.ui.HomeScreen
import com.ariel.tripapp.ui.home.ui.HomeViewModel
import com.ariel.tripapp.ui.login.data.session.SessionManager
import com.ariel.tripapp.ui.login.ui.LoginScreen
import com.ariel.tripapp.ui.login.ui.LoginViewModel
import com.ariel.tripapp.ui.register.ui.RegisterScreen
import com.ariel.tripapp.ui.register.ui.RegisterViewModel
import com.ariel.tripapp.ui.splash.ui.SplashScreen
import com.ariel.tripapp.ui.splash.ui.SplashViewModel
import com.ariel.tripapp.ui.trip.newTrip.ui.NewTripScreen
import com.ariel.tripapp.ui.trip.newTrip.ui.NewTripViewModel
import com.ariel.tripapp.ui.trip.ui.TripScreen
import com.ariel.tripapp.ui.trip.ui.TripViewModel
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Composable
fun AppNavigation(tripIdFromLink: Int?, initMutex: Mutex) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Gestiona la sesión del usuario.
    val sessionManager = remember { SessionManager(context) }
    val userId by sessionManager.userIdFlow.collectAsState(initial = null)

    // ViewModel para la lógica de deep links.
    val deepLinkVm: DeepLinkViewModel = hiltViewModel()

    // Controla si el deep link ya ha sido procesado.
    var deepLinkHandled by rememberSaveable { mutableStateOf(false) }

    // Efecto lanzado cuando cambia tripIdFromLink o userId.
    LaunchedEffect(tripIdFromLink, userId) {
        initMutex.withLock {
            // Procesa el deep link solo si hay un ID de viaje y no se ha manejado aún.
            if (tripIdFromLink != null && !deepLinkHandled) {
                deepLinkHandled = true

                // Si el usuario está logueado, intenta unirse al viaje.
                if (userId != null) {
                    deepLinkVm.joinTrip(tripIdFromLink, userId!!) { success ->
                        Toast.makeText(
                            context,
                            if (success) "Te has unido al viaje" else "No se pudo unir al viaje",
                            Toast.LENGTH_LONG
                        ).show()

                        // Navega a la pantalla del viaje.
                        navController.navigate("trip/$tripIdFromLink") {
                            popUpTo("splash") { inclusive = true } // Limpia la pila hasta la pantalla de splash.
                            launchSingleTop = true // Evita múltiples instancias de la misma pantalla.
                            restoreState = true // Restaura el estado de la pantalla si se vuelve a visitar.
                        }
                    }
                } else {
                    // Si el usuario no está logueado, navega a la pantalla de inicio de sesión.
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true } // Limpia la pila hasta la pantalla de splash.
                    }
                    Toast.makeText(
                        context,
                        "Usuario no registrado. Inicie sesión",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Define el grafo de navegación de la aplicación.
    NavHost(
        navController = navController,
        startDestination = "splash" // Changed back to "splash"
    ) {
        composable(AppScreens.Welcome.route) {
            WelcomeScreen(navController)
        }
        composable("splash") {
            SplashScreen(navController, hiltViewModel<SplashViewModel>())
        }
        composable("login") {
            val vm = hiltViewModel<LoginViewModel>()
            LoginScreen(vm, navController)
        }
        composable("register") {
            val vm = hiltViewModel<RegisterViewModel>()
            RegisterScreen(vm, navController)
        }
        composable("home") {
            val vm = hiltViewModel<HomeViewModel>()
            HomeScreen(vm, navController)
        }
        composable("newTrip") {
            val vm = hiltViewModel<NewTripViewModel>()
            NewTripScreen(navController, vm)
        }
        composable(
            route = "trip/{tripId}", // Ruta con un parámetro dinámico (tripId).
            arguments = listOf(navArgument("tripId") { type = NavType.IntType }) // Define el tipo del argumento.
        ) { backStackEntry ->
            // Extrae el ID del viaje de los argumentos de la ruta.
            val tripId = backStackEntry.arguments?.getInt("tripId") ?: 0
            val vm = hiltViewModel<TripViewModel>()
            TripScreen(navController, tripId, vm)
        }
    }
}