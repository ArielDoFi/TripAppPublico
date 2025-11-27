package com.ariel.tripapp.ui.splash.ui

import androidx.lifecycle.ViewModel
import com.ariel.tripapp.ui.login.data.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    val sessionManager: SessionManager // Manager de la sesión del usuario.
) : ViewModel()