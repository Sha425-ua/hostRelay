package com.hostRelay.desktop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

internal enum class ThemeMode(val label: String) {
    System("Как в системе"),
    Light("Светлая"),
    Dark("Тёмная"),
}

val Gold = Color(0xFFFFD238)

private val DarkColors = darkColorScheme(
    background = Color.Black,
    surface = Color(0xFF111111),
    surfaceContainerHigh = Color(0xFF191919),
    primary = Gold,
    onPrimary = Color.Black,
    secondaryContainer = Gold,
    onSecondaryContainer = Color.Black,
    tertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFC9C9C9),
    outline = Color(0xFF676767),
    outlineVariant = Color(0xFF292929),
)

private val LightColors = lightColorScheme(
    background = Color.White,
    surface = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceVariant = Color(0xFFE9E9E9),
    primary = Color.Black,
    onPrimary = Color.White,
    secondaryContainer = Gold,
    onSecondaryContainer = Color.Black,
    tertiary = Color(0xFFF0A500),
    onBackground = Color.Black,
    onSurface = Color.Black,
    onSurfaceVariant = Color.Black,
    outline = Color(0xFF767676),
    outlineVariant = Color(0xFFE1E1E1),
)

@Composable
internal fun HostRelayTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
