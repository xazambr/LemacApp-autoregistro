package com.example.lemacapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.model.Registro
import com.example.lemacapp.ui.uistate.HistorialUiState
import com.example.lemacapp.repository.RegistroRepository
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
        sincronizarHistorial() // Intenta traer cambios remotos al abrir historial
    }

    private fun observarRegistros() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            repository.todosLosRegistros.collect { listaRegistros ->
                _uiState.update {
                    it.copy(
                        registros = listaRegistros,
                        isLoading = false
                    )
                }
            }
        }
    }

    // READ remoto (Retrofit GET)
    fun sincronizarHistorial() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.sincronizarDesdeServidor()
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

    // UPDATE (Room + Retrofit PUT con marca "editado")
    fun actualizarRegistro(registro: Registro) {
        viewModelScope.launch {
            repository.editarRegistro(registro)
            _uiState.update {
                it.copy(mensajeExito = "Registro actualizado y marcado como editado.")
            }
        }
    }

    // DELETE lógico (Room + Retrofit PATCH)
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