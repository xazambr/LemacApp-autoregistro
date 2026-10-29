package com.example.lemacapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.model.uistate.AnimoUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AnimoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AnimoUiState())
    val uiState: StateFlow<AnimoUiState> = _uiState.asStateFlow()

    fun onCategoriaCambiada(categoria: String, nivel: Int) {
        _uiState.update {
            it.copy(
                categoriaSeleccionada = categoria,
                nivelIntensidad = nivel
            )
        }
    }

    fun onContextoCambiado(nuevoContexto: String) {
        _uiState.update { it.copy(contexto = nuevoContexto) }
    }

    fun onNotaCambiada(nuevaNota: String) {
        _uiState.update { it.copy(notaOpcional = nuevaNota) }
    }

    fun guardarRegistro() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGuardando = true) }

            // 1. Crear el objeto Registro base para la relación
            val registroBase = Registro(
                idUsuario = "user_demo", // Ficticio según req. 3.2
                ambito = "ANIMO",
                tipoActividad = "CHECK_IN"
            )

            // Simulación de guardado en Room / Base de Datos local
            delay(500)

            // 2. Crear la entidad RegistroAnimo usando la ID vinculada
            val nuevoAnimo = RegistroAnimo(
                idRegistro = System.currentTimeMillis(), // En Room este ID proviene de la inserción de registroBase
                categoriaAnimo = _uiState.value.categoriaSeleccionada,
                nivelIntensidad = _uiState.value.nivelIntensidad,
                contexto = _uiState.value.contexto,
                notaOpcional = _uiState.value.notaOpcional.ifBlank { null }
            )

            val nuevoHistorial = listOf(nuevoAnimo) + _uiState.value.historial

            _uiState.update {
                it.copy(
                    isGuardando = false,
                    mensajeExito = "¡Registro de ánimo guardado con éxito!",
                    contexto = "",
                    notaOpcional = "",
                    historial = nuevoHistorial
                )
            }
        }
    }

    fun limpiarMensajeExito() {
        _uiState.update { it.copy(mensajeExito = null) }
    }
}