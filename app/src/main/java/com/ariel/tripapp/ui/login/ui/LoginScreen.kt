@file:OptIn(ExperimentalMaterial3Api::class)

package com.ariel.tripapp.ui.login.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ariel.tripapp.R
import com.ariel.tripapp.navigation.AppScreens
import com.ariel.tripapp.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.livedata.observeAsState

@Composable
fun LoginScreen(viewModel: LoginViewModel = hiltViewModel(), navController: NavController) {
    // Define el tema de Material para la pantalla de login.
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
                .background(DarkBackground)
                .padding(16.dp)
        ) {
            LoginContent(Modifier.align(Alignment.Center), viewModel, navController) // Contenido principal del login.
        }
    }
}

@Composable
fun LoginContent(modifier: Modifier, viewModel: LoginViewModel, navController: NavController) {
    // Observa el estado del email.
    val email by viewModel.email.observeAsState("")
    // Observa el estado de la contraseña.
    val password by viewModel.password.observeAsState("")
    // Observa si el botón de login está habilitado.
    val loginEnabled by viewModel.loginEnabled.observeAsState(false)
    // Observa si la pantalla está en estado de carga.
    val isLoading by viewModel.isLoading.observeAsState(false)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Muestra un indicador de carga si isLoading es true.
    if (isLoading) {
        Box(Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                Modifier.align(Alignment.Center),
                color = Primary
            )
        }
    } else {
        Column(modifier = modifier) {
            HeaderImage(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .offset(y = (-20).dp) // Desplaza la imagen ligeramente hacia arriba.
            )
            Spacer(modifier = Modifier.height(16.dp))
            EmailField(email) { viewModel.onLoginChanged(it, password) } // Campo para introducir el email.
            Spacer(modifier = Modifier.height(16.dp))
            PasswordField(password) { viewModel.onLoginChanged(email, it) } // Campo para introducir la contraseña.
            Spacer(modifier = Modifier.height(22.dp))
            LoginButton(loginEnabled) {
                // Lanza la corrutina para realizar el login al hacer clic.
                coroutineScope.launch {
                    viewModel.onLoginSelected(
                        onSuccess = {
                            navController.navigate(AppScreens.Home.route) // Navega a la pantalla Home en caso de éxito.
                        },
                        onError = { errorMessage ->
                            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show() // Muestra un mensaje de error.
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            CrearCuenta(Modifier.align(Alignment.CenterHorizontally), navController) // Texto para navegar a la pantalla de registro.
        }
    }
}

@Composable
fun LoginButton(loginEnable: Boolean, onLoginSelected: () -> Unit) {
    // Botón para iniciar sesión.
    Button(
        onClick = { onLoginSelected() },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Secondary,
            disabledContainerColor = Primary // Color si el botón está deshabilitado.
        ),
        enabled = loginEnable // Habilita el botón si loginEnable es true.
    ) {
        Text(
            "Log-In",
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CrearCuenta(modifier: Modifier, navController: NavController) {
    // Texto clickable para navegar a la pantalla de registro.
    Text(
        "¿No tienes una cuenta?",
        modifier = modifier.clickable {
            navController.navigate(AppScreens.Register.route)
        },
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = TextSecondary
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordField(password: String, onTextFieldChanged: (String) -> Unit) {
    // Campo de texto para la contraseña con opción de mostrar/ocultar.
    var passwordVisible by remember { mutableStateOf(false) }

    TextField(
        value = password,
        onValueChange = onTextFieldChanged,
        placeholder = { Text(text = "Contraseña", color = TextSecondary) },
        modifier = Modifier.fillMaxWidth()
            .border(1.dp, Primary, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp)),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), // Oculta la contraseña por defecto.
        textStyle = LocalTextStyle.current.copy(color = TextSecondary),
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Icono de contraseña",
                tint = Primary
            )
        },
        trailingIcon = {
            // Icono para mostrar/ocultar la contraseña.
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                    tint = Primary
                )
            }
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
fun EmailField(email: String, onTextFieldChanged: (String) -> Unit) {
    // Campo de texto para el email.
    TextField(
        value = email,
        onValueChange = onTextFieldChanged,
        placeholder = { Text(text = "Email", color = TextSecondary) },
        modifier = Modifier.fillMaxWidth()
            .border(1.dp, Primary, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp)),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(color = TextSecondary),
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Email,
                contentDescription = "Icono de email",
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
fun HeaderImage(modifier: Modifier) {
    // Imagen de cabecera de la pantalla de login.
    Image(
        painter = painterResource(R.drawable.login),
        contentDescription = "Header",
        modifier = modifier
            .size(200.dp)
            .clip(RoundedCornerShape(16.dp)) // Redondea las esquinas de la imagen.
    )
}