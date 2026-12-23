package com.hostRelay.desktop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostRelay.desktop.ui.games.Game
import com.hostRelay.desktop.ui.theme.DividerColor
import com.hostRelay.desktop.ui.theme.Gold
import kotlinx.coroutines.launch

@Composable
internal fun GameTabs(current: Game, onSelect: (Game) -> Unit) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    BoxWithConstraints(Modifier.fillMaxWidth().height(60.dp)) {
        val games = Game.entries
        val density = LocalDensity.current
        val minTab = with(density) { 184.dp.roundToPx() }
        val arrowWidth = 48.dp
        val overflow = games.size * minTab > constraints.maxWidth
        val controls = if (overflow) with(density) { 2 * arrowWidth.roundToPx() } else 0
        val available = (constraints.maxWidth - controls).coerceAtLeast(minTab)
        val visibleCount = (available / minTab).coerceIn(1, games.size)
        val tabPx = available / visibleCount
        val tabWidth = with(density) { tabPx.toDp() }

        // Reveal a partially visible selection without snapping back during wheel scrolling.
        LaunchedEffect(current, tabPx, scroll.viewportSize) {
            val left = current.ordinal * tabPx
            val right = left + tabPx
            if (scroll.viewportSize > 0) {
                when {
                    left < scroll.value -> scroll.animateScrollTo(left)
                    right > scroll.value + scroll.viewportSize -> scroll.animateScrollTo(right - scroll.viewportSize)
                }
            }
        }
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            if (overflow) {
                IconButton(
                    modifier = Modifier.size(arrowWidth),
                    onClick = { scope.launch { scroll.animateScrollTo((scroll.value - 1) / tabPx * tabPx) } },
                    enabled = scroll.canScrollBackward,
                ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Прокрутить игры влево") }
            }
            Row(
                Modifier.weight(1f).fillMaxHeight()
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
                games.forEach { game ->
                    GameTab(game, game == current, Modifier.width(tabWidth)) { onSelect(game) }
                }
            }
            if (overflow) {
                IconButton(
                    modifier = Modifier.size(arrowWidth),
                    onClick = { scope.launch { scroll.animateScrollTo((scroll.value / tabPx + 1) * tabPx) } },
                    enabled = scroll.canScrollForward,
                ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Прокрутить игры вправо") }
            }
        }
    }
}

@Composable
private fun GameTab(game: Game, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.fillMaxHeight().selectable(selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            val tint = Brush.verticalGradient(listOf(Color.Transparent, Gold.copy(.13f)))
            Spacer(Modifier.matchParentSize().background(tint))
            Spacer(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(3.dp).background(Gold))
        }
        Row(
            Modifier.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                game.title, Modifier.weight(1f, fill = false), maxLines = 1,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 17.sp),
                fontWeight = FontWeight.Bold,
            )
            GameIcon(game)
        }
        VerticalDivider(Modifier.align(Alignment.CenterEnd), color = DividerColor)
    }
}
