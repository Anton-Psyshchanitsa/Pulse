package com.pulse.mobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PulsePrimary,
    onPrimary = PulseInk,
    secondary = PulseSecondary,
    onSecondary = PulseInk,
    tertiary = PulseTertiary,
    onTertiary = PulseInk,
    error = PulseError,
    background = PulseInk,
    onBackground = PulseOnSurface,
    surface = PulseSurface,
    onSurface = PulseOnSurface,
    surfaceVariant = PulseSurfaceHigh,
    onSurfaceVariant = PulseOnSurfaceMuted,
    surfaceContainer = PulseSurface,
    surfaceContainerHigh = PulseSurfaceHigh
)

private val LightColorScheme = lightColorScheme(
    primary = ColorTokens.Primary,
    onPrimary = PulseLightSurface,
    secondary = ColorTokens.Secondary,
    tertiary = ColorTokens.Tertiary,
    error = ColorTokens.Error,
    background = PulseLightBackground,
    onBackground = ColorTokens.OnSurface,
    surface = PulseLightSurface,
    onSurface = ColorTokens.OnSurface,
    surfaceVariant = ColorTokens.SurfaceVariant,
    onSurfaceVariant = ColorTokens.OnSurfaceVariant
)

@Composable
fun PulseTheme(
    darkTheme: Boolean?,
    content: @Composable () -> Unit
) {
    val useDarkTheme = darkTheme ?: isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}

private object ColorTokens {
    val Primary = androidx.compose.ui.graphics.Color(0xFF006B5A)
    val Secondary = androidx.compose.ui.graphics.Color(0xFF315D9A)
    val Tertiary = androidx.compose.ui.graphics.Color(0xFF815A00)
    val Error = androidx.compose.ui.graphics.Color(0xFFBA1A1A)
    val OnSurface = androidx.compose.ui.graphics.Color(0xFF17212B)
    val SurfaceVariant = androidx.compose.ui.graphics.Color(0xFFE4EAF0)
    val OnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF465563)
}
