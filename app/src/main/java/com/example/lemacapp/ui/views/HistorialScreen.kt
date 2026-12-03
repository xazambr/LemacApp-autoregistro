package com.example.lemacapp.ui.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lemacapp.model.Registro
import com.example.lemacapp.viewmodel.HistorialViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(
    historialViewModel: HistorialViewModel,
    onEditarRegistro: (Registro) -> Unit = {}
) {
    val uiState by historialViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Estados locales para los diálogos de Confirmación de Borrado y Edición (Regla 4.3)
    var registroAEliminar by remember { mutableStateOf<Registro?>(null) }
    var registroAEditar by remember { mutableStateOf<Registro?>(null) }
    var nuevoTextoActividad by remember { mutableStateOf("") }

    LaunchedEffect(uiState.mensajeExito, uiState.error) {
        uiState.mensajeExito?.let { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
            historialViewModel.limpiarMensajeExito()
        }
        uiState.error?.let { errorMsg ->
            snackbarHostState.showSnackbar(errorMsg)
            historialViewModel.limpiarError()
        }
    }

    val registrosFiltrados = remember(uiState.registros, uiState.filtroAmbito) {
        if (uiState.filtroAmbito == "TODOS") {
            uiState.registros
        } else {
            uiState.registros.filter { it.ambito == uiState.filtroAmbito }
        }
    }

    // Diálogo de confirmación antes de eliminar (Regla 4.3)
    registroAEliminar?.let { registro ->
        AlertDialog(
            onDismissRequest = { registroAEliminar = null },
            title = { Text("Confirmar eliminación", fontWeight = FontWeight.Bold) },
            text = {
                Text("¿Estás seguro de que deseas eliminar este registro de ${registro.ambito}? Esta acción se sincronizará con el servidor.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        historialViewModel.eliminarRegistro(registro.idRegistro)
                        registroAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { registroAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de edición rápida (Regla 4.3: marca el registro como "editado")
    registroAEditar?.let { registro ->
        AlertDialog(
            onDismissRequest = { registroAEditar = null },
            title = { Text("Editar registro (${registro.ambito})", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "La modificación conservará la trazabilidad y mostrará la marca 'Editado'.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = nuevoTextoActividad,
                        onValueChange = { nuevoTextoActividad = it },
                        label = { Text("Descripción / Actividad") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nuevoTextoActividad.isNotBlank()) {
                            historialViewModel.actualizarRegistro(
                                registro.copy(tipoActividad = nuevoTextoActividad.trim())
                            )
                            registroAEditar = null
                        }
                    }
                ) {
                    Text("Guardar cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { registroAEditar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Registros", fontWeight = FontWeight.Bold) },
                actions = {
                    // Botón manual para sincronizar con Retrofit
                    IconButton(onClick = { historialViewModel.sincronizarHistorial() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sincronizar con servidor"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FiltrosAmbitoRow(
                filtroSeleccionado = uiState.filtroAmbito,
                onSeleccionarFiltro = { historialViewModel.seleccionarFiltro(it) }
            )

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (registrosFiltrados.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay registros guardados en este ámbito.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(registrosFiltrados, key = { it.idRegistro }) { registro ->
                        ItemRegistroHistorial(
                            registro = registro,
                            onEliminar = { registroAEliminar = registro },
                            onEditar = {
                                nuevoTextoActividad = registro.tipoActividad
                                registroAEditar = registro
                                onEditarRegistro(registro)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FiltrosAmbitoRow(
    filtroSeleccionado: String,
    onSeleccionarFiltro: (String) -> Unit
) {
    val ambitos = listOf(
        "TODOS" to "Todos",
        "ANIMO" to "Ánimo",
        "NEURODESARROLLO" to "Neurodesarrollo",
        "DBT" to "DBT",
        "ADICCIONES" to "Adicciones"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        items(ambitos.size) { index ->
            val (clave, etiqueta) = ambitos[index]
            val seleccionado = clave == filtroSeleccionado

            FilterChip(
                selected = seleccionado,
                onClick = { onSeleccionarFiltro(clave) },
                label = { Text(etiqueta) },
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
private fun ItemRegistroHistorial(
    registro: Registro,
    onEliminar: () -> Unit,
    onEditar: () -> Unit
) {
    val formatoFecha = SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault())
    val fechaFormateada = formatoFecha.format(Date(registro.fechaHora))

    val (colorChip, etiquetaAmbito) = when (registro.ambito) {
        "ANIMO" -> Color(0xFFFFF3E0) to "Ánimo"
        "NEURODESARROLLO" -> Color(0xFFE3F2FD) to "Neurodesarrollo"
        "DBT" -> Color(0xFFE8F5E9) to "DBT"
        "ADICCIONES" -> Color(0xFFF3E5F5) to "Adicciones"
        else -> Color.LightGray to registro.ambito
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Surface(
                        color = colorChip,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = etiquetaAmbito,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }

                    // Marca obligatoria "Editado" (Regla 4.3)
                    if (registro.editado) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Editado",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Text(
                    text = registro.tipoActividad,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = fechaFormateada,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Text(
                        text = if (registro.sincronizado) "• Sincronizado" else "• Pendiente",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (registro.sincronizado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEditar) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar registro",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar registro",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}