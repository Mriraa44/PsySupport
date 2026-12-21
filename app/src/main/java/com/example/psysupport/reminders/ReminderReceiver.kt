package com.example.psysupport.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.psysupport.data.mood.MoodSlot
import com.example.psysupport.data.mood.MoodStore
import com.example.psysupport.data.mood.MoodTime
import com.example.psysupport.data.prefs.ReminderSettings
import com.example.psysupport.data.prefs.SettingsStore
import java.util.Calendar

/** Срабатывает по будильнику: ставит следующее напоминание на завтра и, если можно, показывает текущее. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION) return
        val kind = runCatching {
            ReminderKind.valueOf(intent.getStringExtra(ReminderScheduler.EXTRA_KIND).orEmpty())
        }.getOrNull() ?: return

        val settings = SettingsStore(context).loadReminders()
        // следующее напоминание планируем всегда, даже если это показывать не будем
        ReminderScheduler.scheduleNext(context, kind, settings)

        val (enabled, _) = ReminderScheduler.settingOf(kind, settings)
        if (!enabled) {
            ReminderLog.record(context, kind, "выключено")
            return
        }
        val now = System.currentTimeMillis()
        if (inQuietHours(settings, now)) {
            ReminderLog.record(context, kind, "пропущено: тихие часы")
            return
        }
        if (alreadyMarked(context, kind, now)) {
            ReminderLog.record(context, kind, "пропущено: отметка уже сделана")
            return
        }

        val shown = ReminderNotifier.show(context, kind)
        ReminderLog.record(context, kind, if (shown) "показано" else "не показано: нет разрешения на уведомления")
    }

    /** Тихие часы могут переходить через полночь, например с 22:00 до 07:00. */
    private fun inQuietHours(s: ReminderSettings, now: Long): Boolean {
        if (!s.quietOn) return false
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val minutes = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
        val from = s.quietFromMinutes
        val to = s.quietToMinutes
        return if (from <= to) minutes in from until to else minutes >= from || minutes < to
    }

    /** Если отметка за этот слот уже есть, напоминать о ней не нужно. */
    private fun alreadyMarked(context: Context, kind: ReminderKind, now: Long): Boolean {
        val slot = when (kind) {
            ReminderKind.MOOD_DAY -> MoodSlot.DAY
            ReminderKind.MOOD_EVENING -> MoodSlot.EVENING
            ReminderKind.EXERCISES -> return false
        }
        return MoodStore(context).find(MoodTime.logicalDay(now), slot) != null
    }
}
