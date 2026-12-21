package com.example.psysupport.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.psysupport.data.mood.MoodSlot

object Routes {
    // вход в приложение
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"

    // 5 разделов нижней панели
    const val TODAY = "today"
    const val EXERCISES = "exercises"
    const val MOOD_HISTORY = "mood_history"   // раздел «Состояние»
    const val MESSAGES = "messages"           // раздел «Связь»
    const val PROFILE = "profile"

    // вложенные экраны
    const val SKIP = "skip"                   // «Не сегодня» (отказ от упражнения)
    const val SKIP_PATTERN = "skip?id={id}"
    const val EXERCISE_RUN = "exercise_run"   // прохождение упражнения
    const val EXERCISE_RUN_PATTERN = "exercise_run?id={id}"
    const val EXERCISE_RESULT = "exercise_result" // просмотр пройденного упражнения
    const val EXERCISE_RESULT_PATTERN = "exercise_result?run={run}"
    const val MOOD_CHECKIN = "mood_checkin"
    /** Маршрут с необязательными аргументами: слот (DAY/EVENING) и выбранный смайлик 1..5. */
    const val MOOD_CHECKIN_PATTERN = "mood_checkin?slot={slot}&score={score}"
    const val AFTER_EXERCISE = "after_exercise"
    const val AFTER_EXERCISE_PATTERN = "after_exercise?run={run}"
    const val NOTES = "notes"
    const val NOTIFICATIONS = "notifications"

    // полноэкранные
    const val BREATHING = "breathing"
    const val EMERGENCY = "emergency"
    const val SUPPORT = "support"

    fun exerciseRun(id: String) = "$EXERCISE_RUN?id=$id"
    fun skip(id: String) = "$SKIP?id=$id"
    fun afterExercise(runId: Long) = "$AFTER_EXERCISE?run=$runId"
    fun exerciseResult(runId: Long) = "$EXERCISE_RESULT?run=$runId"

    /** Адрес экрана отметки; без аргументов слот выбирается по времени. */
    fun moodCheckin(slot: MoodSlot? = null, score: Int? = null): String {
        val args = listOfNotNull(slot?.let { "slot=${it.name}" }, score?.let { "score=$it" })
        return if (args.isEmpty()) MOOD_CHECKIN else "$MOOD_CHECKIN?${args.joinToString("&")}"
    }

    /** Экраны, на которых показывается нижняя панель. */
    val withBottomBar = setOf(TODAY, EXERCISES, MOOD_HISTORY, MESSAGES, PROFILE)

    /** Экраны без общей верхней панели (рисуют свою шапку сами). */
    val withoutTopBar = setOf(ONBOARDING, LOGIN, BREATHING, EMERGENCY, SUPPORT, EXERCISE_RUN)

    /** Экраны со стрелкой «назад» в верхней панели. */
    // у «Как ты после?» стрелки нет: оценка после упражнения обязательна
    val withBackArrow = setOf(SKIP, MOOD_CHECKIN, EXERCISE_RESULT, NOTES, NOTIFICATIONS)

    /** Заголовок в верхней панели. */
    fun titleOf(route: String?): String = when (route) {
        TODAY -> "Сегодня"
        EXERCISES -> "Упражнения"
        MOOD_HISTORY -> "Состояние"
        MESSAGES -> "Связь"
        PROFILE -> "Профиль"
        SKIP -> "Не сегодня"
        MOOD_CHECKIN -> "Настроение"
        AFTER_EXERCISE -> "Как ты после?"
        EXERCISE_RESULT -> "Результат"
        NOTES -> "Мои заметки"
        NOTIFICATIONS -> "Напоминания"
        else -> ""
    }
}

/** Пункты нижней панели. */
enum class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    Today(Routes.TODAY, "Сегодня", Icons.Default.Home),
    Exercises(Routes.EXERCISES, "Упражнения", Icons.Default.Menu),
    Mood(Routes.MOOD_HISTORY, "Состояние", Icons.Default.Favorite),
    Messages(Routes.MESSAGES, "Связь", Icons.Default.Email),
    Profile(Routes.PROFILE, "Профиль", Icons.Default.Person)
}
