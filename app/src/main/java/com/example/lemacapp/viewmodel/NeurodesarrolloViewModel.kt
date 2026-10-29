package com.example.lemacapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroNeurodesarrollo
import com.example.lemacapp.model.uistate.NeurodesarrolloUiState
import com.example.lemacapp.repository.RegistroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NeurodesarrolloViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: RegistroRepository
    private val _uiState = MutableStateFlow(NeurodesarrolloUiState())
    val uiState: StateFlow<NeurodesarrolloUiState> = _uiState.asStateFlow()

    init {
        val dao = AppDatabase.getInstance(application).registroDao()
        repository = RegistroRepository(dao)
    }

    fun onTituloCambiado(nuevoTexto: String) {
        _uiState.update { it.copy(tituloTarea = nuevoTexto) }
    }

    fun onDescripcionCambiada(nuevoTexto: String) {
        _uiState.update { it.copy(descripcion = nuevoTexto) }
    }

    fun onNivelEnfoqueCambiado(nuevoNivel: Int) {
        _uiState.update { it.copy(nivelEnfoque = nuevoNivel) }
    }

    fun guardarRegistro() {
        if (_uiState.value.tituloTarea.isBlank()) {
            _uiState.update { it.copy(error = "Por favor ingresa un título para la rutina o tarea.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isGuardando = true, error = null) }

            val estadoActual = _uiState.value

            val registroBase = Registro(
                ambito = "NEURODESARROLLO",
                tipoActividad = "Rutina: ${estadoActual.tituloTarea.trim()}"
            )

            val registroNeurodesarrollo = RegistroNeurodesarrollo(
                idRegistro = 0L,
                rutinaTarea = estadoActual.tituloTarea.ifBlank { "Sin rutina" },
                contexto = "General", // O la variable que tengas en el UiState para contexto
                situacionSobrecarga = estadoActual.descripcion.ifBlank { null },
                estrategiaUtilizada = "Enfoque nivel: ${estadoActual.nivelEnfoque}",
                resultadoPercibido = "Completado"
            )

            repository.guardarRegistroNeurodesarrollo(registroBase, registroNeurodesarrollo)

            _uiState.update {
                it.copy(
                    isGuardando = false,
                    mensajeExito = "Rutina/Tarea registrada correctamente.",
                    tituloTarea = "",
                    descripcion = "",
                    nivelEnfoque = 3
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
                if (modelClass.isAssignableFrom(NeurodesarrolloViewModel::class.java)) {
                    return NeurodesarrolloViewModel(application) as T
                }
                throw IllegalArgumentException("Clase ViewModel desconocida")
            }
        }
    }
}
