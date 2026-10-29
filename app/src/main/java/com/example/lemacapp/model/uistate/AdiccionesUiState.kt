package com.example.lemacapp.model.uistate

data class AdiccionesUiState(
    val nivelCraving: Int = 5,
    val desencadenante: String = "",
    val accionProtectora: String = "",
    val notaOpcional: String = "",
    val isGuardando: Boolean = false,
    val mensajeExito: String? = null,
    val error: String? = null
)