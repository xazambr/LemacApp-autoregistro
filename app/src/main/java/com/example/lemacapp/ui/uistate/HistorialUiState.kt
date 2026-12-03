package com.example.lemacapp.ui.uistate

import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAdicciones
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.model.RegistroDBT
import com.example.lemacapp.model.RegistroNeurodesarrollo

data class HistorialUiState(
    val filtroAmbito: String = "TODOS", // "TODOS", "NEURODESARROLLO", "DBT", "ANIMO", "ADICCIONES"
    val registros: List<Registro> = emptyList(),
    val isLoading: Boolean = false,
    val mensajeExito: String? = null,
    val error: String? = null,
    // Estado para edición detallada
    val registroEnEdicion: Registro? = null,
    val detalleAnimo: RegistroAnimo? = null,
    val detalleDBT: RegistroDBT? = null,
    val detalleAdicciones: RegistroAdicciones? = null,
    val detalleNeuro: RegistroNeurodesarrollo? = null
)