package com.example.psysupport.ui.screens.notes

import com.example.psysupport.data.safety.TriggerWords
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.data.notes.Note
import com.example.psysupport.data.notes.NoteStore
import com.example.psysupport.ui.components.AppCard
import com.example.psysupport.ui.theme.Crisis
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

/** «Мои заметки»: личный дневник состояния. Хранится только на устройстве. */
@Composable
fun NotesScreen(onTrigger: () -> Unit) {
    val context = LocalContext.current
    val store = remember { NoteStore(context) }
    var notes by remember { mutableStateOf(store.loadAll()) }
    // null: диалог закрыт; Note с id = 0: новая заметка; иначе редактирование
    var editing by remember { mutableStateOf<Note?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (notes.isEmpty()) {
            Text(
                "Здесь пока пусто. Заметки видишь только ты. Нажми «+», чтобы записать мысль или событие дня.",
                modifier = Modifier.padding(16.dp),
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
            items(notes, key = { it.id }) { note ->
                AppCard(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { editing = note }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "${MoodTime.dateOf(note.timestamp)}, ${MoodTime.timeOf(note.timestamp)}",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            note.text,
                            color = TextMain,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { editing = Note(id = 0L, text = "", timestamp = 0L) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = Primary,
            contentColor = Color.White
        ) {
            Text("+", fontSize = 28.sp)
        }
    }

    editing?.let { note ->
        NoteDialog(
            note = note,
            onDismiss = { editing = null },
            onSave = { text ->
                val now = System.currentTimeMillis()
                store.save(
                    if (note.id == 0L) Note(id = now, text = text, timestamp = now)
                    else note.copy(text = text)
                )
                notes = store.loadAll()
                editing = null
                if (TriggerWords.found(text)) onTrigger()
            },
            onDelete = {
                store.delete(note.id)
                notes = store.loadAll()
                editing = null
            }
        )
    }
}

@Composable
private fun NoteDialog(
    note: Note,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: () -> Unit
) {
    var text by remember { mutableStateOf(note.text) }
    var confirmDelete by remember { mutableStateOf(false) }
    val isNew = note.id == 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(if (isNew) "Новая заметка" else "Заметка", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    placeholder = { Text("О чём хочется написать?", color = Color(0xFF9AA6A8)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = Line
                    )
                )
                if (!isNew) {
                    TextButton(onClick = { if (confirmDelete) onDelete() else confirmDelete = true }) {
                        Text(if (confirmDelete) "Точно удалить?" else "Удалить заметку", color = Crisis)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(text.trim()) }, enabled = text.isNotBlank()) {
                Text("Сохранить", color = if (text.isNotBlank()) PrimaryDark else TextSecondary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена", color = TextSecondary) }
        }
    )
}
