package dev.interviewcoach.app.data

import android.content.Context
import dev.interviewcoach.app.core.MockAnswer
import dev.interviewcoach.app.core.MockReport
import dev.interviewcoach.app.core.InterviewTurnFeedback
import org.json.JSONArray
import org.json.JSONObject

class MockReports(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("mock_reports", Context.MODE_PRIVATE)

    fun read(): List<MockReport> = try {
        val array = JSONArray(prefs.getString("reports", "[]") ?: "[]")
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            val answers = item.optJSONArray("answers") ?: return@mapNotNull null
            MockReport(item.getString("id"), item.getString("domain"), item.getString("role"),
                item.getLong("createdAt"), (0 until answers.length()).map { i ->
                    val answer = answers.getJSONObject(i)
                    MockAnswer(answer.getString("question"), answer.getString("answer"), answer.getString("category"))
                }, item.optJSONArray("aiTurns")?.let { turns ->
                    (0 until turns.length()).map { i ->
                        val turn = turns.getJSONObject(i)
                        InterviewTurnFeedback(turn.getInt("score"), turn.getString("feedback"), turn.optInt("answerIndex", i))
                    }
                } ?: emptyList())
        }
    } catch (_: Exception) {
        emptyList()
    }

    fun save(reports: List<MockReport>) {
        val array = JSONArray()
        reports.take(30).forEach { report ->
            array.put(JSONObject().apply {
                put("id", report.id)
                put("domain", report.domain)
                put("role", report.role)
                put("createdAt", report.createdAt)
                put("aiTurns", JSONArray().apply {
                    report.aiTurns.forEach { turn ->
                        put(JSONObject().put("score", turn.score).put("feedback", turn.feedback).put("answerIndex", turn.answerIndex))
                    }
                })
                put("answers", JSONArray().apply {
                    report.answers.forEach { answer ->
                        put(JSONObject().apply {
                            put("question", answer.question)
                            put("answer", answer.answer)
                            put("category", answer.category)
                        })
                    }
                })
            })
        }
        prefs.edit().putString("reports", array.toString()).apply()
    }
}
