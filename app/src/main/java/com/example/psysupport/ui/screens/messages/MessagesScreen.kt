package com.example.psysupport.ui.screens.messages

import com.example.psysupport.data.safety.TriggerWords
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.psysupport.data.messages.ChatMessage
import com.example.psysupport.data.messages.MessageRepositories
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.ui.components.AppCard
import com.example.psysupport.ui.theme.Crisis
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * «Связь»: переписка со специалистами колледжа.
 * Работает через [MessageRepositories]: сейчас сообщения хранятся на устройстве,
 * позже здесь появится серверная реализация, а экран останется прежним.
 */
@Composable
fun MessagesScreen(onOpenHelp: () -> Unit, onTrigger: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { MessageRepositories.create(context) }
    var messages by remember { mutableStateOf(repo.load()) }
    var draft by rememberSaveable { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    fun send() {
        val text = draft.trim()
        if (text.isEmpty() || sending) return
        sending = true
        scope.launch {
            repo.send(text)
            messages = repo.load()
            draft = ""
            sending = false
            if (TriggerWords.found(text)) onTrigger()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // шапка: кто отвечает
        AppCard(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            containerColor = PrimarySoft,
            bordered = false
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✉", color = PrimaryDark, fontSize = 14.sp)
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("Специалисты колледжа", color = PrimaryDark, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("Отвечают в рабочее время", color = PrimaryDark, fontSize = 12.sp)
                }
            }
        }
        repo.deliveryNote?.let {
            Text(
                it,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { Bubble(it) }
        }

        // быстрый ответ придёт не сразу, поэтому напоминаем про «Помощь»
        Text(
            "Если сейчас тяжело, не жди ответа: нажми «Помощь».",
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenHelp)
                .padding(vertical = 4.dp),
            color = Crisis,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Напиши сообщение", color = Color(0xFF9AA6A8)) },
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = Line
                )
            )
            Spacer(Modifier.size(8.dp))
            val canSend = draft.isNotBlank() && !sending
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (canSend) Primary else Line)
                    .clickable(enabled = canSend, onClickLabel = "Отправить") { send() },
                contentAlignment = Alignment.Center
            ) {
                Text("➤", color = Color.White, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun Bubble(message: ChatMessage) {
    val mine = message.fromUser
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (mine) Alignment.End else Alignment.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 300.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (mine) 16.dp else 4.dp,
                bottomEnd = if (mine) 4.dp else 16.dp
            ),
            color = if (mine) Primary else Color.White,
            border = if (mine) null else BorderStroke(1.dp, Line)
        ) {
            Text(
                message.text,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                color = if (mine) Color.White else TextMain,
                fontSize = 15.sp,
                lineHeight = 21.sp
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(MoodTime.timeOf(message.timestamp), color = TextSecondary, fontSize = 11.sp)
    }
}
