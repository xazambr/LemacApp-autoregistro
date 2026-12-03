package com.example.lemacapp.ui.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lemacapp.model.*
import com.example.lemacapp.viewmodel.HistorialViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(
    historialViewModel: HistorialViewModel
) {
    val uiState by historialViewModel.uiState.collectAsState()
    var registroAEliminar by remember { mutableStateOf<Registro?>(null) }

    val filtros = listOf("TODOS", "ANIMO", "DBT", "ADICCIONES", "NEURODESARROLLO")
    val registrosFiltrados = if (uiState.filtroAmbito == "TODOS") {
        uiState.registros
    } else {
        uiState.registros.filter { it.ambito.equals(uiState.filtroAmbito, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Registros", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { historialViewModel.sincronizarHistorial() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sincronizar con servidor"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtros) { filtro ->
                    FilterChip(
                        selected = uiState.filtroAmbito == filtro,
                        onClick = { historialViewModel.seleccionarFiltro(filtro) },
                        label = { Text(filtro) }
                    )
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            uiState.mensajeExito?.let { msg ->
                AssistChip(
                    onClick = { historialViewModel.limpiarMensajeExito() },
                    label = { Text(msg) }
                )
            }

            if (registrosFiltrados.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay registros disponibles en este ámbito.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(registrosFiltrados, key = { it.idRegistro }) { registro ->
                        ItemRegistroHistorial(
                            registro = registro,
                            onEditar = { historialViewModel.iniciarEdicion(registro) },
                            onEliminar = { registroAEliminar = registro }
                        )
                    }
                }
            }
        }
    }

    // DIÁLOGO DINÁMICO DE EDICIÓN CON LOS CAMPOS EXACTOS DE TUS MODELOS
    uiState.registroEnEdicion?.let { registro ->
        AlertDialog(
            onDismissRequest = { historialViewModel.cancelarEdicion() },
            title = {
                Text(
                    text = "Editar Registro (${registro.ambito})",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (registro.ambito.uppercase()) {
                        "ANIMO" -> {
                            val animo = uiState.detalleAnimo ?: RegistroAnimo(
                                idRegistro = registro.idRegistro,
                                nivelDepresion = 0,
                                nivelElevacion = 0,
                                horasSueno = 7f,
                                contexto = ""
                            )
                            var dep by remember(animo) { mutableStateOf(animo.nivelDepresion) }
                            var elev by remember(animo) { mutableStateOf(animo.nivelElevacion) }
                            var sueno by remember(animo) { mutableStateOf(animo.horasSueno.toString()) }
                            var contexto by remember(animo) { mutableStateOf(animo.contexto) }
                            var nota by remember(animo) { mutableStateOf(animo.notaOpcional ?: "") }

                            Text("Depresión: $dep / 4")
                            Slider(
                                value = dep.toFloat(),
                                onValueChange = { dep = it.toInt() },
                                valueRange = 0f..4f,
                                steps = 3
                            )

                            Text("Elevación: $elev / 4")
                            Slider(
                                value = elev.toFloat(),
                                onValueChange = { elev = it.toInt() },
                                valueRange = 0f..4f,
                                steps = 3
                            )

                            OutlinedTextField(
                                value = sueno,
                                onValueChange = { sueno = it },
                                label = { Text("Horas de sueño") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = contexto,
                                onValueChange = { contexto = it },
                                label = { Text("Contexto") }
                            )
                            OutlinedTextField(
                                value = nota,
                                onValueChange = { nota = it },
                                label = { Text("Nota opcional") }
                            )

                            Button(
                                onClick = {
                                    historialViewModel.confirmarEdicionAnimo(
                                        animo.copy(
                                            idRegistro = registro.idRegistro,
                                            nivelDepresion = dep,
                                            nivelElevacion = elev,
                                            horasSueno = sueno.toFloatOrNull() ?: animo.horasSueno,
                                            contexto = contexto,
                                            notaOpcional = nota.ifBlank { null }
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Guardar cambios")
                            }
                        }

                        "DBT" -> {
                            val dbt = uiState.detalleDBT ?: RegistroDBT(
                                idRegistro = registro.idRegistro,
                                situacionEmocionAsociada = "",
                                habilidadPracticada = "Respiración consciente",
                                nivelIntensidadEmocional = 2,
                                utilidadPercibida = "Útil"
                            )
                            var situacion by remember(dbt) { mutableStateOf(dbt.situacionEmocionAsociada) }
                            var habilidad by remember(dbt) { mutableStateOf(dbt.habilidadPracticada) }
                            var intensidad by remember(dbt) { mutableStateOf(dbt.nivelIntensidadEmocional) }
                            var utilidad by remember(dbt) { mutableStateOf(dbt.utilidadPercibida) }

                            OutlinedTextField(
                                value = situacion,
                                onValueChange = { situacion = it },
                                label = { Text("Situación / Emoción asociada") }
                            )
                            OutlinedTextField(
                                value = habilidad,
                                onValueChange = { habilidad = it },
                                label = { Text("Habilidad practicada") }
                            )
                            Text("Intensidad Emocional: $intensidad / 4")
                            Slider(
                                value = intensidad.toFloat(),
                                onValueChange = { intensidad = it.toInt() },
                                valueRange = 0f..4f,
                                steps = 3
                            )
                            OutlinedTextField(
                                value = utilidad,
                                onValueChange = { utilidad = it },
                                label = { Text("Utilidad percibida") }
                            )

                            Button(
                                onClick = {
                                    historialViewModel.confirmarEdicionDBT(
                                        dbt.copy(
                                            idRegistro = registro.idRegistro,
                                            situacionEmocionAsociada = situacion,
                                            habilidadPracticada = habilidad,
                                            nivelIntensidadEmocional = intensidad,
                                            utilidadPercibida = utilidad
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Guardar cambios")
                            }
                        }

                        "ADICCIONES" -> {
                            val adic = uiState.detalleAdicciones ?: RegistroAdicciones(
                                idRegistro = registro.idRegistro,
                                nivelCraving = 1,
                                desencadenante = "",
                                accionProtectora = ""
                            )
                            var craving by remember(adic) { mutableStateOf(adic.nivelCraving) }
                            var trigger by remember(adic) { mutableStateOf(adic.desencadenante) }
                            var accion by remember(adic) { mutableStateOf(adic.accionProtectora) }

                            Text("Nivel de Craving: $craving / 4")
                            Slider(
                                value = craving.toFloat(),
                                onValueChange = { craving = it.toInt() },
                                valueRange = 0f..4f,
                                steps = 3
                            )
                            OutlinedTextField(
                                value = trigger,
                                onValueChange = { trigger = it },
                                label = { Text("Desencadenante") }
                            )
                            OutlinedTextField(
                                value = accion,
                                onValueChange = { accion = it },
                                label = { Text("Acción protectora") }
                            )

                            Button(
                                onClick = {
                                    historialViewModel.confirmarEdicionAdicciones(
                                        adic.copy(
                                            idRegistro = registro.idRegistro,
                                            nivelCraving = craving,
                                            desencadenante = trigger,
                                            accionProtectora = accion
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Guardar cambios")
                            }
                        }

                        else -> {
                            val neuro = uiState.detalleNeuro ?: RegistroNeurodesarrollo(
                                idRegistro = registro.idRegistro,
                                rutinaTarea = registro.tipoActividad,
                                contexto = "",
                                estrategiaUtilizada = "",
                                resultadoPercibido = "",
                                situacionSobrecarga = ""
                            )
                            var rutina by remember(neuro) { mutableStateOf(neuro.rutinaTarea) }
                            var contexto by remember(neuro) { mutableStateOf(neuro.contexto) }
                            var estrategia by remember(neuro) { mutableStateOf(neuro.estrategiaUtilizada) }
                            var resultado by remember(neuro) { mutableStateOf(neuro.resultadoPercibido) }
                            var sobrecarga by remember(neuro) { mutableStateOf(neuro.situacionSobrecarga ?: "") }

                            OutlinedTextField(
                                value = rutina,
                                onValueChange = { rutina = it },
                                label = { Text("Rutina o Tarea") }
                            )
                            OutlinedTextField(
                                value = contexto,
                                onValueChange = { contexto = it },
                                label = { Text("Contexto") }
                            )
                            OutlinedTextField(
                                value = estrategia,
                                onValueChange = { estrategia = it },
                                label = { Text("Estrategia utilizada") }
                            )
                            OutlinedTextField(
                                value = resultado,
                                onValueChange = { resultado = it },
                                label = { Text("Resultado percibido") }
                            )
                            OutlinedTextField(
                                value = sobrecarga,
                                onValueChange = { sobrecarga = it },
                                label = { Text("Situación de sobrecarga") }
                            )

                            Button(
                                onClick = {
                                    historialViewModel.confirmarEdicionNeuro(
                                        neuro.copy(
                                            idRegistro = registro.idRegistro,
                                            rutinaTarea = rutina,
                                            contexto = contexto,
                                            estrategiaUtilizada = estrategia,
                                            resultadoPercibido = resultado,
                                            situacionSobrecarga = sobrecarga
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Guardar cambios")
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { historialViewModel.cancelarEdicion() }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // DIÁLOGO DE CONFIRMACIÓN DE BORRADO LÓGICO
    registroAEliminar?.let { registro ->
        AlertDialog(
            onDismissRequest = { registroAEliminar = null },
            title = { Text("Eliminar registro", fontWeight = FontWeight.Bold) },
            text = { Text("¿Seguro que deseas eliminar este registro? Esta acción ocultará el registro de tu historial.") },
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
}

@Composable
private fun ItemRegistroHistorial(
    registro: Registro,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val fechaFormateada = formatoFecha.format(Date(registro.fechaHora))

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = registro.ambito,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (registro.editado) {
                        Text(
                            text = "• Editado",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(
                        text = if (registro.sincronizado) "• Sincronizado" else "• Local",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Text(
                    text = registro.tipoActividad,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = fechaFormateada,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row {
                IconButton(onClick = onEditar) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar registro"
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