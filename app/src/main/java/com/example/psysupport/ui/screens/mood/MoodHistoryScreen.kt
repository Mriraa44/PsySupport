package com.example.psysupport.ui.screens.mood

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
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
import com.example.psysupport.data.mood.MoodEntry
import com.example.psysupport.data.mood.MoodLabels
import com.example.psysupport.data.mood.MoodSlot
import com.example.psysupport.data.mood.MoodStore
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppButtonStyle
import com.example.psysupport.ui.components.AppCard
import com.example.psysupport.ui.components.AppChip
import com.example.psysupport.ui.components.MoodFace
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.MoodColors
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.Sand
import com.example.psysupport.ui.theme.SandDark
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

private const val BAR_UNIT_DP = 24      // высота столбика на один балл настроения
private const val CHART_HEIGHT_DP = 120 // 5 баллов * 24

/** Раздел «Состояние»: график за неделю или месяц и список отметок. */
@Composable
fun MoodHistoryScreen(
    onAddMood: () -> Unit,
    onOpenNotes: () -> Unit
) {
    val context = LocalContext.current
    val entries = remember { MoodStore(context).loadAll() }
    val now = remember { System.currentTimeMillis() }
    var monthly by rememberSaveable { mutableStateOf(false) }

    val days = remember(monthly) {
        if (monthly) MoodTime.daysOfMonth(now) else MoodTime.daysOfWeek(now)
    }
    val inPeriod = entries.filter { it.day in days }
    val records = inPeriod.sortedWith(
        compareByDescending<MoodEntry> { it.day }.thenByDescending { it.slot.ordinal }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        PeriodSwitch(monthly = monthly, onChange = { monthly = it })
        Spacer(Modifier.height(16.dp))

        AppCard {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = if (monthly) "Настроение за месяц" else "Настроение за неделю",
                    color = TextMain,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (monthly) "Среднее за день" else "Слева — днём, справа — вечером",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(16.dp))
                if (monthly) MonthChart(days, entries) else WeekChart(days, entries)
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Записи",
                modifier = Modifier.weight(1f),
                color = TextMain,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                "Мои заметки ›",
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenNotes)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                color = PrimaryDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(12.dp))

        if (records.isEmpty()) {
            Text(
                "Пока нет отметок за этот период. Первая появится здесь.",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        } else {
            records.forEach { entry ->
                key(entry.day, entry.slot) { RecordRow(entry) }
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(12.dp))
        AppButton(text = "Добавить отметку", onClick = onAddMood, style = AppButtonStyle.Tonal)
    }
}

/** Переключатель «Неделя / Месяц» как в макете. */
@Composable
private fun PeriodSwitch(monthly: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFEAE7E0))
            .padding(3.dp)
    ) {
        listOf("Неделя" to false, "Месяц" to true).forEach { (label, isMonth) ->
            val selected = monthly == isMonth
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(if (selected) Color.White else Color.Transparent)
                    .clickable { onChange(isMonth) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (selected) PrimaryDark else TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

private fun scoreOf(entries: List<MoodEntry>, day: String, slot: MoodSlot): Int? =
    entries.firstOrNull { it.day == day && it.slot == slot }?.score

/** Неделя: у каждого дня два столбика, слева дневная отметка, справа вечерняя. */
@Composable
private fun WeekChart(days: List<String>, entries: List<MoodEntry>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEachIndexed { i, day ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.height(CHART_HEIGHT_DP.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Bar(scoreOf(entries, day, MoodSlot.DAY)?.toFloat())
                    Bar(scoreOf(entries, day, MoodSlot.EVENING)?.toFloat())
                }
                Spacer(Modifier.height(6.dp))
                Text(MoodTime.WEEKDAYS_SHORT[i], color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

/** Месяц: один столбик на день, высота и цвет по среднему за день. */
@Composable
private fun MonthChart(days: List<String>, entries: List<MoodEntry>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(CHART_HEIGHT_DP.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEach { day ->
            val scores = entries.filter { it.day == day }.map { it.score }
            val avg = if (scores.isEmpty()) null else scores.sum().toFloat() / scores.size
            Box(Modifier.weight(1f), contentAlignment = Alignment.BottomCenter) {
                Bar(avg, fillWidth = true)
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        days.forEach { day ->
            val d = MoodTime.dayOfMonth(day)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (d == 1 || d % 5 == 0) {
                    Text(
                        d.toString(),
                        modifier = Modifier.wrapContentWidth(unbounded = true),
                        color = TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/** Столбик настроения. Если отметки нет, рисуем тонкую метку, без упрёка. */
@Composable
private fun Bar(score: Float?, fillWidth: Boolean = false) {
    val base = if (fillWidth) Modifier.fillMaxWidth() else Modifier.width(14.dp)
    if (score == null) {
        Box(
            base
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Line)
        )
    } else {
        val color = MoodColors[Math.round(score).coerceIn(1, 5) - 1]
        Box(
            base
                .height((score * BAR_UNIT_DP).dp)
                .clip(RoundedCornerShape(if (fillWidth) 3.dp else 6.dp))
                .background(color)
        )
    }
}

/**
 * Строка списка: смайлик, дата, настроение и теги, справа слот.
 * Если у отметки есть заметка, она показана под тегами; нажатие раскрывает её целиком.
 */
@Composable
private fun RecordRow(entry: MoodEntry) {
    val hasNote = entry.note.isNotBlank()
    var expanded by rememberSaveable { mutableStateOf(false) }

    AppCard {
        Column(
            modifier = Modifier
                .clickable(enabled = hasNote) { expanded = !expanded }
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MoodFace(level = entry.score - 1, size = 36.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        MoodTime.formatDay(entry.day),
                        color = TextMain,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = (listOf(MoodLabels[entry.score - 1]) + entry.tags).joinToString(" · "),
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val isDay = entry.slot == MoodSlot.DAY
                AppChip(
                    label = entry.slot.chipLabel,
                    containerColor = if (isDay) Sand else Lav,
                    contentColor = if (isDay) SandDark else LavDark,
                    height = 24.dp,
                    fontSize = 11.sp,
                    horizontalPadding = 10.dp
                )
            }
            if (hasNote) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = entry.note,
                    color = TextMain,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (expanded) "Свернуть" else "Показать целиком",
                    color = PrimaryDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
