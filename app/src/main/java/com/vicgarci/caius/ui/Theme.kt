package com.vicgarci.caius.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val CaiusPurple = Color(0xFF8A2BE2)
private val CaiusLilac = Color(0xFFB266FF)

private val DarkColors = darkColorScheme(
    primary = CaiusLilac,
    secondary = CaiusPurple,
    background = Color(0xFF0B0612),
    surface = Color(0xFF140B1F),
)

private val LightColors = lightColorScheme(
    primary = CaiusPurple,
    secondary = CaiusLilac,
)

/** Set dynamicColor = true to follow your wallpaper colors (Android 12+) instead. */
@Composable
fun CaiusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, content = content)
}
