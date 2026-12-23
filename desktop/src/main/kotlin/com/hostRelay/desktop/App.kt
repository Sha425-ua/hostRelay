package com.hostRelay.desktop

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.hostRelay.desktop.ui.screens.home.HomeScreen
import com.hostRelay.desktop.ui.theme.HostRelayTheme
import com.hostRelay.desktop.ui.theme.ThemeMode
import java.util.prefs.Preferences

private const val THEME_KEY = "theme"

@Composable
fun App() {
    val preferences = remember {
        try {
            Preferences.userNodeForPackage(ThemeMode::class.java)
        } catch (_: SecurityException) {
            null
        }
    }
    var mode by remember {
        val saved = preferences?.get(THEME_KEY, null)
        mutableStateOf(ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.System)
    }
    HostRelayTheme(mode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            HomeScreen(mode) { selected ->
                mode = selected
                preferences?.put(THEME_KEY, selected.name)
            }
        }
    }
}
