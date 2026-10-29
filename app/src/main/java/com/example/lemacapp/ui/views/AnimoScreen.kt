package com.example.lemacapp.ui.views

import android.app.Application
import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lemacapp.viewmodel.AnimoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimoScreen(
    context: Context = LocalContext.current,
    animoViewModel: AnimoViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(
            context.applicationContext as Application
        )
    ),
    onVolverClick: () -> Unit = {}
) {
    val uiState by animoViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.mensajeExito) {
        uiState.mensajeExito?.let { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
            animoViewModel.limpiarMensajeExito()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro de Ánimo", fontWeight = FontWeight.Bold) }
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

            item {
                Text(
                    text = "¿Cómo te sientes en este momento?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                OpcionesAnimoRow(
                    nivelSeleccionado = uiState.nivelIntensidad,
                    onSeleccionar = { categoria, nivel ->
                        animoViewModel.onCategoriaCambiada(categoria, nivel)
                    }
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
                        .height(110.dp),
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
private fun OpcionesAnimoRow(
    nivelSeleccionado: Int,
    onSeleccionar: (String, Int) -> Unit
) {
    val opciones = listOf(
        Triple(1, "😠", "Muy Mal"),
        Triple(2, "🙁", "Mal"),
        Triple(3, "😐", "Neutral"),
        Triple(4, "🙂", "Bien"),
        Triple(5, "😄", "Excelente")
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        opciones.forEach { (nivel, emoji, categoria) ->
            val seleccionado = nivel == nivelSeleccionado
            val backgroundColor by animateColorAsState(
                targetValue = if (seleccionado) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                label = "bgColor"
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(backgroundColor)
                        .clickable { onSeleccionar(categoria, nivel) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 28.sp)
                }
                Text(
                    text = categoria,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (seleccionado) MaterialTheme.colorScheme.primary else Color.Gray,
                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}