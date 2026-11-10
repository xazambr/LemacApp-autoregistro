package com.example.lemacapp.ui.uistate

data class AnimoUiState(
    val nivelDepresion: Int = 0, // 0 a 4
    val nivelElevacion: Int = 0, // 0 a 4
    val horasSueno: String = "8",
    val contexto: String = "",
    val notaOpcional: String = "",
    val isGuardando: Boolean = false,
    val mostrarAlertaCritica: Boolean = false,
    val mensajeExito: String? = null,
    val error: String? = null
)