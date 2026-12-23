package com.hostRelay.desktop.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
            Button(
                onClick = { onApply(RoomDraft(nickname.trim(), path.trim())) },
                enabled = nickname.isNotBlank() && path.isNotBlank(),
            ) { Text("Применить") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Отмена") } },
    )
}

@Composable
internal fun AppearanceDialog(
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Частицы вокруг названия", Modifier.weight(1f))
                    Switch(sparks, onSparks)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Боковые колонки", Modifier.weight(1f))
                    Switch(decorations, onDecorations)
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Готово") } },
    )
}
