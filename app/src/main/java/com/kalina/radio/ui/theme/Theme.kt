package com.kalina.radio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Red = Color(0xFFE53935)
private val DarkBg = Color(0xFF121212)
private val LightBg = Color(0xFFFFF8F0)

private val DarkColorScheme = darkColorScheme(
    primary = Red,
    background = DarkBg,
    surface = Color(0xFF1E1E1E)
)

private val LightColorScheme = lightColorScheme(
    primary = Red,
    background = LightBg,
    surface = Color.White
)

@Composable
fun KalinaRadioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}
