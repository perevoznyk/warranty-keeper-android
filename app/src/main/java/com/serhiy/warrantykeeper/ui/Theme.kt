package com.serhiy.warrantykeeper.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Lime = Color(0xFFD7FF3F)
val Ink = Color(0xFF111318)

private val LightColors = lightColorScheme(
    primary = Ink, onPrimary = Color.White,
    primaryContainer = Lime, onPrimaryContainer = Ink,
    secondaryContainer = Color(0xFFE6E6DE), onSecondaryContainer = Ink,
    background = Color(0xFFF1F1EC), onBackground = Ink,
    surface = Color(0xFFF1F1EC), onSurface = Ink,
    surfaceVariant = Color(0xFFE6E6DE), onSurfaceVariant = Color(0xFF55574F),
    surfaceContainerLowest = Color.White,
    outlineVariant = Color(0xFFDADAD2),
)

private val DarkColors = darkColorScheme(
    primary = Lime, onPrimary = Ink,
    primaryContainer = Lime, onPrimaryContainer = Ink,
    secondaryContainer = Color(0xFF2A2C33), onSecondaryContainer = Color.White,
    background = Ink, onBackground = Color(0xFFF1F1EC),
    surface = Ink, onSurface = Color(0xFFF1F1EC),
    surfaceVariant = Color(0xFF2A2C33), onSurfaceVariant = Color(0xFFB5B7AE),
    surfaceContainerLowest = Color(0xFF1B1D23),
    outlineVariant = Color(0xFF34363D),
)

@Composable
fun WarrantyTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
