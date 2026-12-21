package com.example.psysupport.data.mood

import java.util.Calendar
import java.util.Locale

/**
 * Время и «логические» сутки для отметок настроения.
 *
 *  - логические сутки начинаются в [DAY_STARTS_AT] (04:00), а не в полночь:
 *    отметка в 00:30 относится к вечеру вчерашнего дня;
 *  - дневной слот: с 04:00 до 17:00, вечерний: с 17:00 до 04:00 следующих суток.
 *
 * Границы вынесены в константы, чтобы их можно было поменять без правки логики.
 * Используем Calendar, а не java.time, чтобы не зависеть от minSdk.
 */
object MoodTime {
    const val DAY_STARTS_AT = 4
    const val EVENING_STARTS_AT = 17

    private const val HOUR_MS = 60 * 60 * 1000L

    private val MONTHS = listOf(
        "января", "февраля", "марта", "апреля", "мая", "июня",
        "июля", "августа", "сентября", "октября", "ноября", "декабря"
    )
    private val WEEKDAYS_FULL = listOf(
        "Воскресенье", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"
    )
    val WEEKDAYS_SHORT = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

    private fun cal(ms: Long): Calendar = Calendar.getInstance().apply { timeInMillis = ms }

    private fun key(y: Int, m: Int, d: Int): String = "%04d-%02d-%02d".format(Locale.US, y, m, d)

    private fun key(c: Calendar): String =
        key(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))

    /** Календарный час (0..23) для момента [now]. */
    fun hourOf(now: Long): Int = cal(now).get(Calendar.HOUR_OF_DAY)

    /** Какой слот сейчас «идёт» по часам. */
    fun slotAt(now: Long): MoodSlot {
        val h = hourOf(now)
        return if (h in DAY_STARTS_AT until EVENING_STARTS_AT) MoodSlot.DAY else MoodSlot.EVENING
    }

    /** Логический день (yyyy-MM-dd): сутки начинаются в 04:00. */
    fun logicalDay(now: Long): String = key(cal(now - DAY_STARTS_AT * HOUR_MS))

    /**
     * Можно ли сейчас отметить слот. Дневную отметку можно добавить в любой момент
     * логических суток (в том числе вечером, если днём не успели), вечернюю — только с 17:00.
     */
    fun isAvailable(slot: MoodSlot, now: Long): Boolean =
        slot == MoodSlot.DAY || slotAt(now) == MoodSlot.EVENING

    /** Семь логических дней текущей недели, с понедельника по воскресенье. */
    fun daysOfWeek(now: Long): List<String> {
        val c = cal(now - DAY_STARTS_AT * HOUR_MS)
        val offset = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Пн = 0
        c.add(Calendar.DAY_OF_MONTH, -offset)
        return List(7) { key(c).also { c.add(Calendar.DAY_OF_MONTH, 1) } }
    }

    /** Все дни текущего (логического) месяца. */
    fun daysOfMonth(now: Long): List<String> {
        val c = cal(now - DAY_STARTS_AT * HOUR_MS)
        val y = c.get(Calendar.YEAR)
        val m = c.get(Calendar.MONTH) + 1
        return List(c.getActualMaximum(Calendar.DAY_OF_MONTH)) { key(y, m, it + 1) }
    }

    fun dayOfMonth(day: String): Int = day.substringAfterLast('-').toInt()

    /** «8 декабря» из ключа дня. */
    fun formatDay(day: String): String {
        val parts = day.split('-')
        return "${parts[2].toInt()} ${MONTHS[parts[1].toInt() - 1]}"
    }

    /** «8 декабря» для календарной даты момента [ms] (без сдвига логических суток). */
    fun dateOf(ms: Long): String {
        val c = cal(ms)
        return "${c.get(Calendar.DAY_OF_MONTH)} ${MONTHS[c.get(Calendar.MONTH)]}"
    }

    /** Индекс дня недели для момента [ms]: понедельник = 0. */
    fun weekdayIndex(ms: Long): Int = (cal(ms).get(Calendar.DAY_OF_WEEK) + 5) % 7

    /** «13:40». */
    fun timeOf(ms: Long): String {
        val c = cal(ms)
        return "%02d:%02d".format(Locale.US, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
    }

    /** «17:00» — когда открывается вечерняя отметка. */
    fun eveningStartLabel(): String = "%02d:00".format(Locale.US, EVENING_STARTS_AT)

    fun greeting(now: Long): String = when (hourOf(now)) {
        in 4..11 -> "Доброе утро"
        in 12..16 -> "Добрый день"
        in 17..22 -> "Добрый вечер"
        else -> "Доброй ночи"
    }

    /** «Среда, 9 декабря» (календарная дата). */
    fun dateHeader(now: Long): String {
        val c = cal(now)
        val weekday = WEEKDAYS_FULL[c.get(Calendar.DAY_OF_WEEK) - 1]
        return "$weekday, ${c.get(Calendar.DAY_OF_MONTH)} ${MONTHS[c.get(Calendar.MONTH)]}"
    }
}
