package com.example.lemacapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.model.Usuario
import com.example.lemacapp.repository.RegistroRepository
import com.example.lemacapp.ui.uistate.LoginUiState
import com.example.lemacapp.util.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RegistroRepository
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        val dao = AppDatabase.getInstance(application).registroDao()
        repository = RegistroRepository(dao)
    }

    fun onAliasChanged(newAlias: String) {
        _uiState.update { it.copy(alias = newAlias, errorMessage = null) }
    }

    fun onPasswordChanged(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun onConsentimientoChange(aceptado: Boolean) {
        _uiState.update { it.copy(consentimientoAceptado = aceptado) }
    }

    fun toggleDialogoConsentimiento(mostrar: Boolean) {
        _uiState.update { it.copy(mostrarDialogoConsentimiento = mostrar) }
    }

    fun login() {
        val currentAlias = _uiState.value.alias.trim()
        val currentPassword = _uiState.value.password.trim()

        if (currentAlias.isEmpty() || currentPassword.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Por favor completa todos los campos") }
            return
        }

        fun onConsentimientoChange(aceptado: Boolean){
            _uiState.update { it.copy(consentimientoAceptado = aceptado) }
        }

        fun toggleDialogoConsentimiento(mostrar: Boolean){
            _uiState.update { it.copy(mostrarDialogoConsentimiento = mostrar) }
        }

        fun onLoginClick(onLoginSuccess: () -> Unit){
            if(!_uiState.value.consentimientoAceptado){
                return
            }
            onLoginSuccess()
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val usuarioValido = repository.autenticarUsuario(currentAlias, currentPassword)

            if (usuarioValido != null) {
                // Guarda el usuario en memoria para que los demás ViewModels usen su idUsuario
                SessionManager.iniciarSesion(usuarioValido)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = true,
                        userLoggedIn = usuarioValido
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Alias o contraseña incorrectos"
                    )
                }
            }
        }
    }

    // Regla 2.1: Si el usuario no tenía aceptado el consentimiento, lo acepta antes de pasar al Home
    fun aceptarConsentimiento(usuario: Usuario) {
        val usuarioConConsentimiento = usuario.copy(
            consentimientoAceptado = true,
            fechaConsentimiento = System.currentTimeMillis()
        )
        SessionManager.iniciarSesion(usuarioConConsentimiento)
        _uiState.update {
            it.copy(userLoggedIn = usuarioConConsentimiento)
        }
    }

    companion object {
        fun Factory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                    return LoginViewModel(application) as T
                }
                throw IllegalArgumentException("Clase ViewModel desconocida")
            }
        }
    }
}