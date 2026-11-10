package com.example.lemacapp.navigation

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
                LoginScreen(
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
                    onIniciarRegistroHoy = { navController.navigate("registro_hoy") },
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