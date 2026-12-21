package com.example.psysupport.ui.screens.exercises

import com.example.psysupport.data.safety.TriggerWords
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.exercises.ExerciseCatalog
import com.example.psysupport.data.exercises.ExerciseStore
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppChip
import com.example.psysupport.ui.components.MoodRow
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

/**
 * Оценка после упражнения: смайлик обязателен, заметка по желанию.
 * Это отдельная отметка, она не смешивается с дневной и вечерней отметками настроения.
 * Системная «назад» здесь отключена: оценку нужно сохранить, «Помощь» в верхней панели остаётся доступной.
 */
@Composable
fun AfterExerciseScreen(runId: Long, onDone: () -> Unit, onTrigger: () -> Unit) {
    val context = LocalContext.current
    val store = remember { ExerciseStore(context) }
    val run = remember(runId) { store.find(runId) }

    if (run == null) {
        LaunchedEffect(Unit) { onDone() }
        return
    }
    BackHandler { /* оценка обязательна */ }

    val title = ExerciseCatalog.byId(run.exerciseId)?.title.orEmpty()
    var score by rememberSaveable { mutableIntStateOf(run.moodAfter ?: 0) }
    var note by rememberSaveable { mutableStateOf(run.noteAfter) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (title.isNotBlank()) {
                AppChip(
                    label = title,
                    containerColor = Lav,
                    contentColor = LavDark,
                    height = 28.dp,
                    fontSize = 12.sp,
                    horizontalPadding = 12.dp
                )
                Spacer(Modifier.height(12.dp))
            }
            Text("Упражнение завершено", color = TextMain, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Спасибо, что нашёл(а) время. Как ты себя чувствуешь сейчас?",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
            Spacer(Modifier.height(24.dp))
            MoodRow(
                selected = if (score > 0) score - 1 else null,
                faceSize = 56.dp,
                modifier = Modifier.padding(horizontal = 16.dp),
                showLabels = true,
                onSelect = { score = it + 1 }
            )
            Spacer(Modifier.height(28.dp))
            Text("Заметка (обязательно)", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                placeholder = { Text("Что ты почувствовал(а)?", color = Color(0xFF9AA6A8)) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = Line
                )
            )
        }
        AppButton(
            text = "Готово",
            onClick = {
                store.save(run.copy(moodAfter = score, noteAfter = note.trim()))
                onDone()
                if (TriggerWords.found(note)) onTrigger()
            },
            enabled = score > 0 && note.isNotBlank(),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        )
    }
}
