package com.example.psysupport.ui.screens.mood

import com.example.psysupport.data.safety.TriggerWords
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.mood.MoodEntry
import com.example.psysupport.data.mood.MoodSlot
import com.example.psysupport.data.mood.MoodStore
import com.example.psysupport.data.mood.MoodTags
import com.example.psysupport.data.mood.MoodTime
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
 * Отметка настроения: смайлик, что повлияло и заметка.
 *
 * [slot] — дневная или вечерняя отметка (если не задан, берётся по текущему времени).
 * [initialScore] — смайлик, выбранный на главной (1..5).
 * Если за этот слот уже есть отметка, она открывается на редактирование.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodCheckinScreen(
    slot: MoodSlot?,
    initialScore: Int?,
    onDone: () -> Unit,
    onTrigger: () -> Unit
) {
    val context = LocalContext.current
    val store = remember { MoodStore(context) }

    // День и слот фиксируем при открытии экрана, чтобы граница суток (04:00)
    // не сдвинула отметку, пока человек пишет заметку
    val openedAt = remember { System.currentTimeMillis() }
    val day = remember { MoodTime.logicalDay(openedAt) }
    val targetSlot = remember { slot ?: MoodTime.slotAt(openedAt) }
    val existing = remember { store.find(day, targetSlot) }

    var score by rememberSaveable { mutableIntStateOf(initialScore ?: existing?.score ?: 0) }
    var tags by rememberSaveable(
        stateSaver = listSaver<Set<String>, String>(save = { it.toList() }, restore = { it.toSet() })
    ) { mutableStateOf(existing?.tags?.toSet() ?: emptySet()) }
    var note by rememberSaveable { mutableStateOf(existing?.note ?: "") }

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
            AppChip(
                label = targetSlot.checkinTitle,
                containerColor = Lav,
                contentColor = LavDark,
                height = 28.dp,
                fontSize = 12.sp,
                horizontalPadding = 12.dp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Как ты себя чувствуешь?",
                color = TextMain,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Выбери смайлик, который ближе всего.",
                color = TextSecondary,
                fontSize = 14.sp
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
            Text(
                "Что на это повлияло?",
                color = TextMain,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MoodTags.forEach { tag ->
                    AppChip(
                        label = tag,
                        selected = tag in tags,
                        onClick = { tags = if (tag in tags) tags - tag else tags + tag }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Заметка (обязательно)",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                placeholder = { Text("Что хочется добавить?", color = Color(0xFF9AA6A8)) },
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
            text = "Сохранить",
            onClick = {
                store.save(
                    MoodEntry(
                        day = day,
                        slot = targetSlot,
                        score = score,
                        // порядок тегов как в списке, а не в порядке нажатий
                        tags = MoodTags.filter { it in tags },
                        note = note.trim(),
                        timestamp = System.currentTimeMillis()
                    )
                )
                onDone()
                if (TriggerWords.found(note)) onTrigger()
            },
            enabled = score > 0 && note.isNotBlank(),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        )
    }
}
