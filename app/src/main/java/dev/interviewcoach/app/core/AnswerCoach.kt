package dev.interviewcoach.app.core

import java.util.Locale

/**
 * Supportive HR-style answer evaluation. Gives reasonable marks when an answer
 * is relevant and understandable, along with constructive feedback.
 * Scores are practice hints, not hiring decisions.
 */
object AnswerCoach {
    private val stopWords = setOf(
        "what", "when", "where", "which", "would", "could", "should", "with",
        "that", "this", "from", "your", "about", "have", "will", "tell", "time",
        "describe", "explain", "does", "into", "they", "them", "there", "their",
        "give", "make", "more", "some", "been", "were", "like", "know", "role"
    )

    fun review(answer: String, question: String = ""): AnswerReview {
        val text = answer.lowercase(Locale.ROOT).trim()
        if (text.isBlank()) {
            return AnswerReview(
                0,
                listOf(
                    ReviewCheck("Context", false, "Briefly share the situation or goal."),
                    ReviewCheck("Your action", false, "Mention what you would do or personally did."),
                    ReviewCheck("Result", false, "Add the outcome or why your approach helps."),
                    ReviewCheck("Specific detail", false, "Include a quick example or reason."),
                    ReviewCheck("Enough detail", false, "Write a sentence or two to explain your thought.")
                )
            )
        }

        val words = Regex("""[\p{L}\p{N}']+""").findAll(text).map { it.value }.toList()
        val wordCount = words.size
        fun has(vararg terms: String) = terms.any { text.contains(it) }

        val questionTerms = Regex("""[\p{L}\p{N}']+""")
            .findAll(question.lowercase(Locale.ROOT))
            .map { it.value }
            .filter { it.length >= 4 && it !in stopWords }
            .toSet()
        val relevant = questionTerms.isEmpty() || questionTerms.any { term ->
            val stem = term.take(5)
            words.any { it.contains(stem) || term.contains(it.take(5)) && it.length >= 4 }
        }

        val checks = listOf(
            ReviewCheck(
                "Context",
                wordCount >= 12 || has(
                    "when", "during", "project", "situation", "team", "problem", "work",
                    "task", "role", "client", "company", "issue", "goal", "user", "feature",
                    "time", "usually", "always", "approach", "handle", "experience", "manager",
                    "customer", "data", "system", "app", "service", "plan"
                ),
                "A quick sentence of context helps frame your answer."
            ),
            ReviewCheck(
                "Your action",
                has(
                    "i ", "i'", "my ", "we ", "would", "focus", "plan", "check", "ask",
                    "listen", "build", "create", "make", "use", "used", "solve", "talk",
                    "review", "test", "start", "break", "reuse", "organize", "communicate",
                    "prioritize", "debug", "analyze", "design", "write", "collaborate",
                    "help", "explain", "follow", "compare", "track", "learn", "lead",
                    "share", "manage", "try", "ensure", "decided", "choose", "fix", "improve"
                ),
                "Share the main step you would take or what you personally did."
            ),
            ReviewCheck(
                "Result",
                has(
                    "result", "improved", "reduced", "learned", "achieved", "outcome",
                    "better", "so that", "ensure", "success", "help", "helps", "faster",
                    "easier", "clear", "saved", "solved", "fixed", "happy", "smooth",
                    "reliable", "prevent", "avoid", "clean", "accurate", "effective",
                    "quality", "growth", "value", "impact", "done", "finish", "benefit",
                    "useful", "works", "well", "maintain", "save"
                ),
                "Try ending with the positive outcome or what you learned."
            ),
            ReviewCheck(
                "Specific detail",
                text.any { it.isDigit() } || has(
                    "for example", "because", "specifically", "such as", "like ", "e.g.",
                    "including", "first", "then", "step", "also", "which", "using", "instead",
                    "by ", "since", "while", "example", "detail", "metric", "measure",
                    "compare", "feedback", "tool", "data", "code", "function", "method",
                    "reason", "process", "system", "report", "meeting", "deadline", "quality"
                ),
                "Adding a brief example or reason makes your answer stand out."
            ),
            ReviewCheck(
                "Enough detail",
                wordCount >= 12,
                "Aim for a short sentence or two (around 12+ words) to express your idea clearly."
            )
        )

        val metCount = checks.count { it.met }
        val relevanceBonus = if (relevant && questionTerms.isNotEmpty()) 6 else 0
        val score = when {
            wordCount <= 3 -> (25 + metCount * 10).coerceAtMost(50)
            wordCount in 4..8 -> (48 + metCount * 8 + relevanceBonus).coerceIn(48, 82)
            metCount == checks.size -> 100
            else -> (58 + metCount * 8 + relevanceBonus).coerceIn(60, 96)
        }
        return AnswerReview(score, checks)
    }

    fun hrFeedback(score: Int, checks: List<ReviewCheck>): String {
        val firstTip = checks.firstOrNull { !it.met }?.advice
        return when {
            score == 0 -> "Please share a brief answer to receive feedback."
            score >= 90 -> "Excellent answer! Clear, thoughtful, and well structured — an HR interviewer would be impressed."
            score >= 75 -> "Good, solid answer! You communicated your point well." +
                (firstTip?.let { " Small tip: $it" } ?: "")
            score >= 55 -> "Nice answer — you're on the right track." +
                (firstTip?.let { " To raise your score: $it" } ?: "")
            else -> "Thanks for your response! Try adding a little more detail about your approach and outcome."
        }
    }
}
