package com.example.lemacapp.ui.views

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lemacapp.ui.checkin.CheckInPaso
import com.example.lemacapp.viewmodel.AdiccionesViewModel
import com.example.lemacapp.viewmodel.AnimoViewModel
import com.example.lemacapp.viewmodel.DBTViewModel
import com.example.lemacapp.viewmodel.RegistroHoyUiState
import com.example.lemacapp.viewmodel.RegistroHoyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroHoyScreen(
    registroHoyViewModel: RegistroHoyViewModel,
    animoViewModel: AnimoViewModel,
    dbtViewModel: DBTViewModel,
    adiccionesViewModel: AdiccionesViewModel,
    onFinalizarCheckIn: () -> Unit
) {
    val uiState by registroHoyViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Registro de Hoy (${uiState.pasoActual.titulo})",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    // Botón para omitir el ámbito actual (Punto 3.1)
                    if (uiState.pasoActual != CheckInPaso.RESUMEN) {
                        TextButton(onClick = { registroHoyViewModel.avanzarSiguientePaso(pasoOmitido = true) }) {
                            Text("Omitir paso", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Indicador de progreso continuo (1 a 4 pasos)
            LinearProgressIndicator(
                progress = {
                    when (uiState.pasoActual) {
                        CheckInPaso.ANIMO -> 0.25f
                        CheckInPaso.DBT -> 0.50f
                        CheckInPaso.ADICCIONES -> 0.75f
                        CheckInPaso.NEURODESARROLLO -> 0.90f
                        CheckInPaso.RESUMEN -> 1.0f
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Box(modifier = Modifier.weight(1f)) {
                when (uiState.pasoActual) {
                    CheckInPaso.ANIMO -> {
                        AnimoScreen(
                            animoViewModel = animoViewModel,
                            onVolver = { registroHoyViewModel.avanzarSiguientePaso(pasoOmitido = false) }
                        )
                    }
                    CheckInPaso.DBT -> {
                        DBTScreen(
                            viewModel = dbtViewModel,
                            onVolver = { registroHoyViewModel.avanzarSiguientePaso(pasoOmitido = false) }
                        )
                    }
                    CheckInPaso.ADICCIONES -> {
                        AdiccionesScreen(
                            adiccionesViewModel = adiccionesViewModel,
                            onVolverClick = { registroHoyViewModel.avanzarSiguientePaso(pasoOmitido = false) }
                        )
                    }
                    CheckInPaso.NEURODESARROLLO -> {
                        // Formulario de Neurodesarrollo existente o simplificado
                        PantallaNeurodesarrolloPaso {
                            registroHoyViewModel.avanzarSiguientePaso(pasoOmitido = false)
                        }
                    }
                    CheckInPaso.RESUMEN -> {
                        PantallaResumenCheckIn(
                            uiState = uiState,
                            onFinalizar = {
                                registroHoyViewModel.reiniciarFlujo()
                                onFinalizarCheckIn()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PantallaNeurodesarrolloPaso(onSiguiente: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Módulo de Neurodesarrollo", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Registro rápido de rutinas y autorregulación del día.")
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onSiguiente, modifier = Modifier.fillMaxWidth()) {
            Text("Completar y Guardar Registro de Hoy")
        }
    }
}

@Composable
private fun PantallaResumenCheckIn(
    uiState: RegistroHoyUiState,
    onFinalizar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("¡Check-in Diario Completado!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Resumen de lo registrado en esta sesión:")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                ItemResumen("Ánimo", uiState.animoCompletado)
                ItemResumen("DBT", uiState.dbtCompletado)
                ItemResumen("Adicciones", uiState.adiccionesCompletado)
                ItemResumen("Neurodesarrollo", uiState.neuroCompletado)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(onClick = onFinalizar, modifier = Modifier.fillMaxWidth()) {
            Text("Volver a Mi Evolución")
        }
    }
}

@Composable
private fun ItemResumen(ambito: String, completado: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(ambito, fontWeight = FontWeight.SemiBold)
        Text(if (completado) "✅ Registrado" else "⚪ Omitido")
    }
}