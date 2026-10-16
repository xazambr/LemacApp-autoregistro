package com.example.lemacapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lemacapp.ui.views.HomeScreen
import com.example.lemacapp.ui.views.LoginScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        // Pantalla de Login
        composable("login") {
            LoginScreen(
                onLoginSuccess = { userName ->
                    navController.navigate("home/$userName") {
                        popUpTo("login") { inclusive = true } // Evita regresar al Login
                    }
                }
            )
        }

        // Pantalla de Home (Recibe el alias del usuario)
        composable(
            route = "home/{userName}",
            arguments = listOf(navArgument("userName") { type = NavType.StringType })
        ) { backStackEntry ->
            val userName = backStackEntry.arguments?.getString("userName") ?: "Usuario"
            HomeScreen(
                userName = userName,
                onCategoryClick = { category ->
                    // Navegación hacia cada módulo específico
                }
            )
        }
    }
}