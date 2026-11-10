package com.example.lemacapp.ui.views

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lemacapp.util.VibrationHelper
import com.example.lemacapp.viewmodel.AdiccionesViewModel

private val etiquetasEscalaAdicciones = mapOf(
    0 to "0 - Sin craving",
    1 to "1 - Leve",
    2 to "2 - Moderada",
    3 to "3 - Marcada",
    4 to "4 - Severa"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdiccionesScreen(
    adiccionesViewModel: AdiccionesViewModel,
    onVolverClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by adiccionesViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.mensajeExito, uiState.error) {
        uiState.mensajeExito?.let {
            snackbarHostState.showSnackbar(it)
            adiccionesViewModel.limpiarMensajes()
            VibrationHelper.ejecutarVibracionExito(context)
            onVolverClick()
        }
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            adiccionesViewModel.limpiarMensajes()
        }
    }

    // Alerta de contención requerida ante valor crítico 4
    if (uiState.mostrarAlertaCritica) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Aviso de Seguridad y Apoyo", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Has registrado un nivel de craving severo (4). Esta aplicación no es un servicio de urgencias.")
                    Text("Te sugerimos utilizar tu acción protectora o contactar a una línea de apoyo:")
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
                    adiccionesViewModel.descartarAlertaCritica()
                    onVolverClick()
                }) {
                    Text("Entendido")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Seguimiento de Impulsos / Craving", fontWeight = FontWeight.Bold) }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Aviso: Esta herramienta de autorreporte está diseñada para apoyar la toma de conciencia sobre impulsos. No sustituye tratamientos clínicos ni intervenciones de urgencia.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            // Escala uniforme de 0 a 4
            item {
                Text(
                    text = "Nivel de Craving: ${etiquetasEscalaAdicciones[uiState.nivelCraving]}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Slider(
                    value = uiState.nivelCraving.toFloat(),
                    onValueChange = { adiccionesViewModel.onCravingCambiado(it.toInt()) },
                    valueRange = 0f..4f,
                    steps = 3,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.desencadenante,
                    onValueChange = { adiccionesViewModel.onDesencadenanteCambiado(it) },
                    label = { Text("Desencadenante / Situación Gatillante *") },
                    placeholder = { Text("Ej. Discusión, estrés laboral, ver anuncio...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.accionProtectora,
                    onValueChange = { adiccionesViewModel.onAccionProtectoraCambiada(it) },
                    label = { Text("Acción Protectora / Estrategia Aplicada *") },
                    placeholder = { Text("Ej. Técnica STOP, beber agua, salir a caminar...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.notaOpcional,
                    onValueChange = { adiccionesViewModel.onNotaCambiada(it) },
                    label = { Text("Nota opcional") },
                    placeholder = { Text("Reflexión o detalles adicionales de la situación...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 3
                )
            }

            item {
                Button(
                    onClick = { adiccionesViewModel.guardarRegistro() },
                    enabled = !uiState.isGuardando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (uiState.isGuardando) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Guardar Registro de Impulso", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}