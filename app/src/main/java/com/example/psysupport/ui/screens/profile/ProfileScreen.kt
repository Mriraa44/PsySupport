package com.example.psysupport.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppButtonStyle
import com.example.psysupport.ui.theme.Crisis
import com.example.psysupport.ui.theme.CrisisSoft
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.Sand
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

/**
 * Раздел «Профиль» по макету. Имя и группа пока заглушка: они придут с сервера после входа.
 */
@Composable
fun ProfileScreen(
    onOpenNotifications: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenHelp: () -> Unit,
    onLogout: () -> Unit
) {
    var confirmLogout by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Lav),
                contentAlignment = Alignment.Center
            ) { Text("УЧ", color = LavDark, fontSize = 20.sp, fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Учащийся", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("УО «ГГПК», группа", color = TextSecondary, fontSize = 13.sp)
            }
        }

        ProfileRow("✎", PrimarySoft, "Мои заметки", "Дневник эмоционального состояния", onOpenNotes)
        ProfileRow("◇", Lav, "Проективные методики", "Появятся позже")
        ProfileRow("♪", Sand, "Напоминания", "Время и тихие часы", onOpenNotifications)
        ProfileRow("+", CrisisSoft, "Контакты помощи", "Работают без интернета", onOpenHelp)
        ProfileRow("i", PrimarySoft, "О приложении", "Появится позже")

        AppButton(
            text = "Выйти из учётной записи",
            onClick = { confirmLogout = true },
            style = AppButtonStyle.Outline,
            height = 48.dp
        )
        Text(
            "При выходе данные на этом устройстве удаляются.",
            modifier = Modifier.fillMaxWidth(),
            color = TextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            containerColor = Color.White,
            title = { Text("Выйти?") },
            text = { Text("Отметки, заметки, упражнения и сообщения на этом устройстве удалятся без возможности восстановить.") },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; onLogout() }) { Text("Выйти", color = Crisis) }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text("Отмена", color = PrimaryDark) }
            }
        )
    }
}

/** Строка меню. Без [onClick] это неактивная заглушка. */
@Composable
private fun ProfileRow(glyph: String, glyphBg: Color, title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Line)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(glyphBg),
                contentAlignment = Alignment.Center
            ) { Text(glyph, color = PrimaryDark, fontSize = 14.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
            if (onClick != null) Text("›", color = TextSecondary, fontSize = 22.sp)
        }
    }
}
