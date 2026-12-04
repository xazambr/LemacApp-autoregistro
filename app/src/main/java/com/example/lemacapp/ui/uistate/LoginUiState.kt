package com.example.lemacapp.ui.uistate

import com.example.lemacapp.model.Usuario

data class LoginUiState(
    val alias: String = "",
    val password: String ="",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val userLoggedIn: Usuario? = null,
    val errorMessage: String? = null,
    val consentimientoAceptado: Boolean= false,
    val mostrarDialogoConsentimiento: Boolean= false
)