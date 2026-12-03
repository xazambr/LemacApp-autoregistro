package com.example.lemacapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAdicciones
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.model.RegistroDBT
import com.example.lemacapp.model.RegistroNeurodesarrollo
import com.example.lemacapp.repository.RegistroRepository
import com.example.lemacapp.ui.uistate.HistorialUiState
import com.example.lemacapp.util.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HistorialViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RegistroRepository
    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState.asStateFlow()

    init {
        val dao = AppDatabase.getInstance(application).registroDao()
        repository = RegistroRepository(dao)
        observarRegistros()
        sincronizarHistorial()
    }

    private fun observarRegistros() {
        val idUsuario = SessionManager.idUsuarioActual
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Aquí se reemplaza todosLosRegistros por obtenerRegistrosDeUsuario(idUsuario)
            repository.obtenerRegistrosDeUsuario(idUsuario).collect { listaRegistros ->
                _uiState.update {
                    it.copy(
                        registros = listaRegistros,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun sincronizarHistorial() {
        val idUsuario = SessionManager.idUsuarioActual
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.sincronizarDesdeServidor(idUsuario)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        mensajeExito = "Sincronizado con el servidor"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Sin conexión: mostrando datos locales"
                    )
                }
            }
        }
    }

    fun iniciarEdicion(registro: Registro) {
        viewModelScope.launch {
            when (registro.ambito) {
                "ANIMO" -> {
                    val detalle = repository.obtenerDetalleAnimo(registro.idRegistro)
                    _uiState.update { it.copy(registroEnEdicion = registro, detalleAnimo = detalle) }
                }
                "DBT" -> {
                    val detalle = repository.obtenerDetalleDBT(registro.idRegistro)
                    _uiState.update { it.copy(registroEnEdicion = registro, detalleDBT = detalle) }
                }
                "ADICCIONES" -> {
                    val detalle = repository.obtenerDetalleAdicciones(registro.idRegistro)
                    _uiState.update { it.copy(registroEnEdicion = registro, detalleAdicciones = detalle) }
                }
                "NEURODESARROLLO" -> {
                    val detalle = repository.obtenerDetalleNeuro(registro.idRegistro)
                    _uiState.update { it.copy(registroEnEdicion = registro, detalleNeuro = detalle) }
                }
            }
        }
    }

    fun cancelarEdicion() {
        _uiState.update {
            it.copy(
                registroEnEdicion = null,
                detalleAnimo = null,
                detalleDBT = null,
                detalleAdicciones = null,
                detalleNeuro = null
            )
        }
    }

    fun confirmarEdicionAnimo(animoEditado: RegistroAnimo) {
        val registro = _uiState.value.registroEnEdicion ?: return
        viewModelScope.launch {
            repository.guardarEdicionAnimo(registro, animoEditado)
            cancelarEdicion()
            _uiState.update { it.copy(mensajeExito = "Registro de Ánimo actualizado.") }
        }
    }

    fun confirmarEdicionDBT(dbtEditado: RegistroDBT) {
        val registro = _uiState.value.registroEnEdicion ?: return
        viewModelScope.launch {
            repository.guardarEdicionDBT(registro, dbtEditado)
            cancelarEdicion()
            _uiState.update { it.copy(mensajeExito = "Registro DBT actualizado.") }
        }
    }

    fun confirmarEdicionAdicciones(adiccionesEditado: RegistroAdicciones) {
        val registro = _uiState.value.registroEnEdicion ?: return
        viewModelScope.launch {
            repository.guardarEdicionAdicciones(registro, adiccionesEditado)
            cancelarEdicion()
            _uiState.update { it.copy(mensajeExito = "Registro de Adicciones actualizado.") }
        }
    }

    fun confirmarEdicionNeuro(neuroEditado: RegistroNeurodesarrollo) {
        val registro = _uiState.value.registroEnEdicion ?: return
        viewModelScope.launch {
            repository.guardarEdicionNeuro(registro, neuroEditado)
            cancelarEdicion()
            _uiState.update { it.copy(mensajeExito = "Registro de Neurodesarrollo actualizado.") }
        }
    }

    fun eliminarRegistro(idRegistro: Long) {
        viewModelScope.launch {
            repository.eliminarRegistro(idRegistro)
            _uiState.update {
                it.copy(mensajeExito = "Registro eliminado con éxito.")
            }
        }
    }

    fun seleccionarFiltro(ambito: String) {
        _uiState.update { it.copy(filtroAmbito = ambito) }
    }

    fun limpiarMensajeExito() {
        _uiState.update { it.copy(mensajeExito = null) }
    }

    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }

    companion object {
        fun Factory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(HistorialViewModel::class.java)) {
                    return HistorialViewModel(application) as T
                }
                throw IllegalArgumentException("Clase ViewModel desconocida")
            }
        }
    }
}