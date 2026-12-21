package com.example.psysupport.data.notes

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Личная заметка (дневник состояния). Видна только самому учащемуся. */
data class Note(val id: Long, val text: String, val timestamp: Long)

/** Локальное хранилище личных заметок (SharedPreferences + JSON). */
class NoteStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("notes", Context.MODE_PRIVATE)

    /** Сначала новые. */
    fun loadAll(): List<Note> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { parse(arr.getJSONObject(it)) }
                .sortedByDescending { it.timestamp }
        } catch (e: JSONException) {
            emptyList()
        }
    }

    /** Добавляет заметку или заменяет существующую с тем же id. */
    fun save(note: Note) = write(loadAll().filterNot { it.id == note.id } + note)

    fun delete(id: Long) = write(loadAll().filterNot { it.id == id })

    /** Удаляет все заметки (при выходе из аккаунта). */
    fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    private fun write(notes: List<Note>) {
        val arr = JSONArray()
        notes.forEach { arr.put(JSONObject().put("id", it.id).put("text", it.text).put("ts", it.timestamp)) }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private fun parse(o: JSONObject): Note? = try {
        Note(o.getLong("id"), o.getString("text"), o.getLong("ts"))
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val KEY = "notes"
    }
}
