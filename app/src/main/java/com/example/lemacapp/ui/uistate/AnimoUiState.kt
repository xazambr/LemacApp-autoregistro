package com.example.lemacapp.ui.uistate

data class AnimoUiState(
    val categoriaSeleccionada: String = "Neutral",
    val nivelIntensidad: Int = 3, // Escala de 1 a 5
    val contexto: String = "",
    val notaOpcional: String = "",
    val isGuardando: Boolean = false,
    val mensajeExito: String? = null,
    val error: String? = null,
)