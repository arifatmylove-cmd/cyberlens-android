package com.cyberlens.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = NeonBlue,
    secondary = NeonGreen,
    tertiary = NeonAmber,
    background = CyberBackground,
    surface = CyberSurface,
    surfaceVariant = CyberSurfaceVariant,
    onPrimary = CyberBackground,
    onBackground = CyberTextPrimary,
    onSurface = CyberTextPrimary,
    error = NeonRed,
    outline = CyberBorder
)

@Composable
fun CyberLensTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = CyberTypography,
        content = content
    )
}
