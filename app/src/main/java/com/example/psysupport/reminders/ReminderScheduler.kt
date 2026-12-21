package com.example.psysupport.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.psysupport.data.prefs.ReminderSettings
import com.example.psysupport.data.prefs.SettingsStore
import java.util.Calendar

/**
 * Какие напоминания приходят. Напоминание «Проективные методики» не планируется:
 * оно привязано к назначениям специалиста, а их пока нет.
 */
enum class ReminderKind { EXERCISES, MOOD_DAY, MOOD_EVENING }

/**
 * Планирование ежедневных напоминаний через AlarmManager.
 * Используем неточные будильники (setAndAllowWhileIdle): разрешение на точные не нужно,
 * сообщение может прийти с задержкой в несколько минут. После срабатывания
 * [ReminderReceiver] сам ставит следующее на завтра.
 */
object ReminderScheduler {

    internal const val ACTION = "com.example.psysupport.REMINDER"
    internal const val EXTRA_KIND = "kind"

    /** Пересчитывает все будильники по текущим настройкам. Вызывать при старте и после смены настроек. */
    fun rescheduleAll(context: Context) {
        val settings = SettingsStore(context).loadReminders()
        ReminderKind.values().forEach { scheduleNext(context, it, settings) }
    }

    /** Ставит ближайшее срабатывание для [kind] или снимает его, если напоминание выключено. */
    fun scheduleNext(
        context: Context,
        kind: ReminderKind,
        settings: ReminderSettings = SettingsStore(context).loadReminders()
    ) {
        val (on, minutes) = settingOf(kind, settings)
        if (!on) {
            cancel(context, kind)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val trigger = nextTriggerMillis(minutes)
        val pending = pendingIntent(context, kind)
        try {
            if (canScheduleExact(context)) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            }
        } catch (e: SecurityException) {
            // разрешение на точные будильники отозвали: ставим неточный, приложение при этом не падает
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            } catch (ignored: SecurityException) {
            }
        }
    }

    /** Разрешены ли точные будильники (с Android 12 это отдельное разрешение). */
    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    /** Время ближайшего включённого напоминания (для подсказки на экране настроек). */
    fun nextReminderMillis(settings: ReminderSettings): Long? =
        ReminderKind.values()
            .map { settingOf(it, settings) }
            .filter { it.first }
            .minOfOrNull { nextTriggerMillis(it.second) }

    fun cancelAll(context: Context) {
        ReminderKind.values().forEach { cancel(context, it) }
    }

    fun cancel(context: Context, kind: ReminderKind) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, kind))
    }

    /** Включено ли напоминание и на какое время (минуты от начала суток). */
    internal fun settingOf(kind: ReminderKind, s: ReminderSettings): Pair<Boolean, Int> = when (kind) {
        ReminderKind.EXERCISES -> s.exercisesOn to s.exercisesMinutes
        ReminderKind.MOOD_DAY -> s.moodDayOn to s.moodDayMinutes
        ReminderKind.MOOD_EVENING -> s.moodEveningOn to s.moodEveningMinutes
    }

    /** Ближайший момент с заданным временем суток: сегодня или, если оно уже прошло, завтра. */
    internal fun nextTriggerMillis(minutesOfDay: Int, now: Long = System.currentTimeMillis()): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, minutesOfDay / 60)
            set(Calendar.MINUTE, minutesOfDay % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (c.timeInMillis <= now + 1_000) c.add(Calendar.DAY_OF_MONTH, 1)
        return c.timeInMillis
    }

    private fun pendingIntent(context: Context, kind: ReminderKind): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(ACTION)
            .putExtra(EXTRA_KIND, kind.name)
        return PendingIntent.getBroadcast(
            context,
            kind.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
