package com.example.lemacapp.ui.views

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

            item {
                Text(
                    text = "Nivel de Intensidad del Impulso / Craving: ${uiState.nivelCraving}/10",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Slider(
                    value = uiState.nivelCraving.toFloat(),
                    onValueChange = { adiccionesViewModel.onCravingCambiado(it.toInt()) },
                    valueRange = 1f..10f,
                    steps = 8,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("1 (Leve)", style = MaterialTheme.typography.labelSmall)
                    Text("5 (Moderado)", style = MaterialTheme.typography.labelSmall)
                    Text("10 (Extremo)", style = MaterialTheme.typography.labelSmall)
                }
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