package com.example.psysupport.ui.screens.today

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import com.example.psysupport.data.mood.MoodEntry
import com.example.psysupport.data.mood.MoodSlot
import com.example.psysupport.data.mood.MoodStore
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.ui.components.AppCard
import com.example.psysupport.ui.components.AppChip
import com.example.psysupport.ui.components.MoodRow
import com.example.psysupport.ui.theme.Bg
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Главная. Две отметки настроения в день: днём (с 04:00) и вечером (с 17:00).
 * Какой слот сейчас «идёт», определяется по времени, но дневную отметку можно
 * добавить и вечером, если днём не успели.
 */
@Composable
fun TodayScreen(
    onOpenMoodCheckin: (slot: MoodSlot, score: Int) -> Unit,
    onOpenExercises: () -> Unit,
    onOpenMessages: () -> Unit
) {
    val context = LocalContext.current
    // Экран пересоздаётся при возвращении с экрана отметки, поэтому записи читаются заново
    val entries = remember { MoodStore(context).loadAll() }

    // Время обновляется само: в 17:00 вечерняя отметка открывается без перезахода
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }

    val day = MoodTime.logicalDay(now)
    val current = MoodTime.slotAt(now)
    var picked by rememberSaveable { mutableStateOf<MoodSlot?>(null) }
    val slot = picked?.takeIf { MoodTime.isAvailable(it, now) } ?: current

    fun entryOf(s: MoodSlot): MoodEntry? = entries.firstOrNull { it.day == day && it.slot == s }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = MoodTime.greeting(now),
            color = TextMain,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(text = MoodTime.dateHeader(now), color = TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))

        MoodCard(
            slot = slot,
            current = current,
            now = now,
            entries = MoodSlot.values().associateWith { entryOf(it) },
            onPickSlot = { picked = it },
            onPickMood = { score -> onOpenMoodCheckin(slot, score) }
        )

        Spacer(Modifier.height(16.dp))
        ShortcutCard(
            glyph = "Aa",
            glyphBg = Lav,
            title = "Упражнения",
            subtitle = "Открыть список упражнений",
            onClick = onOpenExercises
        )
        Spacer(Modifier.height(12.dp))
        ShortcutCard(
            glyph = "✉",
            glyphBg = PrimarySoft,
            title = "Связь",
            subtitle = "Написать специалисту",
            onClick = onOpenMessages
        )
    }
}

/** Карточка «Как ты сейчас?» с переключателем слотов «Днём» / «Вечером». */
@Composable
private fun MoodCard(
    slot: MoodSlot,
    current: MoodSlot,
    now: Long,
    entries: Map<MoodSlot, MoodEntry?>,
    onPickSlot: (MoodSlot) -> Unit,
    onPickMood: (Int) -> Unit
) {
    val entry = entries[slot]

    AppCard {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Как ты сейчас?",
                    modifier = Modifier.weight(1f),
                    color = TextMain,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoodSlot.values().forEach { s ->
                        val label = if (entries[s] != null) "${s.chipLabel} ✓" else s.chipLabel
                        if (MoodTime.isAvailable(s, now)) {
                            AppChip(
                                label = label,
                                selected = s == slot,
                                height = 28.dp,
                                fontSize = 12.sp,
                                horizontalPadding = 12.dp,
                                onClick = { onPickSlot(s) }
                            )
                        } else {
                            // вечерняя отметка ещё не открылась: просто неактивная метка
                            AppChip(
                                label = label,
                                containerColor = Bg,
                                contentColor = TextSecondary,
                                height = 28.dp,
                                fontSize = 12.sp,
                                horizontalPadding = 12.dp
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            MoodRow(
                selected = entry?.score?.minus(1),
                faceSize = 40.dp,
                onSelect = { onPickMood(it + 1) }
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = when {
                    entry != null ->
                        "Отмечено в ${MoodTime.timeOf(entry.timestamp)}. Нажми на смайлик, чтобы изменить."
                    slot == MoodSlot.DAY && current == MoodSlot.EVENING ->
                        "Дневную отметку ещё можно добавить."
                    else -> "Нажми на смайлик, чтобы отметить настроение"
                },
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
            if (entry != null && slot == MoodSlot.DAY && current == MoodSlot.DAY) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Вечерняя отметка откроется в ${MoodTime.eveningStartLabel()}.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

/** Карточка-ссылка на другой раздел в стиле карточек макета. */
@Composable
private fun ShortcutCard(
    glyph: String,
    glyphBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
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
                    .background(glyphBg),
                contentAlignment = Alignment.Center
            ) {
                Text(glyph, color = PrimaryDark, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(title, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
            Text("›", color = TextSecondary, fontSize = 22.sp)
        }
    }
}
