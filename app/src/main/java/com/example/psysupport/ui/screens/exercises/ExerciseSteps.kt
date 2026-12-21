package com.example.psysupport.ui.screens.exercises

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.exercises.Answers
import com.example.psysupport.data.exercises.ChoiceOption
import com.example.psysupport.data.exercises.FieldDef
import com.example.psysupport.data.exercises.FieldType
import com.example.psysupport.data.exercises.OTHER_MARK
import com.example.psysupport.data.exercises.Step
import com.example.psysupport.data.exercises.fieldKey
import com.example.psysupport.data.exercises.list
import com.example.psysupport.data.exercises.text
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppButtonStyle
import com.example.psysupport.ui.components.AppChip
import com.example.psysupport.ui.theme.CrisisSoft
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary
import kotlin.math.roundToInt

/** Обновление одного ответа: ключ -> новое значение. */
typealias OnAnswer = (key: String, value: List<String>) -> Unit

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = Primary,
    unfocusedBorderColor = Line
)

/** Список коротких записей: поле, добавленные карточки и подсказки-чипы. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EntriesStepContent(step: Step.Entries, answers: Answers, onAnswer: OnAnswer) {
    key(step.id) {
        val items = answers.list(step.id)
        var draft by rememberSaveable { mutableStateOf("") }
        val full = items.size >= step.max

        fun add(text: String) {
            val t = text.trim()
            if (t.isNotEmpty() && items.size < step.max && t !in items) {
                onAnswer(step.id, items + t)
            }
        }

        Column {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.fillMaxWidth(),
                enabled = !full,
                singleLine = true,
                placeholder = { Text(if (full) "Достаточно, максимум ${step.max}" else step.placeholder, color = Color(0xFF9AA6A8)) },
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add(draft); draft = "" }),
                trailingIcon = {
                    TextButton(
                        onClick = { add(draft); draft = "" },
                        enabled = draft.isNotBlank() && !full
                    ) { Text("Добавить", color = if (draft.isNotBlank() && !full) PrimaryDark else TextSecondary) }
                }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "${items.size} из ${step.max}",
                color = TextSecondary,
                fontSize = 12.sp
            )

            if (items.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                items.forEachIndexed { i, item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Line)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(PrimarySoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${i + 1}", color = PrimaryDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(
                                item,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                color = TextMain,
                                fontSize = 15.sp,
                                lineHeight = 21.sp
                            )
                            TextButton(onClick = { onAnswer(step.id, items - item) }) {
                                Text("Убрать", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            val ideas = step.suggestions.filter { it !in items }
            if (ideas.isNotEmpty() && !full) {
                Spacer(Modifier.height(12.dp))
                Text("Подсказки: нажми, чтобы добавить", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ideas.forEach { idea -> AppChip(label = idea, onClick = { add(idea) }) }
                }
            }
        }
    }
}

/** Несколько полей на одном экране: текст и шкалы, плюс подсказки. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FieldsStepContent(step: Step.Fields, answers: Answers, onAnswer: OnAnswer) {
    key(step.id) {
        fun fill(text: String) {
            val target = step.fields.firstOrNull { it.accepts && answers.text(fieldKey(step, it)).isBlank() }
                ?: step.fields.firstOrNull { it.accepts }
                ?: return
            onAnswer(fieldKey(step, target), listOf(text))
        }

        Column {
            if (step.shuffleLabel != null && step.suggestions.isNotEmpty()) {
                AppButton(
                    text = step.shuffleLabel,
                    onClick = { fill(step.suggestions.random()) },
                    style = AppButtonStyle.Tonal,
                    height = 48.dp
                )
                Spacer(Modifier.height(16.dp))
            }

            step.fields.forEach { field ->
                val k = fieldKey(step, field)
                Text(field.label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                when (field.type) {
                    FieldType.TEXT -> OutlinedTextField(
                        value = answers.text(k),
                        onValueChange = { onAnswer(k, listOf(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(field.placeholder, color = Color(0xFF9AA6A8)) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = textFieldColors()
                    )
                    FieldType.SCALE -> ScaleInput(
                        value = answers.text(k).toIntOrNull(),
                        onChange = { onAnswer(k, listOf(it.toString())) }
                    )
                }
                Spacer(Modifier.height(16.dp))
            }

            if (step.suggestions.isNotEmpty() && step.shuffleLabel == null) {
                Text("Идеи: нажми, чтобы подставить", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    step.suggestions.forEach { idea -> AppChip(label = idea, onClick = { fill(idea) }) }
                }
            } else if (step.suggestions.isNotEmpty()) {
                Text("Или выбери из идей:", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    step.suggestions.forEach { idea -> AppChip(label = idea, onClick = { fill(idea) }) }
                }
            }
        }
    }
}

/** Шкала 0..10 (напряжение). Пока ползунок не тронут, значение не выбрано. */
@Composable
fun ScaleInput(value: Int?, onChange: (Int) -> Unit) {
    var pos by remember(value) { mutableFloatStateOf((value ?: 0).toFloat()) }
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value?.toString() ?: "—",
                color = if (value == null) TextSecondary else PrimaryDark,
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.size(10.dp))
            Text(
                text = value?.let(::scaleWord) ?: "Передвинь ползунок",
                modifier = Modifier.padding(bottom = 6.dp),
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
        Slider(
            value = pos,
            onValueChange = {
                pos = it
                onChange(it.roundToInt())
            },
            onValueChangeFinished = { onChange(pos.roundToInt()) },
            valueRange = 0f..10f,
            steps = 9,
            colors = SliderDefaults.colors(
                thumbColor = Primary,
                activeTrackColor = Primary,
                inactiveTrackColor = PrimarySoft
            )
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("0 · спокойно", color = TextSecondary, fontSize = 11.sp)
            Text("10 · очень тяжело", color = TextSecondary, fontSize = 11.sp)
        }
    }
}

fun scaleWord(v: Int): String = when (v) {
    in 0..2 -> "спокойно"
    in 3..4 -> "лёгкое напряжение"
    in 5..6 -> "заметное напряжение"
    in 7..8 -> "сильное напряжение"
    else -> "очень тяжело"
}

/** Выбор из вариантов: карточки-строки, «Другое» с полем и бережная подсказка к тяжёлым мыслям. */
@Composable
fun ChooseStepContent(
    step: Step.Choose,
    answers: Answers,
    onAnswer: OnAnswer,
    onOpenHelp: () -> Unit
) {
    key(step.id) {
        val selected = answers.list(step.id)

        // для «выбери день» по умолчанию подставляем сегодняшний
        LaunchedEffect(step.id) {
            if (step.preselectToday && selected.isEmpty()) {
                val today = step.options.getOrNull(MoodTime.weekdayIndex(System.currentTimeMillis()))
                if (today != null) onAnswer(step.id, listOf(today.text))
            }
        }

        fun toggle(option: String) {
            val next = when {
                step.single -> listOf(option)
                option in selected -> selected - option
                else -> selected + option
            }
            onAnswer(step.id, next)
        }

        Column {
            step.options.forEach { option ->
                ChoiceRow(option, option.text in selected, step.single) { toggle(option.text) }
                Spacer(Modifier.height(8.dp))
            }
            if (step.otherLabel != null) {
                val otherOn = OTHER_MARK in selected
                ChoiceRow(ChoiceOption(step.otherLabel), otherOn, step.single) { toggle(OTHER_MARK) }
                if (otherOn) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = answers.text("${step.id}.other"),
                        onValueChange = { onAnswer("${step.id}.other", listOf(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Напиши свою мысль", color = Color(0xFF9AA6A8)) },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = textFieldColors()
                    )
                }
            }

            // самая тяжёлая мысль из списка: не оставляем человека с ней наедине
            if (step.options.any { it.sensitive && it.text in selected }) {
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CrisisSoft)
                        .padding(16.dp)
                ) {
                    Text(
                        "Спасибо, что отметил(а) эту мысль. Она бывает очень тяжёлой, и с ней не нужно оставаться одному. " +
                            "Если сейчас совсем плохо, можно прямо сейчас открыть помощь.",
                        color = TextMain,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                    Spacer(Modifier.height(12.dp))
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

@Composable
private fun ChoiceRow(option: ChoiceOption, selected: Boolean, single: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) PrimarySoft else Color.White,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) Primary else Line)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val shape = if (single) CircleShape else RoundedCornerShape(6.dp)
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(shape)
                    .background(if (selected) Primary else Color.White)
                    .border(1.5.dp, if (selected) Primary else Color(0xFF9AA6A8), shape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                option.text,
                modifier = Modifier.padding(start = 12.dp),
                color = TextMain,
                fontSize = 15.sp,
                lineHeight = 21.sp
            )
        }
    }
}
