package com.example.psysupport.ui.screens.exercises

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.psysupport.data.exercises.Exercise
import com.example.psysupport.data.exercises.ExerciseCatalog
import com.example.psysupport.data.exercises.ExerciseRun
import com.example.psysupport.data.exercises.ExerciseStore
import com.example.psysupport.data.exercises.RunStatus
import com.example.psysupport.data.mood.MoodLabels
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.ui.components.AppChip
import com.example.psysupport.ui.components.MoodFace
import com.example.psysupport.ui.theme.Bg
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.Ok
import com.example.psysupport.ui.theme.OkDark
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.Sand
import com.example.psysupport.ui.theme.SandDark
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

/**
 * Раздел «Упражнения»: каталог и архив.
 * Вкладки «Сегодня» и «Активные» из макета появятся вместе с назначениями от специалиста.
 */
@Composable
fun ExercisesScreen(
    onOpenBreathing: () -> Unit,
    onOpenExercise: (exerciseId: String) -> Unit,
    onOpenRun: (runId: Long) -> Unit,
    onRateRun: (runId: Long) -> Unit
) {
    val context = LocalContext.current
    // Экран пересоздаётся при возврате с упражнения, поэтому записи читаются заново
    val runs = remember { ExerciseStore(context).loadAll() }
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        TabsRow(selected = tab, labels = listOf("Каталог", "Архив"), onSelect = { tab = it })
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (tab == 0) {
                BreathingCard(onOpenBreathing)
                Spacer(Modifier.height(16.dp))
                ExerciseCatalog.all.forEach { exercise ->
                    val latest = runs.filter { it.exerciseId == exercise.id }.maxByOrNull { it.timestamp }
                    ExerciseCard(
                        exercise = exercise,
                        latest = latest,
                        onClick = {
                            if (latest != null && latest.status == RunStatus.DONE && latest.moodAfter == null) {
                                onRateRun(latest.id)
                            } else {
                                onOpenExercise(exercise.id)
                            }
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                }
            } else {
                val history = runs.sortedByDescending { it.timestamp }
                if (history.isEmpty()) {
                    Text(
                        "Здесь появятся пройденные упражнения. Свои ответы и оценку после упражнения можно будет перечитать.",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                }
                history.forEach { run ->
                    ArchiveRow(run, onOpenRun, onRateRun)
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun TabsRow(selected: Int, labels: List<String>, onSelect: (Int) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth()) {
            labels.forEachIndexed { i, label ->
                val on = i == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(i) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        label,
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = if (on) PrimaryDark else TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(if (on) Primary else Color.Transparent)
                    )
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Line)
        )
    }
}

/** «Подышать вместе» всегда под рукой, как в макете. */
@Composable
private fun BreathingCard(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PrimarySoft
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Text("≈", color = PrimaryDark, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(Modifier.padding(start = 12.dp)) {
                Text("Подышать вместе", color = PrimaryDark, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Дыхательное упражнение, 3 минуты", color = PrimaryDark, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ExerciseCard(exercise: Exercise, latest: ExerciseRun?, onClick: () -> Unit) {
    val (bg, fg) = toneColors(exercise.tone)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Line)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(exercise.glyph, color = fg, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(exercise.title, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(exercise.meta, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            StatusChip(latest)
        }
    }
}

/** Статус по последнему прохождению: новое, пропущено, нужно оценить состояние, выполнено. */
@Composable
private fun StatusChip(latest: ExerciseRun?) {
    val (label, bg, fg) = when {
        latest == null -> Triple("Новое", Lav, LavDark)
        latest.status == RunStatus.SKIPPED -> Triple("Пропущено", Bg, TextSecondary)
        latest.moodAfter == null -> Triple("Оцени состояние", Sand, SandDark)
        else -> Triple("Выполнено", Ok, OkDark)
    }
    AppChip(label = label, containerColor = bg, contentColor = fg, height = 24.dp, fontSize = 11.sp, horizontalPadding = 10.dp)
}

@Composable
private fun ArchiveRow(run: ExerciseRun, onOpenRun: (Long) -> Unit, onRateRun: (Long) -> Unit) {
    val exercise = ExerciseCatalog.byId(run.exerciseId)
    val title = exercise?.title ?: "Упражнение"
    val clickable = run.status == RunStatus.DONE
    val whenText = "${MoodTime.dateOf(run.timestamp)}, ${MoodTime.timeOf(run.timestamp)}"

    Surface(
        onClick = {
            if (run.moodAfter == null) onRateRun(run.id) else onOpenRun(run.id)
        },
        enabled = clickable,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Line)
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(2.dp))
                    Text(whenText, color = TextSecondary, fontSize = 12.sp)
                }
                StatusChip(run)
            }
            if (run.status == RunStatus.SKIPPED) {
                Spacer(Modifier.height(8.dp))
                val extra = if (run.skipComment.isBlank()) "" else ": ${run.skipComment}"
                Text("Причина: ${run.skipReason}$extra", color = TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
            } else if (run.moodAfter != null) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MoodFace(level = run.moodAfter - 1, size = 28.dp)
                    Column(Modifier.padding(start = 10.dp)) {
                        Text("После: ${MoodLabels[run.moodAfter - 1]}", color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        if (run.noteAfter.isNotBlank()) {
                            Text(
                                run.noteAfter,
                                color = TextSecondary,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Text("Осталось оценить, как ты себя чувствуешь после.", color = SandDark, fontSize = 13.sp)
            }
        }
    }
}
