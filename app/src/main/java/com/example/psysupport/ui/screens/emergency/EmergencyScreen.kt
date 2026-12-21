package com.example.psysupport.ui.screens.emergency

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.psysupport.ui.theme.Crisis
import com.example.psysupport.ui.theme.CrisisSoft
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary

/**
 * Экран «Помощь» (кризисная кнопка).
 * Телефон доверия лежит в приложении, звонок идёт через звонилку телефона.
 * Связь со специалистом и часть остальных функций требуют интернета.
 */
@Composable
fun EmergencyScreen(
    onClose: () -> Unit,
    onContactSpecialist: () -> Unit,
    onOpenBreathing: () -> Unit
) {
    val context = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        IconButton(
            onClick = onClose,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Закрыть")
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Вы не одни",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Помощь рядом. Выбери, что подходит прямо сейчас.",
                color = TextSecondary,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(24.dp))

            // телефон доверия
            CrisisContacts.all.forEach { contact ->
                EmergencyActionCard(
                    title = contact.title,
                    subtitle = "Позвонить: ${contact.phoneDisplay}",
                    accent = true,
                    onClick = { dial(context, contact.phone) },
                    icon = { tint -> Icon(Icons.Default.Call, contentDescription = null, tint = tint) }
                )
                Spacer(Modifier.height(12.dp))
            }

            EmergencyActionCard(
                title = "Написать специалисту",
                subtitle = "Педагог-психолог или социальный педагог",
                accent = false,
                onClick = onContactSpecialist,
                icon = { tint -> Icon(Icons.Default.Email, contentDescription = null, tint = tint) }
            )
            Spacer(Modifier.height(12.dp))

            EmergencyActionCard(
                title = "Подышать вместе",
                subtitle = "Дыхательное упражнение",
                accent = false,
                onClick = onOpenBreathing,
                icon = { tint -> Text("≈", color = tint, fontSize = 22.sp) }
            )

            Spacer(Modifier.height(16.dp))
        }

        AppButton(
            text = "Мне уже спокойнее",
            onClick = onClose,
            style = AppButtonStyle.Outline,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        )
    }
}

@Composable
private fun EmergencyActionCard(
    title: String,
    subtitle: String,
    accent: Boolean,
    onClick: () -> Unit,
    icon: @Composable (tint: Color) -> Unit
) {
    val iconTint = if (accent) Color.White else Crisis
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (accent) Crisis else Color.White,
        border = if (accent) null else BorderStroke(1.dp, Line),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (accent) Color.White.copy(alpha = 0.25f) else CrisisSoft),
                contentAlignment = Alignment.Center
            ) {
                icon(iconTint)
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    color = if (accent) Color.White else TextMain,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = if (accent) Color.White else TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

/**
 * Открывает звонилку телефона с уже набранным номером.
 * Так не нужно разрешение на звонки, а человек сам нажимает «позвонить».
 */
internal fun dial(context: Context, phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // на устройстве нет приложения-звонилки (например, на эмуляторе без телефона)
    }
}
