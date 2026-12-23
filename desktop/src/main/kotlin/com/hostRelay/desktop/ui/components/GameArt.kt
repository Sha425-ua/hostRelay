package com.hostRelay.desktop.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import kotlin.math.round
import kotlin.random.Random

// The same five shades are available to each sprite: highlights, midtone, shadow and two wood tones.
private class Sprite(light: Color, mid: Color, dark: Color, vararg val rows: String) {
    val palette = listOf(Color.Transparent, light, mid, dark, Color(0xFFC68958), Color(0xFF77442D))
}

private val minecraftItems = listOf(
    // Pickaxe
    Sprite(
        Color(0xFFC5FFF1), Color(0xFF36E9CB), Color(0xFF078E94),
        "...11122...", "....32222..", "......3222.", "......4532.", ".....45..23",
        "....45...23", "...45....23", "..45......3", ".45........", "45.........", "5..........",
    ),
    // Sword
    Sprite(
        Color(0xFFF9EFFF), Color(0xFFC196FF), Color(0xFF8853DD),
        "........112", ".......1123", "......1123.", ".....1123..", "....1123...",
        ".2.1123....", ".32123.....", "..322......", ".45323.....", "45..33.....", "5..........",
    ),
    // Heart
    Sprite(
        Color(0xFFFFB8C2), Color(0xFFFF3F59), Color(0xFFBE1D42),
        ".222...222.", "21122.22223", "21222222223", "22222222223", ".222222223.",
        "..2222223..", "...22223...", "....223....", ".....3.....",
    ),
    // Diamond
    Sprite(
        Color(0xFFE0FCFF), Color(0xFF5FD6FF), Color(0xFF3682F0),
        "..1111122..", ".121112222.", "12211222223", "11111122223", ".212222323.",
        "..2122323..", "...21233...", "....223....", ".....3.....",
    ),
    // Spruce
    Sprite(
        Color(0xFF9BF9A4), Color(0xFF32C684), Color(0xFF0D8067),
        ".....1.....", "....122....", "...11223...", "....223....", "..1122223..",
        "...22333...", ".112222233.", "12222223333", "....445....", "....455....",
    ),
)

private val grassBlock = Sprite(
    Color(0xFFA6E264), Color(0xFF64BF46), Color(0xFF378138),
    ".......11.......", ".....111211.....", "...1122111122...", ".11121112212222.",
    "1221122112222223", "2212211222223333", "2222211222333233", "3222222233333335",
    "4323222233353535", "5434233235355455", "4454354335545555", ".45434453555545.",
    "...4544455545...", ".....454555.....", ".......45.......",
)

@Composable
fun MinecraftRail(modifier: Modifier, seed: Int) {
    val items = remember(seed) { minecraftItems.shuffled(Random(seed)) }
    val offsets = remember(seed) { List(items.size) { Random.nextFloat() } }
    Canvas(modifier) {
        val step = 14.dp.toPx()
        val columns = (size.width / step).toInt()
        val rows = (size.height / step).toInt()
        val left = (size.width - (columns - 1) * step) / 2
        val top = (size.height - (rows - 1) * step) / 2
        for (x in 0 until columns) {
            for (y in 0 until rows) {
                drawCircle(Color(0xFF393730), 1.dp.toPx(), Offset(left + x * step, top + y * step))
            }
        }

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
fun GrassBlock() {
    Canvas(Modifier.size(28.dp)) {
        drawItem(grassBlock, center, size.width / grassBlock.rows.first().length)
    }
}
