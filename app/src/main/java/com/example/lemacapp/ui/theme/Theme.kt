package com.example.lemacapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryAccent,
    onPrimary = CardBackground,
    background = SoftBackground,
    onBackground = PrimaryText,
    surface = CardBackground,
    onSurface = PrimaryText,
    secondary = SecondaryText,
    onSecondary = SoftBackground,
    error = ErrorRed
)

@Composable
fun LemacDataLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Para esta app con diseño cálido/médico suave usamos el esquema de colores personalizado
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Definido en tu type.kt
        content = content
    )
}