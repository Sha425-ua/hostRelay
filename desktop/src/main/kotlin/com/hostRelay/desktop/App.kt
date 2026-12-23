package com.hostRelay.desktop

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hostRelay.desktop.ui.screens.home.HomeScreen
import com.hostRelay.desktop.ui.theme.HostRelayTheme

@Composable
fun App() {
    HostRelayTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            HomeScreen()
        }
    }
}
