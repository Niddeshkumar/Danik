package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CommerceDarkPrimary,
    secondary = CommerceDarkSecondary,
    tertiary = CommerceDarkTertiary,
    background = CommerceDarkBackground,
    surface = CommerceDarkSurface,
    surfaceVariant = CommerceDarkSurfaceVariant,
    onPrimary = CommerceDarkBackground,
    onSecondary = CommerceDarkBackground,
    onTertiary = CommerceDarkBackground,
    onBackground = CommerceLightSurface,
    onSurface = CommerceLightSurface
)

private val LightColorScheme = lightColorScheme(
    primary = CommerceLightPrimary,
    secondary = CommerceLightSecondary,
    tertiary = CommerceLightTertiary,
    background = CommerceLightBackground,
    surface = CommerceLightSurface,
    surfaceVariant = LightGray,
    onPrimary = CommerceLightSurface,
    onSecondary = CommerceLightSurface,
    onTertiary = CommerceLightSurface,
    onBackground = CommerceDarkBackground,
    onSurface = CommerceDarkBackground
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
