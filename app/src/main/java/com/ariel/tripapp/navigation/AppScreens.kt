package com.ariel.tripapp.navigation

// Define las pantallas de la aplicación con sus rutas.
sealed class AppScreens(val route: String) {

    // Pantalla de Bienvenida
    object Welcome : AppScreens("welcome") // Added this line

    // Pantalla de inicio de sesión.
    object Login : AppScreens("login")

    // Pantalla de registro de usuario.
    object Register : AppScreens("register")

    // Pantalla principal de la aplicación.
    object Home : AppScreens("home")

    // Pantalla para crear un nuevo viaje.
    object NewTrip : AppScreens("newTrip")

    // Pantalla de detalles de un viaje específico.
    object Trip : AppScreens("trip/{tripId}") {
        // Crea la ruta para un viaje con su ID.
        fun createRoute(tripId: Int) = "trip/$tripId"
    }
}