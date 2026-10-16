package com.example.lemacapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemacapp.model.uistate.LoginUiState
import com.example.lemacapp.model.Usuario
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onAliasChanged(newAlias: String) {
        _uiState.update { it.copy(alias = newAlias, errorMessage = null) }
    }

    fun login() {
        val currentAlias = _uiState.value.alias.trim()
        if (currentAlias.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Por favor ingresa un alias o usuario de prueba") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Simulación de respuesta de API/BD de prueba
            delay(1000)

            // Se crea o recupera la entidad User descrita en las entidades
            val mockUser = Usuario(
                idUsuario = UUID.randomUUID().toString(),
                alias = currentAlias,
                preferencias = "Tema Claro"
            )

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = true,
                    userLoggedIn = mockUser
                )
            }
        }
    }
}