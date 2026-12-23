package com.hostRelay.desktop.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.hostRelay.desktop.ui.games.Game
import com.hostRelay.desktop.ui.games.Sprite
import kotlin.math.round
import kotlin.random.Random

@Composable
internal fun GameRail(game: Game, modifier: Modifier, seed: Int) {
    val items = remember(game, seed) { game.items.shuffled(Random(seed)) }
    val offsets = remember(game, seed) { List(items.size) { Random.nextFloat() } }
    Canvas(modifier) {
        val count = (size.height / 110.dp.toPx()).toInt().coerceIn(1, items.size)
        val unit = minOf(2.6.dp.toPx(), size.width / 18, size.height / 15)
        repeat(count) { i ->
            val x = center.x + (if ((seed + i) % 2 == 0) 1 else -1) * size.width * .12f
            val y = size.height * (i + .3f + .4f * offsets[i]) / count
            drawItem(items[i], Offset(x, y), unit)
        }
    }
}

private fun DrawScope.drawItem(item: Sprite, at: Offset, unit: Float) {
    val origin = at - Offset(item.rows.first().length / 2f, item.rows.size / 2f) * unit
    item.rows.forEachIndexed { y, row ->
        row.forEachIndexed { x, pixel ->
            if (pixel != '.') {
                // Share exact pixel edges to avoid dark seams at fractional display scales.
                val left = round(origin.x + x * unit)
                val top = round(origin.y + y * unit)
                val right = round(origin.x + (x + 1) * unit)
                val bottom = round(origin.y + (y + 1) * unit)
                drawRect(item.palette[pixel.digitToInt()], Offset(left, top), Size(right - left, bottom - top))
            }
        }
    }
}

@Composable
internal fun GameIcon(game: Game) {
    Canvas(Modifier.size(28.dp)) {
        val icon = game.icon
        drawItem(icon, center, size.width / maxOf(icon.rows.size, icon.rows.first().length))
    }
}
