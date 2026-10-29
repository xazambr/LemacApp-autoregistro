package com.example.lemacapp.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.repository.RegistroRepository
import com.example.lemacapp.ui.views.AdiccionesScreen
import com.example.lemacapp.ui.views.AnimoScreen
import com.example.lemacapp.ui.views.DBTScreen
import com.example.lemacapp.ui.views.HistorialScreen
import com.example.lemacapp.ui.views.HomeScreen
import com.example.lemacapp.ui.views.LoginScreen
import com.example.lemacapp.ui.views.NeurodesarrolloScreen
import com.example.lemacapp.viewmodel.AdiccionesViewModel
import com.example.lemacapp.viewmodel.AnimoViewModel
import com.example.lemacapp.viewmodel.DBTViewModel
import com.example.lemacapp.viewmodel.HistorialViewModel
import com.example.lemacapp.viewmodel.NeurodesarrolloViewModel


@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        // 1. Pantalla de Login
        composable("login") {
            LoginScreen(
                onLoginSuccess = { userName ->
                    navController.navigate("home/$userName") {
                        popUpTo("login") { inclusive = true } // Limpia la pila para no volver al Login
                    }
                }
            )
        }

        // 2. Pantalla de Home (Unificada recibiendo el parámetro userName)
        composable(
            route = "home/{userName}",
            arguments = listOf(navArgument("userName") { type = NavType.StringType })
        ) { backStackEntry ->
            val userName = backStackEntry.arguments?.getString("userName") ?: "Usuario"
            HomeScreen(
                onNavegarAAnimo = { navController.navigate("animo") },
                onNavegarAHistorial = { navController.navigate("historial") },
                onNavegarAAdicciones = { navController.navigate("adicciones") },
                onNavegarANeurodesarrollo = { navController.navigate("neurodesarrollo") },
                onNavegarADBT = { navController.navigate("dbt_screen") }


            )
        }

        // Pantalla de Registro de Ánimo
        composable("animo") {
            val context = LocalContext.current
            val application = context.applicationContext as Application

            val animoViewModel: AnimoViewModel = viewModel(
                factory = AnimoViewModel.Factory(application)
            )

            AnimoScreen(
                animoViewModel = animoViewModel,
                onVolverClick = { navController.popBackStack() }
            )
        }

        // Pantalla de Registro de Adicciones
        composable("adicciones") {
            val context = LocalContext.current
            val application = context.applicationContext as Application

            val adiccionesViewModel: AdiccionesViewModel = viewModel(
                factory = AdiccionesViewModel.Factory(application)
            )

            AdiccionesScreen(
                adiccionesViewModel = adiccionesViewModel,
                onVolverClick = { navController.popBackStack() }
            )
        }

        // Pantalla de Historial
        composable("historial") {
            val context = LocalContext.current
            val application = context.applicationContext as Application

            val historialViewModel: HistorialViewModel = viewModel(
                factory = HistorialViewModel.Factory(application)
            )

            HistorialScreen(historialViewModel = historialViewModel)
        }

        composable(route = "neurodesarrollo") {
            val context = LocalContext.current
            val application = context.applicationContext as Application

            val neurodesarrolloViewModel: NeurodesarrolloViewModel = viewModel(
                factory = NeurodesarrolloViewModel.Factory(application)
            )

            NeurodesarrolloScreen(
                viewModel = neurodesarrolloViewModel
            )


        }

        composable(route = "dbt_screen") {
            val context = LocalContext.current

            val dbtViewModel: DBTViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        // Instanciamos el DAO y el Repositorio aquí mismo
                        val db = AppDatabase.getInstance(context)
                        val repository = RegistroRepository(db.registroDao())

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