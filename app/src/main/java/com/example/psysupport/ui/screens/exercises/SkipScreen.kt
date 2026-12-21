package com.example.psysupport.ui.screens.exercises

import com.example.psysupport.data.safety.TriggerWords
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.exercises.ExerciseCatalog
import com.example.psysupport.data.exercises.ExerciseRun
import com.example.psysupport.data.exercises.ExerciseStore
import com.example.psysupport.data.exercises.RunStatus
import com.example.psysupport.data.exercises.SkipReasons
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppChip
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

/** Отказ от упражнения на сегодня: причина (справочник) и необязательный комментарий. */
@Composable
fun SkipScreen(exerciseId: String, onDone: () -> Unit, onTrigger: () -> Unit) {
    val context = LocalContext.current
    val store = remember { ExerciseStore(context) }
    val title = remember(exerciseId) { ExerciseCatalog.byId(exerciseId)?.title.orEmpty() }

    var reason by rememberSaveable { mutableStateOf<String?>(null) }
    var comment by rememberSaveable { mutableStateOf("") }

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
            Text("Всё в порядке", color = TextMain, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Расскажи, что помешало. Это поможет специалисту подобрать упражнение, которое подойдёт тебе лучше.",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
            Spacer(Modifier.height(20.dp))

            SkipReasons.forEach { item ->
                ReasonRow(item, selected = reason == item, onClick = { reason = item })
                Spacer(Modifier.height(8.dp))
            }
            if (reason == "Плохо себя чувствую") {
                Text(
                    "Если сейчас совсем тяжело, кнопка «Помощь» вверху всегда рядом.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(8.dp))
            Text("Комментарий (необязательно)", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Напиши, если хочешь", color = Color(0xFF9AA6A8)) },
                minLines = 2,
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
                val now = System.currentTimeMillis()
                store.save(
                    ExerciseRun(
                        id = now,
                        exerciseId = exerciseId,
                        status = RunStatus.SKIPPED,
                        skipReason = reason.orEmpty(),
                        skipComment = comment.trim(),
                        timestamp = now
                    )
                )
                onDone()
                if (TriggerWords.found(comment)) onTrigger()
            },
            enabled = reason != null,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        )
    }
}

@Composable
private fun ReasonRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) PrimarySoft else Color.White,
        border = BorderStroke(1.dp, if (selected) Primary else Line)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (selected) Primary else Color.White)
                    .border(2.dp, if (selected) Primary else Color(0xFF9AA6A8), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) Box(Modifier.size(8.dp).clip(CircleShape).background(Color.White))
            }
            Text(
                label,
                modifier = Modifier.padding(start = 12.dp),
                color = TextMain,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
