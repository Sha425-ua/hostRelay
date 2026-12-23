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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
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
        val glowRadius = with(LocalDensity.current) { 12.dp.toPx() }
        val glow = MaterialTheme.colorScheme.tertiary
        Box {
            TitleLight(Modifier.matchParentSize(), showSparks, glow)
            Text(
                "host-relay", color = MaterialTheme.colorScheme.onBackground,
                style = TextStyle(
                    fontSize = 29.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp,
                    shadow = Shadow(glow.copy(alpha = .86f), blurRadius = glowRadius),
                ),
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onSettings) {
            Icon(Icons.Default.Settings, "Настройки интерфейса")
        }
    }
}

private data class Ray(
    val origin: Offset,
    val travel: Offset,
    val width: Float,
    val phase: Float,
)

private fun titleRays(): List<Ray> {
    // Relative positions on the letter edges, with travel distances in dp.
    val random = Random(42)
    return List(60) { index ->
        val side = if (index % 2 == 0) -1f else 1f
        val t = (index / 2 + random.nextFloat()) / 24f
        val distance = 15f + random.nextFloat() * 14f
        val width = .5f + random.nextFloat() * 1.15f
        val phase = random.nextFloat()
        if (index < 48) {
            val x = .04f + .92f * t
            val spread = (x - .5f) * 1.35f + random.nextFloat() * .45f - .225f
            Ray(Offset(x, .54f + side * .21f), Offset(spread, side) * distance, width, phase)
        } else {
            val y = .32f + (index - 48) * .04f
            val reach = if (side < 0) 14f else distance * 1.35f
            Ray(Offset(.5f + side * .48f, y), Offset(side * reach, (y - .54f) * 65), width, phase)
        }
    }
}

@Composable
private fun TitleLight(modifier: Modifier, showSparks: Boolean, glow: Color) {
    val rays = remember { titleRays() }
    Box(modifier.drawWithCache {
        val beams = rays.map { ray ->
            val start = Offset(ray.origin.x * size.width, ray.origin.y * size.height)
            val end = start + ray.travel * density
            val fade = Brush.linearGradient(listOf(glow.copy(.2f), glow.copy(0f)), start, end)
            Triple(start, end, fade)
        }
        onDrawBehind {
            beams.forEachIndexed { index, (start, end, brush) ->
                val width = rays[index].width * density
                drawLine(brush, start, end, width * 3f, alpha = .22f)
                drawLine(brush, start, end, width)
            }
        }
    }) {
        if (showSparks) Sparks(Modifier.matchParentSize(), rays, glow)
    }
}

@Composable
private fun Sparks(modifier: Modifier, rays: List<Ray>, glow: Color) {
    val time by rememberInfiniteTransition().animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2880, easing = LinearEasing)),
    )
    Canvas(modifier) {
        for ((origin, travel, width, phase) in rays) {
            val age = (time * (if (width < 1f) 5 else 4) + phase) % 1f
            val start = Offset(origin.x * size.width, origin.y * size.height)
            val point = start + travel * (age * density)
            val radius = (.6f + .5f * width) * (1f - .5f * age) * density
            val alpha = minOf(age * 8, 1f, (1 - age) * 1.35f)
            drawCircle(glow, radius * 2.2f, point, alpha = alpha * .12f)
            drawCircle(glow, radius, point, alpha = alpha)
        }
    }
}
