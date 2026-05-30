package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Premium Charcoal Dark Theme Scheme
private val CharcoalColorScheme = darkColorScheme(
    primary = TealAccent,
    secondary = MintGreen,
    tertiary = AmberYellow,
    background = CharcoalDarkBg,
    surface = CharcoalCardBg,
    surfaceVariant = CharcoalSurface,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    error = CoralRed
)

// Clean Light Theme Scheme
private val LightColorScheme = lightColorScheme(
    primary = TealAccent,
    secondary = MintGreen,
    tertiary = AmberYellow,
    background = LightBg,
    surface = LightCardBg,
    surfaceVariant = LightSurface,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    onPrimary = Color.White,
    onSecondary = Color.White,
    error = CoralRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to dark mode as requested!
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        CharcoalColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
