package com.hostRelay.desktop.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostRelay.desktop.ui.theme.Gold
import com.hostRelay.desktop.ui.theme.ThemeMode

internal data class RoomDraft(val nickname: String = "", val gamePath: String = "")

@Composable
internal fun RoomDialog(room: RoomDraft, onClose: () -> Unit, onApply: (RoomDraft) -> Unit) {
    var nickname by remember { mutableStateOf(room.nickname) }
    var path by remember { mutableStateOf(room.gamePath) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Настройка комнаты") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("Пока можно заполнить данные на этот сеанс. Подключение к комнате ещё недоступно.")
                OutlinedTextField(
                    nickname, { nickname = it }, Modifier.fillMaxWidth(),
                    label = { Text("Никнейм") }, singleLine = true,
                )
                OutlinedTextField(
                    path, { path = it }, Modifier.fillMaxWidth(),
                    label = { Text("Путь к папке игры") }, singleLine = true,
                )
            }
        },
        confirmButton = {
            FilledTonalButton(
                onClick = { onApply(RoomDraft(nickname.trim(), path.trim())) },
                enabled = nickname.isNotBlank() && path.isNotBlank(),
            ) { Text("Применить") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Отмена") } },
    )
}

@Composable
internal fun AppearanceDialog(
    theme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    sparks: Boolean,
    decorations: Boolean,
    onSparks: (Boolean) -> Unit,
    onDecorations: (Boolean) -> Unit,
    onClose: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Интерфейс") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Тема оформления", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                ThemeSelector(theme, onThemeChange)
                Spacer(Modifier.height(16.dp))
                val switchColors = SwitchDefaults.colors(checkedTrackColor = Gold, checkedThumbColor = Color.Black)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Частицы вокруг названия", Modifier.weight(1f))
                    Switch(sparks, onSparks, colors = switchColors)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Боковые колонки", Modifier.weight(1f))
                    Switch(decorations, onDecorations, colors = switchColors)
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Готово") } },
    )
}

@Composable
private fun ThemeSelector(current: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeMode.entries.forEach { mode ->
            val selected = mode == current
            Column(
                Modifier.weight(1f)
                    .clip(shape)
                    .background(if (selected) Gold.copy(.14f) else Color.Transparent)
                    .border(
                        if (selected) 2.dp else 1.dp,
                        if (selected) Gold else MaterialTheme.colorScheme.outlineVariant,
                        shape,
                    )
                    .selectable(selected, role = Role.RadioButton) { onSelect(mode) }
                    .padding(horizontal = 4.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Canvas(Modifier.size(22.dp)) {
                    drawCircle(if (mode == ThemeMode.Dark) Color.Black else Color.White)
                    if (mode == ThemeMode.System) drawArc(Color.Black, -90f, 180f, useCenter = true)
                    drawCircle(Color.Gray, style = Stroke(1.dp.toPx()))
                }
                Text(
                    mode.label, maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}
