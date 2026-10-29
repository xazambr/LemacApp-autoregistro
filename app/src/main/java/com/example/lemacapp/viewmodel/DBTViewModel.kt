package com.example.lemacapp.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroDBT
import com.example.lemacapp.model.uistate.DBTUiState
import com.example.lemacapp.repository.RegistroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class DBTViewModel(
    private val repository: RegistroRepository
) : ViewModel(){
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

    fun guardarRegistro() {
        val currentState = _uiState.value

        if (currentState.habilidadPracticada.isBlank()) {
            _uiState.update { it.copy(mensajeError = "Por favor ingresa la habilidad practicada") }
            return
        }

        viewModelScope.launch {
            val registroBase = Registro(
                ambito = "DBT",
                tipoActividad = "Registro Habilidad DBT"
            )

            val registroDBT = RegistroDBT(
                idRegistro = 0,
                habilidadPracticada = currentState.habilidadPracticada,
                situacionEmocionAsociada = currentState.situacionEmocionAsociada,
                nivelIntensidadEmocional = currentState.nivelIntensidadEmocional.toInt(),
                utilidadPercibida = currentState.utilidadPercibida
            )

            repository.guardarRegistroDBT(registroBase, registroDBT)

            _uiState.update { it.copy(guardadoExitoso = true, mensajeError = null) }
        }
    }

    fun resetEstado() {
        _uiState.value = DBTUiState()
    }
}