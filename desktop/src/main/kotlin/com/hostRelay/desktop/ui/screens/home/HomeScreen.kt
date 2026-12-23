package com.hostRelay.desktop.ui.screens.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostRelay.desktop.ui.components.GameRail
import com.hostRelay.desktop.ui.components.GameTabs
import com.hostRelay.desktop.ui.components.LauncherHeader
import com.hostRelay.desktop.ui.games.Game
import com.hostRelay.desktop.ui.theme.Gold
import com.hostRelay.desktop.ui.theme.ThemeMode
import kotlin.random.Random

@Composable
internal fun HomeScreen(theme: ThemeMode, onThemeChange: (ThemeMode) -> Unit) {
    var game by remember { mutableStateOf(Game.Minecraft) }
    val seeds = remember { mutableStateMapOf(game to Random.nextInt()) }
    var sparks by remember { mutableStateOf(true) }
    var decorations by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var showRoom by remember { mutableStateOf(false) }
    val rooms = remember { mutableStateMapOf<Game, RoomDraft>() }

    Column(Modifier.fillMaxSize()) {
        LauncherHeader(sparks) { showSettings = true }
        HorizontalDivider()
        GameTabs(game) {
            seeds[it] = Random.nextInt()
            game = it
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val showRails = decorations && maxWidth >= 360.dp
            val rail = Modifier.fillMaxHeight().width(minOf(maxWidth * .085f, 110.dp))
            Crossfade(game, animationSpec = tween(220)) { selected ->
                val seed = seeds.getValue(selected)
                Row(Modifier.fillMaxSize()) {
                    if (showRails) GameRail(selected, rail, seed)
                    GameMenu(selected, rooms.containsKey(selected), Modifier.weight(1f).fillMaxHeight()) {
                        showRoom = true
                    }
                    if (showRails) GameRail(selected, rail, seed.inv())
                }
            }
        }
    }

    if (showSettings) {
        AppearanceDialog(
            theme = theme,
            onThemeChange = onThemeChange,
            sparks = sparks,
            decorations = decorations,
            onSparks = { sparks = it },
            onDecorations = { decorations = it },
            onClose = { showSettings = false },
        )
    }
    if (showRoom) {
        RoomDialog(rooms[game] ?: RoomDraft(), onClose = { showRoom = false }) {
            rooms[game] = it
            showRoom = false
        }
    }
}

private fun Modifier.landscapeFade(background: Color, light: Boolean, titleStart: Float): Modifier {
    val clear = background.copy(alpha = 0f)
    val sides = if (light) {
        Brush.horizontalGradient(
            0f to background, .01f to background.copy(.72f), .03f to background.copy(.18f),
            .055f to clear, .945f to clear,
            .97f to background.copy(.18f), .99f to background.copy(.72f), 1f to background,
        )
    } else {
        Brush.horizontalGradient(
            0f to background, .025f to background.copy(.88f), .08f to background.copy(.28f),
            .14f to clear, .86f to clear,
            .92f to background.copy(.28f), .975f to background.copy(.88f), 1f to background,
        )
    }
    val vertical = if (light) {
        // Keep the landscape in full color until the title, even when the window is short.
        Brush.verticalGradient(
            0f to background, .015f to background.copy(.66f), .045f to background.copy(.15f), .075f to clear,
            titleStart + .05f to clear, titleStart + .16f to background.copy(.22f),
            titleStart + .31f to background.copy(.87f), titleStart + .39f to background,
        )
    } else {
        Brush.verticalGradient(
            0f to background, .035f to background.copy(.88f), .11f to background.copy(.25f),
            .18f to clear, .25f to clear, .62f to background.copy(.74f), 1f to background,
        )
    }
    return background(sides).background(vertical)
}

private fun Modifier.titleGlow(color: Color) = drawBehind {
    if (size.isEmpty()) return@drawBehind
    val radius = size.height * .98f
    val halo = Brush.radialGradient(
        0f to color.copy(.48f), .62f to color.copy(.36f), 1f to color.copy(0f),
        center = center, radius = radius,
    )
    scale(scaleX = (size.width * .78f + 36.dp.toPx()) / radius, scaleY = 1f) {
        drawCircle(halo, radius)
    }
}

@Composable
private fun GameMenu(game: Game, configured: Boolean, modifier: Modifier, onSetup: () -> Unit) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val compact = maxHeight < 420.dp || maxWidth < 480.dp
        val backdrop = MaterialTheme.colorScheme.background
        val light = backdrop.luminance() > .5f
        val normalSpace = maxHeight * if (compact) .35f else .46f
        val topSpace = if (light) {
            val controls = if (compact) 150.dp else 226.dp
            (maxHeight - controls).coerceIn(normalSpace, maxHeight * .56f)
        } else normalSpace
        Image(game.landscape, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alignment = Alignment.TopCenter)
        val titleStart = topSpace / maxHeight.coerceAtLeast(1.dp)
        Box(Modifier.matchParentSize().landscapeFade(backdrop, light, titleStart))
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(topSpace))
            Text(
                game.title, color = MaterialTheme.colorScheme.onBackground, maxLines = 1,
                modifier = if (light) Modifier.titleGlow(backdrop) else Modifier,
                autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = if (compact) 38.sp else 68.sp),
                style = TextStyle(
                    fontWeight = FontWeight.Black,
                    letterSpacing = if (compact) (-1).sp else (-2).sp,
                    shadow = Shadow(backdrop, blurRadius = if (light) 10f else 20f),
                ),
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.size(28.dp, 1.dp).background(Gold))
                Text(
                    game.caption, color = MaterialTheme.colorScheme.primary,
                    style = LocalTextStyle.current.copy(shadow = if (light) Shadow(backdrop, blurRadius = 4f) else null),
                    fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 3.sp,
                )
                Spacer(Modifier.size(28.dp, 1.dp).background(Gold))
            }
            Spacer(Modifier.height(if (compact) 16.dp else 34.dp))
            FilledTonalButton(
                onClick = onSetup, modifier = Modifier.height(if (compact) 44.dp else 54.dp),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    if (configured) "Изменить настройки" else "Настроить комнату",
                    fontWeight = FontWeight.Bold, fontSize = 16.sp,
                )
                Spacer(Modifier.width(20.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(20.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
