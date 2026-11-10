package com.example.lemacapp.ui.uistate


data class DBTUiState(
    val habilidadPracticada: String = "",
    val situacionEmocionAsociada: String = "",
    val nivelIntensidadEmocional: Float = 5f, // Escala de 1 a 10 (ideal para Slider)
    val utilidadPercibida: String = "",
    val guardadoExitoso: Boolean = false,
    val mensajeError: String? = null,
    val mostrarAlertaCritica: Boolean = false,
    val idRegistro: Long= 0L
)