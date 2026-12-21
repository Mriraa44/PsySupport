package com.example.psysupport.data.exercises

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Локальное хранилище прохождений упражнений (SharedPreferences + JSON), как и для отметок настроения. */
class ExerciseStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("exercises", Context.MODE_PRIVATE)

    fun loadAll(): List<ExerciseRun> {
        val raw = prefs.getString(KEY_RUNS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { parse(arr.getJSONObject(it)) }
        } catch (e: JSONException) {
            emptyList()
        }
    }

    fun find(id: Long): ExerciseRun? = loadAll().firstOrNull { it.id == id }

    /** Сохраняет прохождение; если запись с таким id уже есть, заменяет её. */
    fun save(run: ExerciseRun) {
        val updated = loadAll().filterNot { it.id == run.id } + run
        val arr = JSONArray()
        updated.forEach { arr.put(toJson(it)) }
        prefs.edit().putString(KEY_RUNS, arr.toString()).apply()
    }

    /** Удаляет всё (при выходе из аккаунта). */
    fun clear() {
        prefs.edit().remove(KEY_RUNS).apply()
    }

    private fun toJson(r: ExerciseRun): JSONObject {
        val answers = JSONObject()
        r.answers.forEach { (k, v) -> answers.put(k, JSONArray(v)) }
        return JSONObject()
            .put("id", r.id)
            .put("ex", r.exerciseId)
            .put("status", r.status.name)
            .put("answers", answers)
            .put("skipReason", r.skipReason)
            .put("skipComment", r.skipComment)
            .put("mood", r.moodAfter ?: JSONObject.NULL)
            .put("note", r.noteAfter)
            .put("ts", r.timestamp)
    }

    private fun parse(o: JSONObject): ExerciseRun? = try {
        val answersJson = o.optJSONObject("answers")
        val answers = HashMap<String, List<String>>()
        answersJson?.keys()?.forEach { key ->
            val arr = answersJson.getJSONArray(key)
            answers[key] = List(arr.length()) { arr.getString(it) }
        }
        ExerciseRun(
            id = o.getLong("id"),
            exerciseId = o.getString("ex"),
            status = RunStatus.valueOf(o.getString("status")),
            answers = answers,
            skipReason = o.optString("skipReason", ""),
            skipComment = o.optString("skipComment", ""),
            moodAfter = if (o.isNull("mood")) null else o.getInt("mood").coerceIn(1, 5),
            noteAfter = o.optString("note", ""),
            timestamp = o.getLong("ts")
        )
    } catch (e: Exception) {
        null // повреждённую запись пропускаем, а не роняем приложение
    }

    private companion object {
        const val KEY_RUNS = "runs"
    }
}
