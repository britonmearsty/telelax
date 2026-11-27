package com.example.telelax.ui.theme

import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val AmoledColorScheme = darkColorScheme(
    primary = TraktRed,
    onPrimary = Color.Black,
    secondary = AmoledTextSecondary,
    onSecondary = Color.Black,
    background = AmoledBackground,
    onBackground = AmoledTextPrimary,
    surface = AmoledSurface,
    onSurface = AmoledTextPrimary,
    surfaceVariant = AmoledSurfaceHigh,
    onSurfaceVariant = AmoledTextSecondary,
    outline = AmoledDivider,
    error = TraktRed,
)

/**
 * Always-dark palette tuned for AMOLED: true black backgrounds, near-black
 * surfaces, and no dynamic color that could introduce light gray surfaces.
 */
@Composable
fun TeleLaxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AmoledColorScheme,
        typography = Typography,
    ) {
        // No tap splash/ripple anywhere in the app.
        CompositionLocalProvider(LocalRippleConfiguration provides null) {
            content()
        }
    }
}
