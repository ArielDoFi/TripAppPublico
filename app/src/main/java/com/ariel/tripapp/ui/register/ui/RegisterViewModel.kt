package com.ariel.tripapp.ui.register.ui

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ariel.tripapp.data.entities.User
import com.ariel.tripapp.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(private val userRepository: UserRepository) : ViewModel() {

    private val _username = MutableLiveData("") // Nombre de usuario.
    val username: LiveData<String> = _username

    private val _email = MutableLiveData("") // Email del usuario.
    val email: LiveData<String> = _email

    private val _password = MutableLiveData("") // Contraseña del usuario.
    val password: LiveData<String> = _password

    private val _registerEnabled = MutableLiveData(false) // Indica si el botón de registro está habilitado.
    val registerEnabled: LiveData<Boolean> = _registerEnabled

    private val _isLoading = MutableLiveData(false) // Indica si la operación de registro está en curso.
    val isLoading: LiveData<Boolean> = _isLoading

    // Actualiza los valores de nombre de usuario, email y contraseña, y habilita el botón de registro si son válidos.
    fun onRegisterChanged(username: String, email: String, password: String) {
        _username.value = username
        _email.value = email
        _password.value = password
        _registerEnabled.value =
            username.isNotBlank() && email.isNotBlank() && password.isNotBlank()
    }

    // Valida el formato del email.
    private fun isValidEmail(email: String): Boolean =
        Patterns.EMAIL_ADDRESS.matcher(email).matches()

    // Valida la longitud de la contraseña.
    private fun isValidPassword(password: String): Boolean = password.length > 6

    // Realiza el proceso de registro del usuario.
    fun onRegisterSelected(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val usernameValue = _username.value ?: ""
        val emailValue = _email.value ?: ""
        val passwordValue = _password.value ?: ""

        // Verifica si algún campo está vacío.
        if (usernameValue.isBlank() || emailValue.isBlank() || passwordValue.isBlank()) {
            onError("Todos los campos son obligatorios")
            return
        }

        // Valida el formato del email.
        if (!isValidEmail(emailValue)) {
            onError("El formato del correo no es válido")
            return
        }

        // Valida la longitud de la contraseña.
        if (!isValidPassword(passwordValue)) {
            onError("La contraseña debe tener al menos 7 caracteres")
            return
        }

        _isLoading.value = true // Marca el inicio de la carga.
        viewModelScope.launch {
            // Verifica si el usuario ya existe por su email.
            val existingUser = userRepository.getUserByEmail(emailValue)
            if (existingUser != null) {
                _isLoading.value = false
                onError("El usuario ya existe")
            } else {
                // Si el usuario no existe, hash de la contraseña y creación del nuevo usuario.
                val hashedPassword = BCrypt.hashpw(passwordValue, BCrypt.gensalt())
                val newUser =
                    User(username = usernameValue, email = emailValue, password = hashedPassword)
                userRepository.insertUser(newUser) // Inserta el nuevo usuario en la base de datos.
                _isLoading.value = false
                onSuccess() // Llama al callback de éxito.
            }
        }
    }
}