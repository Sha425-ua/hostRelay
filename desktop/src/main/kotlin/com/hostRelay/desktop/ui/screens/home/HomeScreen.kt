package com.hostRelay.desktop.ui.screens.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostRelay.desktop.ui.components.GrassBlock
import com.hostRelay.desktop.ui.components.LauncherHeader
import com.hostRelay.desktop.ui.components.MinecraftRail
import com.hostRelay.desktop.ui.theme.DividerColor
import com.hostRelay.desktop.ui.theme.Gold
import org.jetbrains.skia.Image
import kotlin.random.Random

private enum class Game(val title: String, val background: String) {
    Minecraft("Minecraft", "/minecraft-valley.png"),
}

@Composable
fun HomeScreen() {
    var game by remember { mutableStateOf(Game.Minecraft) }
    var seed by remember { mutableIntStateOf(Random.nextInt()) }
    var sparks by remember { mutableStateOf(true) }
    var decorations by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var showRoom by remember { mutableStateOf(false) }
    var room by remember { mutableStateOf(RoomDraft()) }

    Column(Modifier.fillMaxSize()) {
        LauncherHeader(sparks) { showSettings = true }
        HorizontalDivider(color = DividerColor)
        GameTabs(game) {
            game = it
            seed++
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val showRails = decorations && maxWidth >= 360.dp
            val rail = Modifier.fillMaxHeight().width(minOf(maxWidth * .085f, 110.dp))
            Row(Modifier.fillMaxSize()) {
                if (showRails) MinecraftRail(rail, seed)
                GameMenu(game, room, Modifier.weight(1f).fillMaxHeight()) { showRoom = true }
                if (showRails) MinecraftRail(rail, seed.inv())
            }
        }
    }

    if (showSettings) {
        AppearanceDialog(sparks, decorations, { sparks = it }, { decorations = it }) {
            showSettings = false
        }
    }
    if (showRoom) {
        RoomDialog(room, onClose = { showRoom = false }) {
            room = it
            showRoom = false
        }
    }
}

@Composable
private fun GameTabs(current: Game, onSelect: (Game) -> Unit) {
    val scroll = rememberScrollState()
    Row(
        Modifier.fillMaxWidth().height(60.dp)
            .pointerInput(scroll) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.type != PointerEventType.Scroll) continue
                        val change = event.changes.first()
                        val delta = change.scrollDelta
                        if (delta.x == 0f && scroll.dispatchRawDelta(delta.y * 52.dp.toPx()) != 0f) {
                            change.consume()
                        }
                    }
                }
            }
            .horizontalScroll(scroll).selectableGroup(),
    ) {
        Game.entries.forEach { game ->
            val selected = game == current
            Box(
                Modifier.fillMaxHeight()
                    .selectable(selected, role = Role.Tab) { onSelect(game) }
                    .background(Brush.verticalGradient(listOf(
                        Color.Transparent, if (selected) Gold.copy(.13f) else Color.Transparent,
                    ))),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    Modifier.padding(horizontal = 30.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(game.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    when (game) {
                        Game.Minecraft -> GrassBlock()
                    }
                }
                if (selected) {
                    Box(Modifier.matchParentSize(), contentAlignment = Alignment.BottomCenter) {
                        Spacer(Modifier.fillMaxWidth().height(3.dp).background(Gold))
                    }
                }
            }
            VerticalDivider(color = DividerColor)
        }
    }
}

@Composable
private fun GameMenu(game: Game, room: RoomDraft, modifier: Modifier, onSetup: () -> Unit) {
    val landscape = remember(game) {
        val bytes = requireNotNull(Game::class.java.getResourceAsStream(game.background)).use { it.readBytes() }
        Image.makeFromEncoded(bytes).use { it.toComposeImageBitmap() }
    }
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val compact = maxHeight < 420.dp || maxWidth < 480.dp
        val topSpace = maxHeight * if (compact) .35f else .46f
        Image(landscape, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alignment = Alignment.TopCenter)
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
                game.title, color = Color.White, maxLines = 1,
                style = TextStyle(
                    fontSize = if (compact) 38.sp else 68.sp, fontWeight = FontWeight.Black,
                    letterSpacing = if (compact) (-1).sp else (-2).sp,
                    shadow = Shadow(Color.Black, blurRadius = 20f),
                ),
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.size(28.dp, 1.dp).background(Gold))
                Text("JAVA EDITION", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 3.sp)
                Spacer(Modifier.size(28.dp, 1.dp).background(Gold))
            }
            Spacer(Modifier.height(if (compact) 16.dp else 34.dp))
            Button(
                onClick = onSetup, modifier = Modifier.height(if (compact) 44.dp else 54.dp),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    if (room.nickname.isEmpty()) "Настроить комнату" else "Изменить настройки",
                    fontWeight = FontWeight.Bold, fontSize = 16.sp,
                )
                Spacer(Modifier.width(20.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(20.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
