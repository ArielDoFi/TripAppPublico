package com.ariel.tripapp.ui.login.ui

import android.util.Patterns
import androidx.lifecycle.*
import com.ariel.tripapp.data.repository.UserRepository
import com.ariel.tripapp.ui.login.data.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _email = MutableLiveData<String>() // Email del usuario.
    val email: LiveData<String> = _email

    private val _password = MutableLiveData<String>() // Contraseña del usuario.
    val password: LiveData<String> = _password

    private val _loginEnabled = MutableLiveData(false) // Indica si el botón de login está habilitado.
    val loginEnabled: LiveData<Boolean> = _loginEnabled

    private val _isLoading = MutableLiveData(false) // Indica si la operación de login está en curso.
    val isLoading: LiveData<Boolean> = _isLoading

    // Actualiza los valores de email y contraseña, y habilita el botón de login si son válidos.
    fun onLoginChanged(email: String, password: String) {
        _email.value = email
        _password.value = password
        _loginEnabled.value =
            Patterns.EMAIL_ADDRESS.matcher(email).matches() && // Valida el formato del email.
                    password.length > 6 // Requiere una contraseña de más de 6 caracteres.
    }

    // Intenta iniciar sesión con las credenciales proporcionadas.
    fun onLoginSelected(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val userEmailValue = _email.value ?: ""
        val userPasswordValue = _password.value ?: ""
        _isLoading.value = true // Marca el inicio de la carga.

        viewModelScope.launch {
            try {
                val user = userRepository.getUserByEmail(userEmailValue)
                if (user != null && BCrypt.checkpw(userPasswordValue, user.password)) {
                    // Si el usuario existe y la contraseña coincide, guarda la sesión.
                    sessionManager.saveSession(user.userId, user.username)
                    onSuccess() // Llama al callback de éxito.
                } else {
                    onError("Credenciales inválidas") // Llama al callback de error con un mensaje.
                }
            } catch (e: Exception) {
                onError("Error de autenticación: ${e.message}") // Llama al callback de error con el mensaje de la excepción.
            } finally {
                _isLoading.value = false // Marca el fin de la carga, independientemente del resultado.
            }
        }
    }
}