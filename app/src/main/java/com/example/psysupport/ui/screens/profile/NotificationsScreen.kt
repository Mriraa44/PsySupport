package com.example.psysupport.ui.screens.profile

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.psysupport.data.prefs.ReminderSettings
import com.example.psysupport.data.prefs.SettingsStore
import com.example.psysupport.data.prefs.formatMinutes
import com.example.psysupport.ui.components.AppCard
import com.example.psysupport.ui.components.AppChip
import com.example.psysupport.ui.components.AppSwitch
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.Sand
import com.example.psysupport.ui.theme.SandDark
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.reminders.ReminderKind
import com.example.psysupport.reminders.ReminderLog
import com.example.psysupport.reminders.ReminderNotifier
import com.example.psysupport.reminders.ReminderScheduler
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppButtonStyle
import androidx.compose.runtime.LaunchedEffect
import com.example.psysupport.ui.theme.TextSecondary

/** Какое время сейчас меняем. */
private enum class TimeTarget { Exercises, MoodDay, MoodEvening, Projective, QuietFrom, QuietTo }

private fun ReminderSettings.minutesOf(t: TimeTarget): Int = when (t) {
    TimeTarget.Exercises -> exercisesMinutes
    TimeTarget.MoodDay -> moodDayMinutes
    TimeTarget.MoodEvening -> moodEveningMinutes
    TimeTarget.Projective -> projectiveMinutes
    TimeTarget.QuietFrom -> quietFromMinutes
    TimeTarget.QuietTo -> quietToMinutes
}

private fun ReminderSettings.withMinutes(t: TimeTarget, m: Int): ReminderSettings = when (t) {
    TimeTarget.Exercises -> copy(exercisesMinutes = m)
    TimeTarget.MoodDay -> copy(moodDayMinutes = m)
    TimeTarget.MoodEvening -> copy(moodEveningMinutes = m)
    TimeTarget.Projective -> copy(projectiveMinutes = m)
    TimeTarget.QuietFrom -> copy(quietFromMinutes = m)
    TimeTarget.QuietTo -> copy(quietToMinutes = m)
}

/** Настройка времени напоминаний и тихих часов. Настройки сохраняются на устройстве. */
@Composable
fun NotificationsScreen() {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    var settings by remember { mutableStateOf(store.loadReminders()) }
    var editing by remember { mutableStateOf<TimeTarget?>(null) }

    // счётчик нужен, чтобы обновлять плашку «уведомления выключены» после ответа на запрос и возврата из настроек
    var refresh by remember { mutableIntStateOf(0) }
    // разрешение на уведомления (Android 13+) просим, когда человек включает напоминание
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        refresh++
    }
    DisposableEffect(context) {
        val owner = context as? LifecycleOwner
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // вернулись из системных настроек: пересоздаём будильники и обновляем плашки
                ReminderScheduler.rescheduleAll(context)
                refresh++
            }
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    val notificationsAllowed = refresh.let { NotificationManagerCompat.from(context).areNotificationsEnabled() }
    val canExact = refresh.let { ReminderScheduler.canScheduleExact(context) }
    val lastFired = refresh.let { ReminderLog.last(context) }

    fun update(new: ReminderSettings) {
        settings = new
        store.saveReminders(new)
        // новые настройки сразу превращаются в будильники
        ReminderScheduler.rescheduleAll(context)
        val anyOn = new.exercisesOn || new.moodDayOn || new.moodEveningOn
        if (anyOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsAllowed) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // напоминания включены по умолчанию, поэтому разрешение просим уже при открытии экрана
    LaunchedEffect(Unit) {
        val anyOn = settings.exercisesOn || settings.moodDayOn || settings.moodEveningOn
        if (anyOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsAllowed) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!notificationsAllowed) {
            AppCard(containerColor = Sand, bordered = false) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Уведомления выключены в настройках телефона, поэтому напоминания приходить не будут.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = SandDark
                    )
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        )
                    }) { Text("Открыть настройки", color = PrimaryDark) }
                }
            }
        }
        if (!canExact) {
            AppCard(containerColor = Sand, bordered = false) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Чтобы напоминания приходили вовремя, разреши приложению точные будильники. " +
                            "Без этого уведомление может прийти с большой задержкой.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = SandDark
                    )
                    TextButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName))
                            )
                        }
                    }) { Text("Открыть настройки", color = PrimaryDark) }
                }
            }
        }
        ReminderCard(
            title = "Упражнения",
            subtitle = "Каждый день",
            enabled = settings.exercisesOn,
            minutes = settings.exercisesMinutes,
            onToggle = { update(settings.copy(exercisesOn = it)) },
            onTimeClick = { editing = TimeTarget.Exercises }
        )
        ReminderCard(
            title = "Отметка настроения · днём",
            subtitle = "Каждый день",
            enabled = settings.moodDayOn,
            minutes = settings.moodDayMinutes,
            onToggle = { update(settings.copy(moodDayOn = it)) },
            onTimeClick = { editing = TimeTarget.MoodDay }
        )
        ReminderCard(
            title = "Отметка настроения · вечером",
            subtitle = "Каждый день",
            enabled = settings.moodEveningOn,
            minutes = settings.moodEveningMinutes,
            onToggle = { update(settings.copy(moodEveningOn = it)) },
            onTimeClick = { editing = TimeTarget.MoodEvening }
        )
        ReminderCard(
            title = "Проективные методики",
            subtitle = "Когда назначены",
            enabled = settings.projectiveOn,
            minutes = settings.projectiveMinutes,
            onToggle = { update(settings.copy(projectiveOn = it)) },
            onTimeClick = { editing = TimeTarget.Projective }
        )

        // тихие часы
        AppCard(containerColor = Lav, bordered = false) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Тихие часы",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "В это время приложение не присылает уведомлений.",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    AppSwitch(
                        checked = settings.quietOn,
                        onCheckedChange = { update(settings.copy(quietOn = it)) }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppChip(
                        label = "с ${formatMinutes(settings.quietFromMinutes)}",
                        containerColor = Color.White,
                        contentColor = LavDark,
                        onClick = { editing = TimeTarget.QuietFrom }
                    )
                    AppChip(
                        label = "до ${formatMinutes(settings.quietToMinutes)}",
                        containerColor = Color.White,
                        contentColor = LavDark,
                        onClick = { editing = TimeTarget.QuietTo }
                    )
                }
            }
        }

        AppButton(
            text = "Проверить уведомление",
            onClick = {
                if (!notificationsAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    ReminderNotifier.show(context, ReminderKind.EXERCISES)
                }
            },
            style = AppButtonStyle.Outline,
            height = 48.dp
        )
        val next = ReminderScheduler.nextReminderMillis(settings)
        Text(
            text = buildString {
                append("Ближайшее напоминание: ")
                append(if (next == null) "нет включённых" else "${MoodTime.dateOf(next)}, ${MoodTime.timeOf(next)}")
                append("\nПоследнее срабатывание: ")
                append(lastFired ?: "ещё не срабатывало")
            },
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = TextSecondary
        )
        Text(
            text = "Пробное уведомление приходит сразу и помогает проверить, что всё работает.",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = TextSecondary
        )

        Text(
            text = "Тексты уведомлений не показывают содержание на экране блокировки.",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = TextSecondary
        )
    }

    editing?.let { target ->
        TimePickerDialog(
            initialMinutes = settings.minutesOf(target),
            onDismiss = { editing = null },
            onConfirm = { minutes ->
                update(settings.withMinutes(target, minutes))
                editing = null
            }
        )
    }
}

@Composable
private fun ReminderCard(
    title: String,
    subtitle: String,
    enabled: Boolean,
    minutes: Int,
    onToggle: (Boolean) -> Unit,
    onTimeClick: () -> Unit
) {
    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(subtitle, fontSize = 12.sp, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                AppChip(
                    label = formatMinutes(minutes),
                    containerColor = PrimarySoft,
                    contentColor = PrimaryDark,
                    height = 28.dp,
                    fontSize = 12.sp,
                    horizontalPadding = 12.dp,
                    onClick = onTimeClick
                )
            }
            Spacer(Modifier.width(12.dp))
            AppSwitch(checked = enabled, onCheckedChange = onToggle)
        }
    }
}

/** Диалог выбора времени (24-часовой формат). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialMinutes / 60,
        initialMinute = initialMinutes % 60,
        is24Hour = true
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier
                .width(IntrinsicSize.Min)
                .height(IntrinsicSize.Min)
        ) {
            Column(Modifier.padding(24.dp)) {
                Text(
                    "Выбери время",
                    modifier = Modifier.padding(bottom = 20.dp),
                    style = MaterialTheme.typography.labelMedium
                )
                TimePicker(state = state)
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .fillMaxWidth()
                ) {
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Отмена") }
                    TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                        Text("Готово")
                    }
                }
            }
        }
    }
}
