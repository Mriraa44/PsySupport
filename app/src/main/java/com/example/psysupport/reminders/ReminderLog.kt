package com.example.psysupport.reminders

import android.content.Context
import com.example.psysupport.data.mood.MoodTime

/** Короткий журнал последнего срабатывания: помогает понять, почему напоминание не пришло. */
object ReminderLog {

    private const val PREFS = "reminder_log"
    private const val KEY = "last"

    fun record(context: Context, kind: ReminderKind, outcome: String) {
        val value = "${System.currentTimeMillis()}|${kind.name}|$outcome"
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, value).apply()
    }

    /** Например: «13:00 · Упражнения · показано», или null, если ещё не срабатывало. */
    fun last(context: Context): String? {
        val raw = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return null
        val parts = raw.split('|')
        if (parts.size < 3) return null
        val time = MoodTime.timeOf(parts[0].toLongOrNull() ?: return null)
        val name = when (parts[1]) {
            ReminderKind.EXERCISES.name -> "Упражнения"
            ReminderKind.MOOD_DAY.name -> "отметка днём"
            ReminderKind.MOOD_EVENING.name -> "отметка вечером"
            else -> parts[1]
        }
        return "$time · $name · ${parts[2]}"
    }

    fun clear(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
