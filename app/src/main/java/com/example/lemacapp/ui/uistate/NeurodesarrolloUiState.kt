package com.example.lemacapp.ui.uistate

data class NeurodesarrolloUiState (

        val tituloTarea: String = "",
        val descripcion: String = "",
        val nivelEnfoque: Int = 3,
        val isGuardando: Boolean = false,
        val mensajeExito: String? = null,
        val error: String? = null
    )
