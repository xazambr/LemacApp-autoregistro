package com.example.lemacapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.repository.RegistroRepository
import com.example.lemacapp.ui.checkin.CheckInPaso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RegistroHoyUiState(
    val pasoActual: CheckInPaso = CheckInPaso.ANIMO,
    val animoCompletado: Boolean = false,
    val dbtCompletado: Boolean = false,
    val adiccionesCompletado: Boolean = false,
    val neuroCompletado: Boolean = false
)

class RegistroHoyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RegistroRepository
    private val _uiState = MutableStateFlow(RegistroHoyUiState())
    val uiState: StateFlow<RegistroHoyUiState> = _uiState.asStateFlow()

    init {
        val dao = AppDatabase.getInstance(application).registroDao()
        repository = RegistroRepository(dao)
    }

    fun avanzarSiguientePaso(pasoOmitido: Boolean = false) {
        val siguientePaso = when (_uiState.value.pasoActual) {
            CheckInPaso.ANIMO -> {
                _uiState.update { it.copy(animoCompletado = !pasoOmitido) }
                CheckInPaso.DBT
            }
            CheckInPaso.DBT -> {
                _uiState.update { it.copy(dbtCompletado = !pasoOmitido) }
                CheckInPaso.ADICCIONES
            }
            CheckInPaso.ADICCIONES -> {
                _uiState.update { it.copy(adiccionesCompletado = !pasoOmitido) }
                CheckInPaso.NEURODESARROLLO
            }
            CheckInPaso.NEURODESARROLLO -> {
                _uiState.update { it.copy(neuroCompletado = !pasoOmitido) }
                CheckInPaso.RESUMEN
            }
            CheckInPaso.RESUMEN -> CheckInPaso.RESUMEN
        }

        _uiState.update { it.copy(pasoActual = siguientePaso) }
    }

    fun reiniciarFlujo() {
        _uiState.value = RegistroHoyUiState()
    }
}