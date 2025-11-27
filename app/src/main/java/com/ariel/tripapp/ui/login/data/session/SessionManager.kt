package com.ariel.tripapp.ui.login.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "session_prefs") // DataStore para guardar las preferencias de sesión.

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_USER_ID = intPreferencesKey("user_id") // Clave para el ID del usuario.
        private val KEY_USER_NAME = stringPreferencesKey("user_name") // Clave para el nombre del usuario.
    }

    // Flujo que emite el ID del usuario almacenado (puede ser nulo si no hay sesión).
    val userIdFlow: Flow<Int?> = context.dataStore.data
        .map { prefs -> prefs[KEY_USER_ID] }

    // Flujo que emite el nombre del usuario almacenado (puede ser nulo si no hay sesión).
    val userNameFlow: Flow<String?> = context.dataStore.data
        .map { prefs -> prefs[KEY_USER_NAME] }

    // Guarda la información de la sesión del usuario (ID y nombre).
    suspend fun saveSession(userId: Int, userName: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USER_NAME] = userName
        }
    }

    // Limpia la información de la sesión del usuario (cierre de sesión).
    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USER_NAME)
        }
    }
}