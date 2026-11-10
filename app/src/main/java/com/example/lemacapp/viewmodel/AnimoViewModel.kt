package com.example.lemacapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.repository.RegistroRepository
import com.example.lemacapp.ui.uistate.AnimoUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AnimoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RegistroRepository
    private val _uiState = MutableStateFlow(AnimoUiState())
    val uiState: StateFlow<AnimoUiState> = _uiState.asStateFlow()

    init {
        val dao = AppDatabase.getInstance(application).registroDao()
        repository = RegistroRepository(dao)
    }

    fun onDepresionCambiada(nivel: Int) {
        _uiState.update { it.copy(nivelDepresion = nivel) }
    }

    fun onElevacionCambiada(nivel: Int) {
        _uiState.update { it.copy(nivelElevacion = nivel) }
    }

    fun onHorasSuenoCambiadas(horas: String) {
        _uiState.update { it.copy(horasSueno = horas) }
    }

    fun onContextoCambiado(nuevoContexto: String) {
        _uiState.update { it.copy(contexto = nuevoContexto) }
    }

    fun onNotaCambiada(nuevaNota: String) {
        _uiState.update { it.copy(notaOpcional = nuevaNota) }
    }

    fun descartarAlertaCritica() {
        _uiState.update { it.copy(mostrarAlertaCritica = false) }
    }

    fun guardarRegistro() {
        viewModelScope.launch {
            val suenoFloat = _uiState.value.horasSueno.toFloatOrNull() ?: 8f
            val depresion = _uiState.value.nivelDepresion
            val elevacion = _uiState.value.nivelElevacion

            // Evaluar criterios de alerta según respuesta 3.3 de la contraparte
            val esCritico = depresion >= 4 || elevacion >= 4 || suenoFloat < 3f

            _uiState.update { it.copy(isGuardando = true, error = null) }

            val registroBase = Registro(
                ambito = "ANIMO",
                tipoActividad = "CHECK_IN_ANIMO"
            )

            val registroAnimo = RegistroAnimo(
                idRegistro = System.currentTimeMillis(),
                nivelDepresion = depresion,
                nivelElevacion = elevacion,
                horasSueno = suenoFloat,
                contexto = _uiState.value.contexto,
                notaOpcional = _uiState.value.notaOpcional.ifBlank { null }
            )

            repository.guardarRegistroAnimo(registroBase, registroAnimo)

            _uiState.update {
                it.copy(
                    isGuardando = false,
                    mostrarAlertaCritica = esCritico,
                    mensajeExito = if (!esCritico) "¡Registro de ánimo guardado con éxito!" else null,
                    contexto = "",
                    notaOpcional = "",
                    nivelDepresion = 0,
                    nivelElevacion = 0
                )
            }
        }
    }

    fun limpiarMensajeExito() {
        _uiState.update { it.copy(mensajeExito = null) }
    }

    companion object {
        fun Factory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AnimoViewModel::class.java)) {
                    return AnimoViewModel(application) as T
                }
                throw IllegalArgumentException("Clase ViewModel desconocida")
            }
        }
    }
}