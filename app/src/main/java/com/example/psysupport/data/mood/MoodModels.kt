package com.example.psysupport.data.mood

/** Две отметки настроения в день: дневная и вечерняя. */
enum class MoodSlot(val chipLabel: String, val checkinTitle: String) {
    DAY("Днём", "Дневная отметка"),
    EVENING("Вечером", "Вечерняя отметка")
}

/**
 * Одна отметка настроения.
 * [day] — «логический» день в формате yyyy-MM-dd (сутки начинаются в 04:00, см. [MoodTime]).
 * [score] — от 1 («Тяжело») до 5 («Отлично»).
 * [timestamp] — реальное время последнего сохранения отметки.
 * Пара ([day], [slot]) уникальна: повторная отметка в том же слоте заменяет прежнюю.
 */
data class MoodEntry(
    val day: String,
    val slot: MoodSlot,
    val score: Int,
    val tags: List<String>,
    val note: String,
    val timestamp: Long
)

val MoodLabels = listOf("Тяжело", "Грустно", "Нормально", "Хорошо", "Отлично")

/** Что повлияло на настроение (как в макете). */
val MoodTags = listOf("Сон", "Тревога", "Усталость", "Учёба", "Семья", "Друзья", "Конфликт", "Здоровье")
