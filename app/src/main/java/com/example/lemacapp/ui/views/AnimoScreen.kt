package com.example.lemacapp.ui.views

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lemacapp.util.VibrationHelper
import com.example.lemacapp.viewmodel.AnimoViewModel

private val etiquetasEscala = mapOf(
    0 to "0 - Sin síntomas",
    1 to "1 - Leve",
    2 to "2 - Moderada",
    3 to "3 - Marcada",
    4 to "4 - Severa"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimoScreen(
    animoViewModel: AnimoViewModel,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val uiState by animoViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.mensajeExito) {
        uiState.mensajeExito?.let { mensaje ->
            VibrationHelper.ejecutarVibracionExito(context)
            snackbarHostState.showSnackbar(mensaje)
            animoViewModel.limpiarMensajeExito()
            onVolver()
        }
    }

    // Alerta de contención requerida en punto 3.3
    if (uiState.mostrarAlertaCritica) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Aviso de Seguridad y Apoyo", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Esta aplicación es una herramienta de autorregistro y no es un servicio de urgencias.")
                    Text("Te sugerimos practicar una habilidad de regulación (DBT) o contactar una línea de apoyo:")
                    TextButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:*4141")))
                    }) { Text("📞 *4141 - Prevención del Suicidio") }
                    TextButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:6003607777")))
                    }) { Text("📞 600 360 7777 - Salud Responde") }
                    TextButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:131")))
                    }) { Text("🚑 131 - SAMU") }
                }
            },
            confirmButton = {
                Button(onClick = {
                    animoViewModel.descartarAlertaCritica()
                    onVolver()
                }) {
                    Text("Entendido")
                }
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Registro de Ánimo", fontWeight = FontWeight.Bold) }) },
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
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Aviso: Herramienta de autorreporte de uso personal. No reemplaza atención profesional ni emite diagnósticos.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. Selector Depresión (0 a 4)
            item {
                SelectorEscalaAnimo(
                    titulo = "Nivel de Depresión",
                    valorSeleccionado = uiState.nivelDepresion,
                    onValorCambiado = { animoViewModel.onDepresionCambiada(it) }
                )
            }

            // 2. Selector Elevación (0 a 4)
            item {
                SelectorEscalaAnimo(
                    titulo = "Nivel de Elevación / Manía",
                    valorSeleccionado = uiState.nivelElevacion,
                    onValorCambiado = { animoViewModel.onElevacionCambiada(it) }
                )
            }

            // 3. Horas de sueño
            item {
                OutlinedTextField(
                    value = uiState.horasSueno,
                    onValueChange = { animoViewModel.onHorasSuenoCambiadas(it) },
                    label = { Text("Horas de sueño anoche") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.contexto,
                    onValueChange = { animoViewModel.onContextoCambiado(it) },
                    label = { Text("Contexto / Lugar (Opcional)") },
                    placeholder = { Text("Ej. En casa, trabajo, universidad...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.notaOpcional,
                    onValueChange = { animoViewModel.onNotaCambiada(it) },
                    label = { Text("Nota opcional") },
                    placeholder = { Text("Escribe detalles de tu día o situación...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 3
                )
            }

            item {
                Button(
                    onClick = { animoViewModel.guardarRegistro() },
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
                        Text("Guardar Registro", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorEscalaAnimo(
    titulo: String,
    valorSeleccionado: Int,
    onValorCambiado: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$titulo: ${etiquetasEscala[valorSeleccionado]}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Slider(
            value = valorSeleccionado.toFloat(),
            onValueChange = { onValorCambiado(it.toInt()) },
            valueRange = 0f..4f,
            steps = 3
        )
    }
}