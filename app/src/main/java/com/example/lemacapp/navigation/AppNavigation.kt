package com.example.lemacapp.navigation

import android.app.Application
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.repository.RegistroRepository
import com.example.lemacapp.ui.components.AppBottomBar
import com.example.lemacapp.ui.components.BottomNavItem
import com.example.lemacapp.ui.views.AdiccionesScreen
import com.example.lemacapp.ui.views.AnimoScreen
import com.example.lemacapp.ui.views.DBTScreen
import com.example.lemacapp.ui.views.HistorialScreen
import com.example.lemacapp.ui.views.HomeScreen
import com.example.lemacapp.ui.views.LoginScreen
import com.example.lemacapp.ui.views.NeurodesarrolloScreen
import com.example.lemacapp.ui.views.RegistroHoyScreen
import com.example.lemacapp.viewmodel.AdiccionesViewModel
import com.example.lemacapp.viewmodel.AnimoViewModel
import com.example.lemacapp.viewmodel.DBTViewModel
import com.example.lemacapp.viewmodel.HistorialViewModel
import com.example.lemacapp.viewmodel.LoginViewModel
import com.example.lemacapp.viewmodel.NeurodesarrolloViewModel
import com.example.lemacapp.viewmodel.RegistroHoyViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Ocultar la barra inferior en el Login o en el Check-in continuo
    val mostrarBottomBar = currentRoute != "login" && currentRoute != "registro_hoy"

    Scaffold(
        bottomBar = {
            if (mostrarBottomBar) {
                AppBottomBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. Login
            composable("login") {
                val context = LocalContext.current
                val application = context.applicationContext as Application
                val loginViewModel: LoginViewModel = viewModel(
                    factory = LoginViewModel.Factory(application)
                )

                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = { _ ->
                        navController.navigate(BottomNavItem.Inicio.route) {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            // 2. Pantalla Principal / Inicio
            composable(BottomNavItem.Inicio.route) {
                HomeScreen(
                    onIniciarRegistroHoy = {
                        navController.navigate("registro_hoy")
                    },
                    onNavegarAmbito = { ambito ->
                        when (ambito) {
                            "animo" -> navController.navigate("animo")
                            "dbt" -> navController.navigate("dbt_screen")
                            "adicciones" -> navController.navigate("adicciones")
                            "neuro" -> navController.navigate("neurodesarrollo")
                        }
                    }
                )
            }

            // 3. Pantalla de Historial (Barra Inferior)
            composable(BottomNavItem.Historial.route) {
                val context = LocalContext.current
                val application = context.applicationContext as Application
                val historialViewModel: HistorialViewModel = viewModel(
                    factory = HistorialViewModel.Factory(application)
                )

                HistorialScreen(historialViewModel = historialViewModel)
            }

            // 4. Pantalla de Ajustes / Recordatorios (Barra Inferior)
            composable(BottomNavItem.Ajustes.route) {
                val context = LocalContext.current
                var recordatoriosActivos by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }

                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        androidx.compose.material3.Text(
                            text = "Ajustes y Perfil",
                            style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }

                    // Regla 1.3: Recordatorio local configurable y genérico
                    item {
                        androidx.compose.material3.Card(modifier = Modifier.fillMaxWidth()) {
                            androidx.compose.foundation.layout.Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                                    androidx.compose.material3.Text(
                                        text = "Recordatorio diario",
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                    )
                                    androidx.compose.material3.Text(
                                        text = "Notificación genérica sin datos sensibles en pantalla de bloqueo.",
                                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                                    )
                                }
                                androidx.compose.material3.Switch(
                                    checked = recordatoriosActivos,
                                    onCheckedChange = { recordatoriosActivos = it }
                                )
                            }
                        }
                    }

                    // Regla 2.1: Revisión de consentimiento informado
                    item {
                        androidx.compose.material3.Card(modifier = Modifier.fillMaxWidth()) {
                            androidx.compose.foundation.layout.Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                            ) {
                                androidx.compose.material3.Text(
                                    text = "Mis datos y Consentimiento",
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                )
                                androidx.compose.material3.Text(
                                    text = "Versión v1.0 aceptada • Objetivo personal: Mantener racha sin impulsos",
                                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    // Regla 2.1 y 2.2: Cierre de sesión obligatorio
                    item {
                        androidx.compose.material3.Button(
                            onClick = {
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            androidx.compose.material3.Text("Cerrar Sesión")
                        }
                    }
                }
            }

            // 5. Flujo Unificado: Registro de Hoy (Check-in rápido)
            composable("registro_hoy") {
                val context = LocalContext.current
                val application = context.applicationContext as Application

                val registroHoyViewModel: RegistroHoyViewModel = viewModel()
                val animoViewModel: AnimoViewModel = viewModel(factory = AnimoViewModel.Factory(application))
                val adiccionesViewModel: AdiccionesViewModel = viewModel(factory = AdiccionesViewModel.Factory(application))

                val db = AppDatabase.getInstance(context)
                val repository = RegistroRepository(db.registroDao())
                val dbtViewModel: DBTViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return DBTViewModel(repository) as T
                        }
                    }
                )

                RegistroHoyScreen(
                    registroHoyViewModel = registroHoyViewModel,
                    animoViewModel = animoViewModel,
                    dbtViewModel = dbtViewModel,
                    adiccionesViewModel = adiccionesViewModel,
                    onFinalizarCheckIn = { navController.popBackStack() }
                )
            }

            // --- MÓDULOS INDEPENDIENTES ---

            // Registro de Ánimo
            composable("animo") {
                val context = LocalContext.current
                val application = context.applicationContext as Application
                val animoViewModel: AnimoViewModel = viewModel(factory = AnimoViewModel.Factory(application))

                AnimoScreen(
                    animoViewModel = animoViewModel,
                    onVolver = { navController.popBackStack() }
                )
            }

            // Registro de Adicciones
            composable("adicciones") {
                val context = LocalContext.current
                val application = context.applicationContext as Application
                val adiccionesViewModel: AdiccionesViewModel = viewModel(factory = AdiccionesViewModel.Factory(application))

                AdiccionesScreen(
                    adiccionesViewModel = adiccionesViewModel,
                    onVolverClick = { navController.popBackStack() }
                )
            }

            // Registro Neurodesarrollo
            composable("neurodesarrollo") {
                val context = LocalContext.current
                val application = context.applicationContext as Application
                val neurodesarrolloViewModel: NeurodesarrolloViewModel = viewModel(factory = NeurodesarrolloViewModel.Factory(application))

                NeurodesarrolloScreen(viewModel = neurodesarrolloViewModel)
            }

            // Registro DBT
            composable("dbt_screen") {
                val context = LocalContext.current
                val db = AppDatabase.getInstance(context)
                val repository = RegistroRepository(db.registroDao())

                val dbtViewModel: DBTViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return DBTViewModel(repository) as T
                        }
                    }
                )

                DBTScreen(
                    viewModel = dbtViewModel,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }
}