package com.example.lemacapp.ui.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.lemacapp.util.VibrationHelper
import com.example.lemacapp.viewmodel.DBTViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun DBTScreen(
    viewModel: DBTViewModel,
    onVolver: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.guardadoExitoso) {
        if (uiState.guardadoExitoso) {
            viewModel.resetEstado()
            VibrationHelper.ejecutarVibracionExito(context)
            onVolver()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro de Habilidades DBT") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.habilidadPracticada,
                onValueChange = { viewModel.onHabilidadChanged(it) },
                label = { Text("Habilidad Practicada") },
                placeholder = { Text("Ej: Mente Sabia, TIPP, Stop") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.situacionEmocionAsociada,
                onValueChange = { viewModel.onSituacionChanged(it) },
                label = { Text("Situación o Emoción Asociada") },
                placeholder = { Text("Describe el desencadenante o emoción") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Intensidad Emocional: ${uiState.nivelIntensidadEmocional.toInt()}/10",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = uiState.nivelIntensidadEmocional,
                        onValueChange = { viewModel.onIntensidadChanged(it) },
                        valueRange = 1f..10f,
                        steps = 8
                    )
                }
            }

            OutlinedTextField(
                value = uiState.utilidadPercibida,
                onValueChange = { viewModel.onUtilidadChanged(it) },
                label = { Text("Utilidad Percibida / Notas") },
                placeholder = { Text("¿Qué tan útil fue la habilidad?") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            uiState.mensajeError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.guardarRegistro() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Registro DBT")
            }
        }
    }
}