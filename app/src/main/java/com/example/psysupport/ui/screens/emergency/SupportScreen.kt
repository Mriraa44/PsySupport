package com.example.psysupport.ui.screens.emergency

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.seed.CrisisContacts
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppButtonStyle
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

/**
 * Экран поддержки: открывается при обнаружении слов-триггеров.
 * Важно: не сообщать учащемуся, что «обнаружены опасные слова».
 */
@Composable
fun SupportScreen(
    onContactSpecialist: () -> Unit,
    onOpenBreathing: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 40.dp)
        ) {
            Circle(size = 56) { Text("♡", color = LavDark, fontSize = 28.sp) }
            Spacer(Modifier.height(16.dp))
            Text("Мы рядом", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            Text(
                "Иногда бывает очень тяжело, и это можно пережить не в одиночку. " +
                    "Если хочешь, поговори с кем-то прямо сейчас.",
                color = TextSecondary,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(24.dp))
            CrisisContacts.all.forEach { contact ->
                SupportRow(contact.title, "Позвонить: ${contact.phoneDisplay}", "☎") {
                    dial(context, contact.phone)
                }
                Spacer(Modifier.height(12.dp))
            }
            SupportRow("Специалист колледжа", "Написать сообщение", "✉", onContactSpecialist)
        }
        AppButton(text = "Подышать вместе", onClick = onOpenBreathing, style = AppButtonStyle.Tonal)
        AppButton(
            text = "Продолжить",
            onClick = onClose,
            style = AppButtonStyle.Text,
            height = 48.dp,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun Circle(size: Int, content: @Composable () -> Unit) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(Lav),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun SupportRow(title: String, subtitle: String, glyph: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Line),
        shadowElevation = 2.dp
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Circle(size = 36) { Text(glyph, color = LavDark, fontSize = 16.sp) }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}
