package com.example.lemacapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Inicio : BottomNavItem("inicio", "Inicio", Icons.Default.Home)
    object Historial : BottomNavItem("historial", "Historial", Icons.Default.DateRange)
    object Ajustes : BottomNavItem("ajustes", "Ajustes", Icons.Default.Settings)
}