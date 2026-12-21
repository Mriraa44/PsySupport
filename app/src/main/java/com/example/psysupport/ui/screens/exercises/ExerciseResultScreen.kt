package com.example.psysupport.ui.screens.exercises

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.exercises.ExerciseCatalog
import com.example.psysupport.data.exercises.ExerciseStore
import com.example.psysupport.data.exercises.RunStatus
import com.example.psysupport.data.mood.MoodLabels
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.ui.components.AppCard
import com.example.psysupport.ui.components.MoodFace
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

/** Просмотр пройденного упражнения из архива: свои ответы и оценка после. */
@Composable
fun ExerciseResultScreen(runId: Long, onClose: () -> Unit, onOpenHelp: () -> Unit) {
    val context = LocalContext.current
    val store = remember { ExerciseStore(context) }
    val run = remember(runId) { store.find(runId) }
    val exercise = remember(runId) { run?.let { ExerciseCatalog.byId(it.exerciseId) } }

    if (run == null || exercise == null) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    // для сравнения дней берём только то, что было пройдено раньше этого прохождения
    val earlier = remember(runId) {
        store.loadAll().filter {
            it.exerciseId == exercise.id && it.status == RunStatus.DONE && it.timestamp < run.timestamp
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(exercise.title, color = TextMain, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            "${MoodTime.dateOf(run.timestamp)}, ${MoodTime.timeOf(run.timestamp)}",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(16.dp))

        if (run.moodAfter != null) {
            AppCard {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoodFace(level = run.moodAfter - 1, size = 40.dp)
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            "После упражнения: ${MoodLabels[run.moodAfter - 1]}",
                            color = TextMain,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (run.noteAfter.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(run.noteAfter, color = TextSecondary, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        ExerciseSummary(exercise, run.answers, earlier, onOpenHelp)
        Spacer(Modifier.height(16.dp))
    }
}
