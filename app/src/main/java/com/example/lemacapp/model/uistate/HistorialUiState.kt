package com.example.lemacapp.model.uistate

import com.example.lemacapp.model.Registro

data class HistorialUiState(
    val filtroAmbito: String = "TODOS", // "TODOS", "NEURODESARROLLO", "DBT", "ANIMO", "ADICCIONES"
    val registros: List<Registro> = emptyList(),
    val isLoading: Boolean = false,
    val mensajeExito: String? = null,
    val error: String? = null
)