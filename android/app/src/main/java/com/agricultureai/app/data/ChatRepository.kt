package com.agricultureai.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedChatMessage(val content: String, val isUser: Boolean)

class ChatRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "agriculture_ai_conversations", Context.MODE_PRIVATE
    )

    fun load(): List<SavedChatMessage> = try {
        val array = JSONArray(prefs.getString("messages", "[]"))
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            val content = item.optString("content")
            if (content.isBlank()) null
            else SavedChatMessage(content, item.optBoolean("isUser"))
        }.takeLast(100)
    } catch (_: Exception) {
        emptyList()
    }

    fun save(messages: List<SavedChatMessage>) {
        val array = JSONArray()
        messages.takeLast(100).forEach {
            array.put(JSONObject().apply {
                put("content", it.content.take(4000))
                put("isUser", it.isUser)
            })
        }
        prefs.edit().putString("messages", array.toString()).apply()
    }

    fun clear() {
        prefs.edit().remove("messages").apply()
    }
}
