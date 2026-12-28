package dev.interviewcoach.app.data

import android.content.Context
import dev.interviewcoach.app.core.PracticeRecord
import org.json.JSONArray
import org.json.JSONObject

class PracticeHistory(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("coach_history", Context.MODE_PRIVATE)

    fun read(): List<PracticeRecord> = try {
        val array = JSONArray(prefs.getString("records", "[]") ?: "[]")
        (0 until array.length()).mapNotNull { i ->
            val item = array.optJSONObject(i) ?: return@mapNotNull null
            PracticeRecord(item.getString("id"), item.getString("role"), item.getString("level"),
                item.getString("question"), item.getString("answer"), item.getInt("score"),
                item.getLong("createdAt"))
        }
    } catch (_: Exception) {
        emptyList()
    }

    fun save(records: List<PracticeRecord>) {
        val array = JSONArray()
        records.take(100).forEach { record ->
            array.put(JSONObject().apply {
                put("id", record.id)
                put("role", record.role)
                put("level", record.level)
                put("question", record.question)
                put("answer", record.answer)
                put("score", record.score)
                put("createdAt", record.createdAt)
            })
        }
        prefs.edit().putString("records", array.toString()).apply()
    }
}
