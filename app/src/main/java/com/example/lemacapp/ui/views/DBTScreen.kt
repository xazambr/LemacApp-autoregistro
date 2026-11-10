package com.example.lemacapp.ui.views

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lemacapp.util.VibrationHelper
import com.example.lemacapp.viewmodel.DBTViewModel

private val etiquetasEscalaDBT = mapOf(
    0 to "0 - Sin síntomas",
    1 to "1 - Leve",
    2 to "2 - Moderada",
    3 to "3 - Marcada",
    4 to "4 - Severa"
)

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

    // Alerta de contención requerida ante valor crítico 4
    if (uiState.mostrarAlertaCritica) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Aviso de Seguridad y Apoyo", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Has registrado una intensidad emocional severa (4). Esta aplicación no es un servicio de urgencias.")
                    Text("Te sugerimos practicar una habilidad de regulación DBT o contactar a una línea de apoyo:")
                    TextButton(onClick = {
                        try { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:*4141"))) } catch (_: Exception) {}
                    }) { Text("📞 *4141 - Prevención del Suicidio") }
                    TextButton(onClick = {
                        try { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:6003607777"))) } catch (_: Exception) {}
                    }) { Text("📞 600 360 7777 - Salud Responde") }
                    TextButton(onClick = {
                        try { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:131"))) } catch (_: Exception) {}
                    }) { Text("🚑 131 - SAMU") }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.descartarAlertaCritica()
                    viewModel.resetEstado()
                    onVolver()
                }) {
                    Text("Entendido")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro de Habilidades DBT", fontWeight = FontWeight.Bold) }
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
                    val nivel = uiState.nivelIntensidadEmocional.toInt()
                    Text(
                        text = "Intensidad Emocional: ${etiquetasEscalaDBT[nivel]}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = uiState.nivelIntensidadEmocional,
                        onValueChange = { viewModel.onIntensidadChanged(it) },
                        valueRange = 0f..4f,
                        steps = 3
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
                onClick = { viewModel.guardarOActualizarRegistro() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Registro DBT", fontWeight = FontWeight.Bold)
            }
        }
    }
}