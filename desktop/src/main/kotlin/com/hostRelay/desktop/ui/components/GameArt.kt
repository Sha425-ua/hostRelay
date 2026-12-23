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
import com.hostRelay.desktop.ui.theme.Gold
import kotlin.random.Random

// Pixel silhouettes on an 11 x 11 grid.
private val minecraftItems = listOf(
    listOf(
        "...#####...", "......###..", ".......###.", "......##.#.", ".....##..#.",
        "....##...#.", "...##......", "..##.......", ".##........", "##.........",
    ),
    listOf(
        "........###", ".......####", "......####.", ".....####..", "....####...",
        ".#.####....", ".#####.....", "..###......", ".#####.....", "##..##.....",
    ),
    listOf(
        "...........", ".###...###.", "#####.#####", "###########", "###########",
        ".#########.", "..#######..", "...#####...", "....###....", ".....#.....",
    ),
    listOf(
        "..#######..", ".##..#..##.", "##..###..##", "###########", ".##.#.#.##.",
        "..##.#.##..", "...#####...", "....###....", ".....#.....",
    ),
    listOf(
        ".....#.....", "....###....", "...#####...", "....###....", "..#######..",
        "...#####...", ".#########.", "###########", "....###....", "....###....",
    ),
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

private fun DrawScope.drawItem(item: List<String>, at: Offset, unit: Float) {
    item.forEachIndexed { y, row ->
        row.forEachIndexed { x, pixel ->
            if (pixel == '#') {
                drawRect(Gold, at + Offset((x - 5.5f) * unit, (y - 5f) * unit), Size(unit * .92f, unit * .92f))
            }
        }
    }
}

@Composable
fun GrassBlock() {
    val pixels = listOf(
        "111221112121", "212111211122", "222212221212", "322222322222",
        "432332432324", "343432343343", "534343454435", "443544343534",
        "345334533443", "533443445334", "344534334453", "435344533434",
    )
    val colors = listOf(Color.Transparent, Gold, Color(0xFFECAE1D), Color(0xFFAB7340), Color(0xFF774929), Color(0xFF59321F))
    Canvas(Modifier.size(24.dp)) {
        val unit = size.width / pixels.size
        pixels.forEachIndexed { y, row ->
            row.forEachIndexed { x, code ->
                drawRect(colors[code.digitToInt()], Offset(x * unit, y * unit), Size(unit, unit))
            }
        }
    }
}
