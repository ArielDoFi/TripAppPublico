// com/ariel/tripapp/data/supabase/SupabaseClientProvider.kt
package com.ariel.tripapp.data.supabase

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage

object SupabaseClientProvider {

    private const val SUPABASE_URL = "[TU URL SUPABASE]" // URL de la instancia de Supabase.
    private const val SUPABASE_KEY = "[TU SUPABASE KEY]" // Clave anónima de Supabase.

    // Cliente Supabase singleton (se inicializa solo una vez).
    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            install(Auth)     // Instala el módulo de autenticación.
            install(Storage)  // Instala el módulo de almacenamiento.
        }
    }

    // Atajo para acceder al plugin de autenticación de Supabase.
    val auth get() = client.auth

    // Atajo para acceder al plugin de almacenamiento de Supabase.
    val storage get() = client.storage
}