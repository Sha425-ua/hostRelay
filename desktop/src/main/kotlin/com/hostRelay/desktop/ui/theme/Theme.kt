package com.hostRelay.desktop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Gold = Color(0xFFFFD238)
val DividerColor = Color(0xFF292929)

private val LauncherColors = darkColorScheme(
    background = Color(0xFF090909),
    surface = Color(0xFF111111),
    surfaceContainerHigh = Color(0xFF191919),
    primary = Gold,
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFC9C9C9),
    outline = Color(0xFF676767),
)

@Composable
fun HostRelayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LauncherColors, content = content)
}
