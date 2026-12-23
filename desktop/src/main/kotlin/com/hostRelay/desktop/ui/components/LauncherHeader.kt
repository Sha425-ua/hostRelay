package com.hostRelay.desktop.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostRelay.desktop.ui.theme.Gold
import kotlin.random.Random

@Composable
fun LauncherHeader(showSparks: Boolean, onSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(78.dp).padding(start = 26.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(34.dp)) {
            val u = size.width / 34
            // Double chevron for the launcher mark.
            for (i in 0..1) {
                val x = i * 14f
                drawPath(Path().apply {
                    moveTo(x * u, 5 * u)
                    lineTo((x + 10) * u, 5 * u)
                    lineTo((x + 20) * u, 17 * u)
                    lineTo((x + 10) * u, 29 * u)
                    lineTo(x * u, 29 * u)
                    lineTo((x + 10) * u, 17 * u)
                    close()
                }, Gold)
            }
        }
        Spacer(Modifier.width(13.dp))
        Box {
            Text(
                "host-relay", color = Color.White,
                style = TextStyle(
                    fontSize = 29.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp,
                    shadow = Shadow(Color.White.copy(alpha = .65f), blurRadius = 14f),
                ),
            )
            if (showSparks) Sparks(Modifier.matchParentSize())
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onSettings) {
            Icon(Icons.Default.Settings, "Настройки интерфейса")
        }
    }
}

private data class Spark(val x: Float, val phase: Float, val drift: Float, val rise: Float)

@Composable
private fun Sparks(modifier: Modifier) {
    val sparks = remember {
        List(23) {
            Spark(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 14 - 7, Random.nextFloat() * 15 + 10)
        }
    }
    val time by rememberInfiniteTransition().animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(740, easing = LinearEasing)),
    )
    Canvas(modifier) {
        for ((x, phase, drift, rise) in sparks) {
            val age = (time + phase) % 1f
            drawCircle(
                Color.White, (1.3f - age) * density,
                Offset(x * size.width + drift * density * age, size.height * .25f - rise * density * age),
                alpha = (1 - age) * .85f,
            )
        }
    }
}
