package com.example.a211432_irfannaufal_drnorizal_project1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CyberCommuteDarkScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = ObsidianDark,
    secondary = VividLime,
    onSecondary = ObsidianDark,
    tertiary = CoralOrange,
    background = ObsidianDark,
    surface = DeepCharcoal,
    onSurface = TextWhite,
    surfaceVariant = SlateVariant,
    onSurfaceVariant = TextMuted,
    error = ErrorRed
)

@Composable
fun CyberCommuteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CyberCommuteDarkScheme,
        typography = Typography,
        content = content
    )
}