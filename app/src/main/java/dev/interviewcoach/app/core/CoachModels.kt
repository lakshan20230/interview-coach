package dev.interviewcoach.app.core

data class PracticeQuestion(
    val id: String,
    val role: String,
    val level: String,
    val type: String,
    val text: String,
    val tip: String
)

data class PracticeRecord(
    val id: String,
    val role: String,
    val level: String,
    val question: String,
    val answer: String,
    val score: Int,
    val createdAt: Long
)

data class AnswerReview(val score: Int, val checks: List<ReviewCheck>)
data class ReviewCheck(val label: String, val met: Boolean, val advice: String)
