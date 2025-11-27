@file:OptIn(ExperimentalMaterial3Api::class)

package com.ariel.tripapp.ui.register.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ariel.tripapp.R
import com.ariel.tripapp.ui.login.ui.EmailField
import com.ariel.tripapp.ui.login.ui.PasswordField
import com.ariel.tripapp.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.platform.LocalContext

@Composable
fun RegisterScreen(viewModel: RegisterViewModel = hiltViewModel(), navController: NavController) {
    // Define el tema de Material para la pantalla de registro.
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
        Box(modifier = Modifier.fillMaxSize().background(DarkBackground).padding(16.dp)) {
            RegisterForm(Modifier.align(Alignment.Center), viewModel, onNavigateToLogin = {
                navController.navigate("login") // Navega a la pantalla de login.
            })
        }
    }
}

@Composable
fun RegisterForm(
    modifier: Modifier,
    viewModel: RegisterViewModel,
    onNavigateToLogin: () -> Unit
) {
    // Observa el estado del nombre de usuario.
    val username by viewModel.username.observeAsState("")
    // Observa el estado del email.
    val email by viewModel.email.observeAsState("")
    // Observa el estado de la contraseña.
    val password by viewModel.password.observeAsState("")
    // Observa si el botón de registro está habilitado.
    val registerEnabled by viewModel.registerEnabled.observeAsState(false)
    // Observa si la pantalla está en estado de carga.
    val isLoading by viewModel.isLoading.observeAsState(false)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Muestra un indicador de carga si isLoading es true.
    if (isLoading) {
        Box(Modifier.fillMaxSize()) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
    } else {
        LazyColumn(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                HeaderImage(modifier = Modifier) // Imagen de cabecera.
            }
            item { Spacer(modifier = Modifier.padding(16.dp)) }
            item {
                UsernameField(username) { viewModel.onRegisterChanged(it, email, password) } // Campo para el nombre de usuario.
            }
            item { Spacer(modifier = Modifier.padding(16.dp)) }
            item {
                EmailField(email) { viewModel.onRegisterChanged(username, it, password) } // Campo para el email.
            }
            item { Spacer(modifier = Modifier.padding(16.dp)) }
            item {
                PasswordField(password) { viewModel.onRegisterChanged(username, email, it) } // Campo para la contraseña.
            }
            item { Spacer(modifier = Modifier.padding(10.dp)) }
            item {
                AlreadyHaveAccount(Modifier, onNavigateToLogin) // Texto para navegar a la pantalla de login.
            }
            item { Spacer(modifier = Modifier.padding(16.dp)) }
            item {
                RegisterButton(registerEnabled) {
                    // Lanza la corrutina para realizar el registro al hacer clic.
                    coroutineScope.launch {
                        viewModel.onRegisterSelected(
                            onSuccess = onNavigateToLogin,
                            onError = { errorMessage ->
                                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show() // Muestra un mensaje de error.
                            })
                    }
                }
            }
        }
    }
}

@Composable
fun RegisterButton(registerEnabled: Boolean, onRegisterSelected: () -> Unit) {
    // Botón para registrar la cuenta.
    Button(
        onClick = { onRegisterSelected() },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Secondary,
            disabledContainerColor = Primary // Color si el botón está deshabilitado.
        ),
        enabled = registerEnabled // Habilita el botón si registerEnabled es true.
    ) {
        Text(text = "Registrarse", color = TextPrimary)
    }
}

@Composable
fun AlreadyHaveAccount(modifier: Modifier, onNavigateToLogin: () -> Unit) {
    // Texto clickable para navegar a la pantalla de login.
    Text(
        "¿Ya tienes cuenta? Inicia sesión",
        modifier = modifier.clickable { onNavigateToLogin() },
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = TextSecondary
    )
}

@Composable
fun UsernameField(username: String, onTextFieldChanged: (String) -> Unit) {
    // Campo de texto para el nombre de usuario.
    TextField(
        value = username,
        onValueChange = { onTextFieldChanged(it) },
        placeholder = { Text(text = "Nombre de usuario", color = TextSecondary) },
        modifier = Modifier.fillMaxWidth()
            .border(1.dp, Primary, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp)),
        singleLine = true,
        maxLines = 1,
        textStyle = LocalTextStyle.current.copy(color = TextSecondary),
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Usuario",
                tint = Primary
            )
        },
        colors = TextFieldDefaults.textFieldColors(
            containerColor = DarkSurface,
            focusedIndicatorColor = Primary,
            unfocusedIndicatorColor = Secondary,
            cursorColor = TextPrimary
        )
    )
}

@Composable
fun HeaderImage(modifier: Modifier = Modifier) {
    // Imagen de cabecera de la pantalla de registro.
    Image(
        painter = painterResource(R.drawable.register),
        contentDescription = "Header",
        modifier = modifier
            .size(100.dp)
            .clip(RoundedCornerShape(16.dp)) // Redondea las esquinas de la imagen.
    )
}