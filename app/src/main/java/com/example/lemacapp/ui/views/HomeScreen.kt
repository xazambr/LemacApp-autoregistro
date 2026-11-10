package com.example.lemacapp.ui.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lemacapp.util.NotificationHelper
import com.example.lemacapp.util.RecordatorioManager
import com.example.lemacapp.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = viewModel(),
    onNavegarAAnimo: () -> Unit = {},
    onNavegarAHistorial: () -> Unit = {},
    onNavegarANeurodesarrollo: () -> Unit = {},
    onNavegarADBT: () -> Unit = {},
    onNavegarAAdicciones: () -> Unit = {}
) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lemac DataLab", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavegarAHistorial) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Ver Historial"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Bienvenido/a de nuevo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Selecciona un área para realizar tu registro de autorreporte diario.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            Text(
                text = "Ámbitos de Registro",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Cuadrícula de Accesos Directos a los 4 Ámbitos
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // 1. Tarjeta de Estado de Ánimo
                item {
                    TarjetaAmbito(
                        titulo = "Ánimo",
                        subtitulo = "Check-in diario y notas",
                        emoji = "😄",
                        colorFondo = Color(0xFFFFF3E0),
                        onClick = onNavegarAAnimo
                    )
                }

                // 2. Tarjeta de Neurodesarrollo
                item {
                    TarjetaAmbito(
                        titulo = "Neurodesarrollo",
                        subtitulo = "Rutinas y organización",
                        emoji = "🧠",
                        colorFondo = Color(0xFFE3F2FD),
                        onClick = onNavegarANeurodesarrollo
                    )
                }

                // 3. Tarjeta de DBT
                item {
                    TarjetaAmbito(
                        titulo = "Habilidades DBT",
                        subtitulo = "Práctica y autorregulación",
                        emoji = "🧘",
                        colorFondo = Color(0xFFE8F5E9),
                        onClick = onNavegarADBT
                    )
                }

                // 4. Tarjeta de Adicciones
                item {
                    TarjetaAmbito(
                        titulo = "Adicciones",
                        subtitulo = "Craving y desencadenantes",
                        emoji = "🛡️",
                        colorFondo = Color(0xFFF3E5F5),
                        onClick = onNavegarAAdicciones
                    )
                }
            }

            // Acceso rápido al Historial General
            OutlinedButton(
                onClick = onNavegarAHistorial,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Ver Historial de Registros", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OpcionesRecordatorioSection() {
    val context = LocalContext.current
    var recordatorioActivo by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Recordatorio Diario Discreto", fontWeight = FontWeight.Bold)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Activar aviso diario")
            Switch(
                checked = recordatorioActivo,
                onCheckedChange = { activo ->
                    recordatorioActivo = activo
                    if (activo) {
                        RecordatorioManager.programarRecordatorio(context)
                        // Para probarlo inmediatamente en tu video:
                        NotificationHelper.crearCanalNotificacion(context)
                        NotificationHelper.mostrarNotificacionGenerica(context)
                    } else {
                        RecordatorioManager.cancelarRecordatorio(context)
                    }
                }
            )
        }
    }
}

@Composable
private fun TarjetaAmbito(
    titulo: String,
    subtitulo: String,
    emoji: String,
    colorFondo: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondo)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = emoji, fontSize = 32.sp)

            Column {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Text(
                    text = subtitulo,
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    maxLines = 2
                )
            }
        }
    }
}