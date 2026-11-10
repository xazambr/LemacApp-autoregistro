package com.example.lemacapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroDBT
import com.example.lemacapp.repository.RegistroRepository
import com.example.lemacapp.ui.uistate.DBTUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DBTViewModel(
    private val repository: RegistroRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DBTUiState())
    val uiState: StateFlow<DBTUiState> = _uiState.asStateFlow()

    fun onHabilidadChanged(nuevaHabilidad: String) {
        _uiState.update { it.copy(habilidadPracticada = nuevaHabilidad) }
    }

    fun onSituacionChanged(nuevaSituacion: String) {
        _uiState.update { it.copy(situacionEmocionAsociada = nuevaSituacion) }
    }

    fun onIntensidadChanged(nuevaIntensidad: Float) {
        _uiState.update { it.copy(nivelIntensidadEmocional = nuevaIntensidad) }
    }

    fun onUtilidadChanged(nuevaUtilidad: String) {
        _uiState.update { it.copy(utilidadPercibida = nuevaUtilidad) }
    }

    fun descartarAlertaCritica() {
        _uiState.update { it.copy(mostrarAlertaCritica = false) }
    }

    fun guardarRegistro() {
        val currentState = _uiState.value

        if (currentState.habilidadPracticada.isBlank()) {
            _uiState.update { it.copy(mensajeError = "Por favor ingresa la habilidad practicada") }
            return
        }

        viewModelScope.launch {
            val intensidadInt = currentState.nivelIntensidadEmocional.toInt()
            // Criterio de contraparte 3.3: Intensidad emocional = 4 es Severa/Crítica
            val esCritico = intensidadInt >= 4

            val registroBase = Registro(
                ambito = "DBT",
                tipoActividad = "Registro Habilidad DBT"
            )

            val registroDBT = RegistroDBT(
                idRegistro = System.currentTimeMillis(),
                habilidadPracticada = currentState.habilidadPracticada,
                situacionEmocionAsociada = currentState.situacionEmocionAsociada,
                nivelIntensidadEmocional = intensidadInt,
                utilidadPercibida = currentState.utilidadPercibida
            )

            repository.guardarRegistroDBT(registroBase, registroDBT)

            _uiState.update {
                it.copy(
                    guardadoExitoso = !esCritico,
                    mostrarAlertaCritica = esCritico,
                    mensajeError = null
                )
            }
        }
    }

    fun resetEstado() {
        _uiState.value = DBTUiState()
    }
}