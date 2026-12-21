package com.example.psysupport.data.prefs

import android.content.Context

/** Настройки напоминаний. Время хранится в минутах от начала суток (19:00 = 1140). */
data class ReminderSettings(
    val exercisesOn: Boolean = true,
    val exercisesMinutes: Int = 19 * 60,
    val moodDayOn: Boolean = true,
    val moodDayMinutes: Int = 13 * 60,
    val moodEveningOn: Boolean = true,
    val moodEveningMinutes: Int = 20 * 60 + 30,
    val projectiveOn: Boolean = false,
    val projectiveMinutes: Int = 18 * 60,
    val quietOn: Boolean = true,
    val quietFromMinutes: Int = 22 * 60,
    val quietToMinutes: Int = 7 * 60
)

/** Простое хранилище настроек на SharedPreferences (без лишних библиотек). */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Выполнен ли вход. Пока true, онбоардинг и вход не показываются. */
    var isLoggedIn: Boolean
        get() = prefs.getBoolean("logged_in", false)
        set(value) = prefs.edit().putBoolean("logged_in", value).apply()

    fun loadReminders(): ReminderSettings {
        val d = ReminderSettings()
        return ReminderSettings(
            exercisesOn = prefs.getBoolean("ex_on", d.exercisesOn),
            exercisesMinutes = prefs.getInt("ex_time", d.exercisesMinutes),
            moodDayOn = prefs.getBoolean("mood_day_on", d.moodDayOn),
            moodDayMinutes = prefs.getInt("mood_day_time", d.moodDayMinutes),
            // ключи mood_on / mood_time остались от единственной (вечерней) отметки
            moodEveningOn = prefs.getBoolean("mood_on", d.moodEveningOn),
            moodEveningMinutes = prefs.getInt("mood_time", d.moodEveningMinutes),
            projectiveOn = prefs.getBoolean("proj_on", d.projectiveOn),
            projectiveMinutes = prefs.getInt("proj_time", d.projectiveMinutes),
            quietOn = prefs.getBoolean("quiet_on", d.quietOn),
            quietFromMinutes = prefs.getInt("quiet_from", d.quietFromMinutes),
            quietToMinutes = prefs.getInt("quiet_to", d.quietToMinutes)
        )
    }

    fun saveReminders(s: ReminderSettings) {
        prefs.edit()
            .putBoolean("ex_on", s.exercisesOn)
            .putInt("ex_time", s.exercisesMinutes)
            .putBoolean("mood_day_on", s.moodDayOn)
            .putInt("mood_day_time", s.moodDayMinutes)
            .putBoolean("mood_on", s.moodEveningOn)
            .putInt("mood_time", s.moodEveningMinutes)
            .putBoolean("proj_on", s.projectiveOn)
            .putInt("proj_time", s.projectiveMinutes)
            .putBoolean("quiet_on", s.quietOn)
            .putInt("quiet_from", s.quietFromMinutes)
            .putInt("quiet_to", s.quietToMinutes)
            .apply()
    }
}

fun formatMinutes(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)
