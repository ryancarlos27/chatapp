package com.chatapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.os.Build

private val LightColors = lightColorScheme(
    primary          = Color(0xFF0077FF),
    onPrimary        = Color.White,
    primaryContainer = Color(0xFFD6E4FF),
    secondary        = Color(0xFF03A9F4),
    tertiary         = Color(0xFF4CAF50),
    background       = Color(0xFFF8F9FA),
    surface          = Color.White,
    error            = Color(0xFFE53935)
)

private val DarkColors = darkColorScheme(
    primary          = Color(0xFF6EB5FF),
    onPrimary        = Color(0xFF003780),
    primaryContainer = Color(0xFF00509E),
    secondary        = Color(0xFF81D4FA),
    tertiary         = Color(0xFF81C784),
    background       = Color(0xFF121212),
    surface          = Color(0xFF1E1E1E),
    error            = Color(0xFFEF9A9A)
)

@Composable
fun ChatAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColors
        else      -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
