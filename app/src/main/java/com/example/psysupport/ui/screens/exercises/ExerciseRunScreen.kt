package com.example.psysupport.ui.screens.exercises

import com.example.psysupport.data.safety.TriggerWords
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.exercises.Answers
import com.example.psysupport.data.exercises.Exercise
import com.example.psysupport.data.exercises.ExerciseCatalog
import com.example.psysupport.data.exercises.ExerciseRun
import com.example.psysupport.data.exercises.ExerciseStore
import com.example.psysupport.data.exercises.RunStatus
import com.example.psysupport.data.exercises.Step
import com.example.psysupport.data.exercises.expandedSteps
import com.example.psysupport.data.exercises.isStepComplete
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppButtonStyle
import com.example.psysupport.ui.components.HelpButton
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary
import org.json.JSONArray
import org.json.JSONObject

/** Сохранение ответов при повороте экрана и пересоздании процесса. */
private val AnswersSaver = Saver<Answers, String>(
    save = { map ->
        val o = JSONObject()
        map.forEach { (k, v) -> o.put(k, JSONArray(v)) }
        o.toString()
    },
    restore = { json ->
        val o = JSONObject(json)
        val out = HashMap<String, List<String>>()
        o.keys().forEach { k ->
            val arr = o.getJSONArray(k)
            out[k] = List(arr.length()) { arr.getString(it) }
        }
        out
    }
)

/**
 * Прохождение упражнения: сначала экран-знакомство («что это и сколько займёт»),
 * затем шаги по одному вопросу на экран и итоговая карточка.
 * Свою шапку рисует сам, чтобы кнопка «назад» вела на шаг назад, а не выбрасывала из упражнения.
 */
@Composable
fun ExerciseRunScreen(
    exerciseId: String,
    onExit: () -> Unit,
    onSkip: () -> Unit,
    onFinished: (runId: Long) -> Unit,
    onOpenHelp: () -> Unit,
    onTrigger: () -> Unit
) {
    val exercise = remember(exerciseId) { ExerciseCatalog.byId(exerciseId) }
    if (exercise == null) {
        LaunchedEffect(Unit) { onExit() }
        return
    }

    val context = LocalContext.current
    val store = remember { ExerciseStore(context) }

    var index by rememberSaveable { mutableIntStateOf(-1) } // -1 = экран-знакомство
    var answers by rememberSaveable(stateSaver = AnswersSaver) { mutableStateOf<Answers>(emptyMap()) }
    var finished by rememberSaveable { mutableStateOf(false) }

    val steps = exercise.expandedSteps(answers)
    val safeIndex = index.coerceAtMost(steps.lastIndex)

    val goBack: () -> Unit = {
        if (index >= 0) {
            index -= 1
        } else {
            onExit()
        }
    }
    BackHandler(onBack = goBack)

    fun setAnswer(key: String, value: List<String>) {
        answers = answers + (key to value)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        RunHeader(title = exercise.title, onBack = goBack, onHelp = onOpenHelp)

        if (safeIndex < 0) {
            IntroContent(exercise = exercise, onStart = { index = 0 }, onSkip = onSkip)
        } else {
            val step = steps[safeIndex]
            val isLast = step is Step.Summary
            val history = remember { store.loadAll().filter { it.exerciseId == exercise.id && it.status == RunStatus.DONE } }

            StepProgress(current = safeIndex + 1, total = steps.size)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (!isLast) {
                    Text("Шаг ${safeIndex + 1} из ${steps.size - 1}", color = TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                }
                Text(step.title, color = TextMain, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)
                if (step.hint.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(step.hint, color = TextSecondary, fontSize = 14.sp, lineHeight = 21.sp)
                }
                Spacer(Modifier.height(20.dp))
                when (step) {
                    is Step.Entries -> EntriesStepContent(step, answers, ::setAnswer)
                    is Step.Fields -> FieldsStepContent(step, answers, ::setAnswer)
                    is Step.Choose -> ChooseStepContent(step, answers, ::setAnswer, onOpenHelp)
                    is Step.Summary -> ExerciseSummary(exercise, answers, history, onOpenHelp)
                }
                Spacer(Modifier.height(16.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (safeIndex > 0) {
                    AppButton(
                        text = "Назад",
                        onClick = { index = safeIndex - 1 },
                        style = AppButtonStyle.Outline,
                        modifier = Modifier.weight(1f)
                    )
                }
                AppButton(
                    text = if (isLast) "Завершить" else "Далее",
                    onClick = {
                        if (isLast) {
                            if (!finished) {
                                finished = true
                                val now = System.currentTimeMillis()
                                store.save(
                                    ExerciseRun(
                                        id = now,
                                        exerciseId = exercise.id,
                                        status = RunStatus.DONE,
                                        answers = answers,
                                        timestamp = now
                                    )
                                )
                                onFinished(now)
                            // проверяем всё, что написано в ответах; экран поддержки ложится поверх оценки
                            if (TriggerWords.found(*answers.values.flatten().toTypedArray())) onTrigger()
                            }
                        } else {
                            index = safeIndex + 1
                        }
                    },
                    enabled = isStepComplete(step, answers) && !finished,
                    modifier = Modifier.weight(if (safeIndex > 0) 1.4f else 1f)
                )
            }
        }
    }
}

@Composable
private fun RunHeader(title: String, onBack: () -> Unit, onHelp: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = TextMain)
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            color = TextMain,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        HelpButton(onClick = onHelp)
    }
}

@Composable
private fun StepProgress(current: Int, total: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(PrimarySoft)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(current.toFloat() / total)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Primary)
        )
    }
}

/** Экран перед стартом: что это, сколько займёт, кнопки «Начать» и «Не сегодня». */
@Composable
private fun IntroContent(exercise: Exercise, onStart: () -> Unit, onSkip: () -> Unit) {
    val (bg, fg) = toneColors(exercise.tone)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(exercise.glyph, color = fg, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(16.dp))
            Text(exercise.title, color = TextMain, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("${exercise.kind} · около ${exercise.minutes} минут", color = TextSecondary, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))
            Text(exercise.intro, color = TextMain, fontSize = 15.sp, lineHeight = 23.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                "Можно остановиться в любой момент. После упражнения я спрошу, как ты себя чувствуешь.",
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(16.dp))
        }
        AppButton(text = "Начать", onClick = onStart)
        TextButton(
            onClick = onSkip,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Text("Не сегодня", color = TextSecondary, fontSize = 15.sp)
        }
    }
}
