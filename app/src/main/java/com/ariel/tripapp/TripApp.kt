package com.ariel.tripapp

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TripApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Inicializa Firebase cuando la aplicación se crea.
        FirebaseApp.initializeApp(this)
    }
}