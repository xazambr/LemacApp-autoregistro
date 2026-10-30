package com.example.lemacapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.model.uistate.AnimoUiState
import com.example.lemacapp.repository.RegistroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AnimoViewModel(application : Application) : AndroidViewModel(application) {

    private val repository: RegistroRepository
    private val _uiState = MutableStateFlow(AnimoUiState())
    val uiState: StateFlow<AnimoUiState> = _uiState.asStateFlow()

    init {
        val dao = AppDatabase.getInstance(application).registroDao()
        repository = RegistroRepository(dao)
    }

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
            _uiState.update { it.copy(isGuardando = true, error = null) }

            // 1. Asignar dinámicamente la categoría seleccionada al tipoActividad
            val registroBase = Registro(
                ambito = "ANIMO",
                tipoActividad = _uiState.value.categoriaSeleccionada.ifBlank { "CHECK_IN" }
            )

            // 2. Crear la entidad RegistroAnimo vinculada
            val registroAnimo = RegistroAnimo(
                idRegistro = System.currentTimeMillis(),
                categoriaAnimo = _uiState.value.categoriaSeleccionada,
                nivelIntensidad = _uiState.value.nivelIntensidad,
                contexto = _uiState.value.contexto,
                notaOpcional = _uiState.value.notaOpcional.ifBlank { null }
            )

            repository.guardarRegistroAnimo(registroBase, registroAnimo)

            _uiState.update {
                it.copy(
                    isGuardando = false,
                    mensajeExito = "¡Registro de ánimo guardado con éxito!",
                    contexto = "",
                    notaOpcional = "",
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