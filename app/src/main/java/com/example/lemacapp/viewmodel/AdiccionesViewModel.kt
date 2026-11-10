package com.example.lemacapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAdicciones
import com.example.lemacapp.repository.RegistroRepository
import com.example.lemacapp.ui.uistate.AdiccionesUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdiccionesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RegistroRepository
    private val _uiState = MutableStateFlow(AdiccionesUiState())
    val uiState: StateFlow<AdiccionesUiState> = _uiState.asStateFlow()

    init {
        val dao = AppDatabase.getInstance(application).registroDao()
        repository = RegistroRepository(dao)
    }

    fun onCravingCambiado(nuevoNivel: Int) {
        _uiState.update { it.copy(nivelCraving = nuevoNivel) }
    }

    fun onDesencadenanteCambiado(nuevoTexto: String) {
        _uiState.update { it.copy(desencadenante = nuevoTexto) }
    }

    fun onAccionProtectoraCambiada(nuevoTexto: String) {
        _uiState.update { it.copy(accionProtectora = nuevoTexto) }
    }

    fun onNotaCambiada(nuevaNota: String) {
        _uiState.update { it.copy(notaOpcional = nuevaNota) }
    }

    fun descartarAlertaCritica() {
        _uiState.update { it.copy(mostrarAlertaCritica = false) }
    }

    fun guardarRegistro() {
        if (_uiState.value.desencadenante.isBlank() || _uiState.value.accionProtectora.isBlank()) {
            _uiState.update { it.copy(error = "Por favor completa el desencadenante y la acción protectora.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isGuardando = true, error = null) }

            val estadoActual = _uiState.value

            // Criterio de contraparte 3.3: Craving = 4 es Severa/Crítica
            val esCritico = estadoActual.nivelCraving >= 4

            val registroBase = Registro(
                ambito = "ADICCIONES",
                tipoActividad = "Impulso/Craving Nivel ${estadoActual.nivelCraving}/4"
            )

            val registroAdicciones = RegistroAdicciones(
                idRegistro = System.currentTimeMillis(),
                nivelCraving = estadoActual.nivelCraving,
                desencadenante = estadoActual.desencadenante.trim(),
                accionProtectora = estadoActual.accionProtectora.trim(),
                notaOpcional = estadoActual.notaOpcional.ifBlank { null }
            )

            repository.guardarRegistroAdicciones(registroBase, registroAdicciones)

            _uiState.update {
                it.copy(
                    isGuardando = false,
                    mostrarAlertaCritica = esCritico,
                    mensajeExito = if (!esCritico) "Registro de impulso guardado correctamente." else null,
                    desencadenante = "",
                    accionProtectora = "",
                    notaOpcional = "",
                    nivelCraving = 0
                )
            }
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensajeExito = null, error = null) }
    }

    companion object {
        fun Factory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AdiccionesViewModel::class.java)) {
                    return AdiccionesViewModel(application) as T
                }
                throw IllegalArgumentException("Clase ViewModel desconocida")
            }
        }
    }
}