package com.example.psysupport.data.messages

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Сообщение в переписке со специалистами. */
data class ChatMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
    val timestamp: Long
)

/**
 * Источник сообщений. Экран работает только с этим интерфейсом, поэтому, когда появится сервер,
 * достаточно написать вторую реализацию (запросы к API, получение ответов) и подставить её
 * в [MessageRepositories.create]. Сам экран менять не придётся.
 */
interface MessageRepository {
    /** Пояснение под шапкой, пока сервера нет. У серверной реализации должно быть null. */
    val deliveryNote: String?

    fun load(): List<ChatMessage>

    /** Отправляет сообщение учащегося и возвращает его уже сохранённым. */
    suspend fun send(text: String): ChatMessage

    /** Стирает переписку на устройстве (при выходе из аккаунта). */
    fun clear()
}

object MessageRepositories {
    /** Здесь выбирается реализация. Позже заменить на серверную. */
    fun create(context: Context): MessageRepository = LocalMessageRepository(context)
}

/** Пока сервера нет: сообщения хранятся только на устройстве. */
class LocalMessageRepository(context: Context) : MessageRepository {

    private val prefs = context.applicationContext
        .getSharedPreferences("messages", Context.MODE_PRIVATE)

    override val deliveryNote: String =
        "Пока сообщения хранятся на этом устройстве. Специалисты увидят их, когда заработает подключение к серверу."

    override fun load(): List<ChatMessage> {
        val raw = prefs.getString(KEY, null)
        if (raw == null) {
            // первое открытие: приветствие от специалистов, как в макете
            val welcome = ChatMessage(
                id = System.currentTimeMillis(),
                fromUser = false,
                text = "Привет! Здесь можно написать специалисту, если хочется поделиться или о чём-то спросить. " +
                    "Отвечают в рабочее время.",
                timestamp = System.currentTimeMillis()
            )
            write(listOf(welcome))
            return listOf(welcome)
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { parse(arr.getJSONObject(it)) }.sortedBy { it.timestamp }
        } catch (e: JSONException) {
            emptyList()
        }
    }

    override suspend fun send(text: String): ChatMessage {
        val now = System.currentTimeMillis()
        val message = ChatMessage(id = now, fromUser = true, text = text.trim(), timestamp = now)
        write(load() + message)
        return message
    }

    override fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    private fun write(messages: List<ChatMessage>) {
        val arr = JSONArray()
        messages.forEach {
            arr.put(JSONObject().put("id", it.id).put("user", it.fromUser).put("text", it.text).put("ts", it.timestamp))
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private fun parse(o: JSONObject): ChatMessage? = try {
        ChatMessage(o.getLong("id"), o.getBoolean("user"), o.getString("text"), o.getLong("ts"))
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val KEY = "messages"
    }
}
