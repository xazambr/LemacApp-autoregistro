package com.example.lemacapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.lemacapp.model.uistate.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun initUser(userName: String) {
        val dateFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES"))
        val currentDate = dateFormat.format(Date()).replaceFirstChar { it.uppercase() }

        _uiState.value = HomeUiState(
            userName = userName,
            formattedDate = currentDate
        )
    }
}