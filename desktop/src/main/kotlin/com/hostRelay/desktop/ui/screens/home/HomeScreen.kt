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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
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

@Composable
private fun GameMenu(game: Game, configured: Boolean, modifier: Modifier, onSetup: () -> Unit) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val compact = maxHeight < 420.dp || maxWidth < 480.dp
        val topSpace = maxHeight * if (compact) .35f else .46f
        Image(game.landscape, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alignment = Alignment.TopCenter)
        val backdrop = MaterialTheme.colorScheme.background
        val clear = backdrop.copy(alpha = 0f)
        Box(
            Modifier.matchParentSize()
                .background(Brush.horizontalGradient(
                    0f to backdrop, .025f to backdrop.copy(.88f), .08f to backdrop.copy(.28f),
                    .14f to clear, .86f to clear,
                    .92f to backdrop.copy(.28f), .975f to backdrop.copy(.88f), 1f to backdrop,
                ))
                .background(Brush.verticalGradient(
                    0f to backdrop, .035f to backdrop.copy(.88f), .11f to backdrop.copy(.25f),
                    .18f to clear, .25f to clear, .62f to backdrop.copy(.74f), 1f to backdrop,
                )),
        )
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(topSpace))
            Text(
                game.title, color = MaterialTheme.colorScheme.onBackground, maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = if (compact) 38.sp else 68.sp),
                style = TextStyle(
                    fontWeight = FontWeight.Black,
                    letterSpacing = if (compact) (-1).sp else (-2).sp,
                    shadow = Shadow(backdrop, blurRadius = 20f),
                ),
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.size(28.dp, 1.dp).background(Gold))
                Text(
                    game.caption, color = MaterialTheme.colorScheme.primary,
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
