package com.ariel.tripapp.ui.splash.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ariel.tripapp.navigation.AppScreens
import com.ariel.tripapp.ui.theme.DarkBackground
import com.ariel.tripapp.ui.theme.DarkSurface
import com.ariel.tripapp.ui.theme.Primary
import com.ariel.tripapp.ui.theme.Secondary
import com.ariel.tripapp.ui.theme.TextPrimary
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: SplashViewModel = hiltViewModel()
) {
    // Efecto lanzado una sola vez al iniciar el composable.
    LaunchedEffect(Unit) {
        // Obtiene el ID del usuario de la sesión actual.
        val userId = viewModel.sessionManager.userIdFlow.first()
        // Navega a la pantalla principal si el usuario está logueado, sino a la pantalla de login.
        if (userId != null) {
            navController.navigate(AppScreens.Home.route) {
                popUpTo("splash") { inclusive = true } // Limpia la pantalla de splash de la pila.
            }
        } else {
            navController.navigate(AppScreens.Welcome.route) {
                popUpTo("splash") { inclusive = true } // Limpia la pantalla de splash de la pila.
            }
        }
    }

    // Define el tema de Material para la pantalla de splash.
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
                .background(MaterialTheme.colorScheme.background), // Fondo de la pantalla.
            contentAlignment = Alignment.Center // Centra el contenido.
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary // Color del indicador de carga.
            )
        }
    }
}