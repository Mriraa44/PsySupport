package com.example.psysupport.data.mood

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Локальное хранилище отметок настроения (SharedPreferences + JSON, без лишних библиотек).
 * Позже его можно заменить на БД или синхронизацию с сервером, не трогая экраны.
 */
class MoodStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("mood", Context.MODE_PRIVATE)

    fun loadAll(): List<MoodEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { parse(arr.getJSONObject(it)) }
        } catch (e: JSONException) {
            emptyList()
        }
    }

    fun find(day: String, slot: MoodSlot): MoodEntry? =
        loadAll().firstOrNull { it.day == day && it.slot == slot }

    /** Сохраняет отметку; если за этот день и слот она уже есть, заменяет её. */
    fun save(entry: MoodEntry) {
        val updated = loadAll().filterNot { it.day == entry.day && it.slot == entry.slot } + entry
        val arr = JSONArray()
        updated.forEach { arr.put(toJson(it)) }
        prefs.edit().putString(KEY_ENTRIES, arr.toString()).apply()
    }

    /** Удаляет все отметки (при выходе из аккаунта). */
    fun clear() {
        prefs.edit().remove(KEY_ENTRIES).apply()
    }

    private fun toJson(e: MoodEntry) = JSONObject()
        .put("day", e.day)
        .put("slot", e.slot.name)
        .put("score", e.score)
        .put("tags", JSONArray(e.tags))
        .put("note", e.note)
        .put("ts", e.timestamp)

    private fun parse(o: JSONObject): MoodEntry? = try {
        val tags = o.optJSONArray("tags")
        MoodEntry(
            day = o.getString("day"),
            slot = MoodSlot.valueOf(o.getString("slot")),
            score = o.getInt("score").coerceIn(1, 5),
            tags = if (tags == null) emptyList() else List(tags.length()) { tags.getString(it) },
            note = o.optString("note", ""),
            timestamp = o.getLong("ts")
        )
    } catch (e: Exception) {
        null // повреждённую запись пропускаем, а не роняем приложение
    }

    private companion object {
        const val KEY_ENTRIES = "entries"
    }
}
