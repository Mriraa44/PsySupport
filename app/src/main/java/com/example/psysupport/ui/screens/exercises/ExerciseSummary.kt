package com.example.psysupport.ui.screens.exercises

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.exercises.Answers
import com.example.psysupport.data.exercises.CompassAreas
import com.example.psysupport.data.exercises.Exercise
import com.example.psysupport.data.exercises.ExerciseRun
import com.example.psysupport.data.exercises.GenericReframe
import com.example.psysupport.data.exercises.OTHER_MARK
import com.example.psysupport.data.exercises.SummaryKind
import com.example.psysupport.data.exercises.ThoughtCatalog
import com.example.psysupport.data.exercises.Weekdays
import com.example.psysupport.data.exercises.list
import com.example.psysupport.data.exercises.text
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppButtonStyle
import com.example.psysupport.ui.components.AppCard
import com.example.psysupport.ui.components.AppChip
import com.example.psysupport.ui.theme.Bg
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.MoodColors
import com.example.psysupport.ui.theme.Ok
import com.example.psysupport.ui.theme.OkDark
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.Sand
import com.example.psysupport.ui.theme.SandDark
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

/**
 * Итог упражнения. Один и тот же вид показывается в конце прохождения и в архиве.
 * [history] — прежние прохождения этого упражнения (для сравнения дней в эксперименте).
 */
@Composable
fun ExerciseSummary(
    exercise: Exercise,
    answers: Answers,
    history: List<ExerciseRun>,
    onOpenHelp: () -> Unit
) {
    when (exercise.summary) {
        SummaryKind.TWO_LISTS -> TwoListsSummary(answers)
        SummaryKind.COMPASS -> CompassSummary(answers)
        SummaryKind.BARRIERS -> BarriersSummary(answers)
        SummaryKind.EXPERIMENT -> ExperimentSummary(answers, history)
        SummaryKind.THOUGHT_CARDS -> ThoughtCardsSummary(answers, onOpenHelp)
        SummaryKind.CHAIN -> ChainSummary(answers)
    }
}

// ---------- общие куски ----------

@Composable
private fun ListCard(title: String, items: List<String>, bg: Color, fg: Color) {
    AppCard(containerColor = bg, bordered = false) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            if (items.isEmpty()) {
                Text("Пока пусто", color = TextSecondary, fontSize = 14.sp)
            }
            items.forEach {
                Text("•  $it", color = TextMain, fontSize = 15.sp, lineHeight = 22.sp)
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun TipCard(text: String) {
    AppCard(containerColor = PrimarySoft, bordered = false) {
        Text(
            text,
            modifier = Modifier.padding(16.dp),
            color = PrimaryDark,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )
    }
}

@Composable
private fun Arrow() {
    Text(
        "↓",
        modifier = Modifier.fillMaxWidth(),
        color = TextSecondary,
        fontSize = 22.sp,
        textAlign = TextAlign.Center
    )
}

// ---------- 1. Детектив настроения ----------

@Composable
private fun TwoListsSummary(a: Answers) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ListCard("Рядом с тяжёлым настроением", a.list("bad"), Lav, LavDark)
        ListCard("Рядом с хорошим настроением", a.list("good"), Ok, OkDark)
        TipCard(
            "Что с этим делать: попробуй на этой неделе добавить хотя бы одно занятие из светлого списка. " +
                "А если в тяжёлом есть то, на что можно повлиять (например, сон), начни с самого маленького шага."
        )
    }
}

// ---------- 2. Компас ценностей ----------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompassSummary(a: Answers) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CompassAreas.forEach { (id, title) ->
            val important = a.text("area_$id.important")
            val acts = listOf("act1", "act2", "act3").map { a.text("area_$id.$it") }.filter { it.isNotBlank() }
            if (important.isBlank() && acts.isEmpty()) return@forEach
            AppCard {
                Column(Modifier.padding(16.dp)) {
                    Text(title, color = PrimaryDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text("Мне важно", color = TextSecondary, fontSize = 12.sp)
                    Text(important, color = TextMain, fontSize = 15.sp, lineHeight = 22.sp)
                    if (acts.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("Что могу делать", color = TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            acts.forEach { AppChip(label = it, containerColor = PrimarySoft, contentColor = PrimaryDark) }
                        }
                    }
                }
            }
        }
        TipCard("Выбери одно занятие из компаса и найди для него время на этой неделе. Следующее упражнение поможет с препятствиями.")
    }
}

// ---------- 3. Препятствия ----------

@Composable
private fun BarriersSummary(a: Answers) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        a.list("acts").forEachIndexed { i, act ->
            AppCard {
                Column(Modifier.padding(16.dp)) {
                    Text(act, color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    BarrierRow("Мешает", a.text("details#$i.obstacle"), SandDark)
                    BarrierRow("Выход", a.text("details#$i.solution"), PrimaryDark)
                    BarrierRow("Что даст", a.text("details#$i.benefit"), OkDark)
                }
            }
        }
        TipCard(
            "Выбери одно занятие и сделай первый маленький шаг уже на этой неделе. " +
                "Если препятствия кажутся слишком большими, обсуди их со специалистом."
        )
    }
}

@Composable
private fun BarrierRow(label: String, value: String, color: Color) {
    if (value.isBlank()) return
    Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Text(value, color = TextMain, fontSize = 15.sp, lineHeight = 22.sp)
    Spacer(Modifier.height(8.dp))
}

// ---------- 4. Эксперимент недели ----------

private fun sudsColor(v: Int): Color = when {
    v <= 3 -> MoodColors[3]
    v <= 6 -> MoodColors[2]
    else -> MoodColors[0]
}

@Composable
private fun ExperimentSummary(a: Answers, history: List<ExerciseRun>) {
    val parts = listOf("morning" to "Утро", "lunch" to "Обед", "evening" to "Вечер")
    val rated = parts.mapNotNull { (id, name) ->
        a.text("$id.suds").toIntOrNull()?.let { Triple(name, it, a.text("$id.activity")) }
    }
    val day = a.text("day").ifBlank { "День" }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppCard {
            Column(Modifier.padding(16.dp)) {
                Text(day, color = PrimaryDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                parts.forEach { (id, name) ->
                    val activity = a.text("$id.activity")
                    val suds = a.text("$id.suds").toIntOrNull()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(name, color = TextSecondary, fontSize = 12.sp)
                            Text(
                                activity.ifBlank { "Без записи" },
                                color = if (activity.isBlank()) TextSecondary else TextMain,
                                fontSize = 15.sp
                            )
                        }
                        if (suds != null) {
                            AppChip(
                                label = "$suds из 10",
                                containerColor = sudsColor(suds),
                                contentColor = TextMain,
                                height = 28.dp,
                                fontSize = 12.sp,
                                horizontalPadding = 12.dp
                            )
                        }
                    }
                }
                val total = a.text("total.suds").toIntOrNull()
                if (total != null) {
                    Spacer(Modifier.height(8.dp))
                    Text("Весь день: $total из 10, ${scaleWord(total)}", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        val calmest = rated.minByOrNull { it.second }
        if (rated.size >= 2 && calmest != null) {
            val what = if (calmest.third.isBlank()) "" else ": «${calmest.third}»"
            TipCard("Самое спокойное время в этот день: ${calmest.first.lowercase()} (${calmest.second} из 10)$what. Подумай, что в нём помогало.")
        } else {
            TipCard("Чем больше дней ты запишешь, тем нагляднее будет видно, какие занятия делают день легче.")
        }

        WeekBars(a, history)
    }
}

/** Напряжение за день по дням недели: чем ниже столбик, тем спокойнее был день. */
@Composable
private fun WeekBars(current: Answers, history: List<ExerciseRun>) {
    val byDay = HashMap<Int, Int>()
    history.sortedBy { it.timestamp }.forEach { run ->
        val i = Weekdays.indexOf(run.answers.text("day"))
        val v = run.answers.text("total.suds").toIntOrNull()
        if (i >= 0 && v != null) byDay[i] = v
    }
    val ci = Weekdays.indexOf(current.text("day"))
    val cv = current.text("total.suds").toIntOrNull()
    if (ci >= 0 && cv != null) byDay[ci] = cv

    AppCard {
        Column(Modifier.padding(16.dp)) {
            Text("Напряжение по дням", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text("Чем ниже столбик, тем спокойнее был день", color = TextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MoodTime.WEEKDAYS_SHORT.forEachIndexed { i, label ->
                    val v = byDay[i]
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.height(90.dp), contentAlignment = Alignment.BottomCenter) {
                            Box(
                                Modifier
                                    .width(24.dp)
                                    .height(if (v == null) 4.dp else (v * 8 + 6).dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (v == null) Line else sudsColor(v))
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(label, color = TextSecondary, fontSize = 11.sp)
                        Text(v?.toString() ?: "", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

// ---------- 5. Ловец мыслей ----------

private data class CaughtThought(val text: String, val reframe: String, val sensitive: Boolean)

@Composable
private fun ThoughtCardsSummary(a: Answers, onOpenHelp: () -> Unit) {
    val picked = a.list("thoughts")
    val caught = buildList {
        ThoughtCatalog.filter { it.text in picked }.forEach { add(CaughtThought(it.text, it.reframe, it.sensitive)) }
        val other = a.text("thoughts.other").trim()
        if (OTHER_MARK in picked && other.isNotEmpty()) add(CaughtThought(other, GenericReframe, false))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (caught.isEmpty()) {
            TipCard("Мыслей-ловушек не отмечено. Если они появятся, возвращайся: карточки будут ждать.")
        } else {
            Text(
                "Поймано мыслей: ${caught.size}. Нажми на карточку, чтобы перевернуть её.",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            caught.forEach { FlipCard(it, onOpenHelp) }
            TipCard("Мысль — это не приговор и не факт. Заметить её вовремя и посмотреть с другой стороны уже помогает.")
        }
    }
}

@Composable
private fun FlipCard(thought: CaughtThought, onOpenHelp: () -> Unit) {
    var flipped by rememberSaveable(thought.text) { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(450),
        label = "flip"
    )
    val density = LocalDensity.current.density
    val front = rotation <= 90f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(18.dp))
            .background(if (front) Lav else Ok)
            .clickable { flipped = !flipped }
    ) {
        if (front) {
            Column(Modifier.padding(20.dp)) {
                Text("Мысль-ловушка", color = LavDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text("«${thought.text}»", color = TextMain, fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(12.dp))
                Text("Нажми, чтобы перевернуть", color = LavDark, fontSize = 12.sp)
            }
        } else {
            // обратная сторона зеркалится при повороте, поэтому разворачиваем её обратно
            Column(
                Modifier
                    .graphicsLayer { rotationY = 180f }
                    .padding(20.dp)
            ) {
                Text("Другой взгляд", color = OkDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(thought.reframe, color = TextMain, fontSize = 16.sp, lineHeight = 24.sp)
                if (thought.sensitive) {
                    Spacer(Modifier.height(14.dp))
                    AppButton(
                        text = "Открыть помощь",
                        onClick = onOpenHelp,
                        style = AppButtonStyle.Crisis,
                        height = 48.dp
                    )
                }
            }
        }
    }
}

// ---------- 6 и 7. Цепочка: ситуация, мысли, чувства, поведение ----------

@Composable
private fun ChainSummary(a: Answers) {
    Column {
        AppCard(containerColor = Sand, bordered = false) {
            Column(Modifier.padding(16.dp)) {
                Text("Ситуация", color = SandDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(a.text("sit.text"), color = TextMain, fontSize = 16.sp, lineHeight = 23.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
        Arrow()
        Spacer(Modifier.height(4.dp))
        // облако мыслей
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Lav)
                .padding(20.dp)
        ) {
            Text("Мысли", color = LavDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            a.list("thoughts").forEach {
                Text("«$it»", color = TextMain, fontSize = 15.sp, lineHeight = 22.sp)
                Spacer(Modifier.height(4.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Arrow()
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                ListCard("Чувства", a.list("feelings"), PrimarySoft, PrimaryDark)
            }
            Column(Modifier.weight(1f)) {
                ListCard("Поведение", a.list("behavior"), Bg, TextSecondary)
            }
        }
        Spacer(Modifier.height(12.dp))
        TipCard(
            "Мысли в облаке — не факты, их можно проверять. " +
                "Попробуй «Ловец мыслей»: там к похожим мыслям есть карточки с другим взглядом."
        )
    }
}
