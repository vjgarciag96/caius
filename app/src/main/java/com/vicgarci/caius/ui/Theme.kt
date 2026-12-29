package com.vicgarci.caius.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CaiusPurple = Color(0xFF8A2BE2)
private val CaiusLilac = Color(0xFFB266FF)

private val DarkColors =
    darkColorScheme(
        primary = CaiusLilac,
        secondary = CaiusPurple,
        background = Color(0xFF0B0612),
        surface = Color(0xFF140B1F),
    )

private val LightColors =
    lightColorScheme(
        primary = CaiusPurple,
        secondary = CaiusLilac,
    )

@Composable
fun CaiusTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
