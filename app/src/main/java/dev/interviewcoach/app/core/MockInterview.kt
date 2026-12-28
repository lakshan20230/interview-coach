package dev.interviewcoach.app.core

data class MockAnswer(val question: String, val answer: String, val category: String)

data class InterviewTurnFeedback(val score: Int, val feedback: String, val answerIndex: Int = 0)

data class MockReport(
    val id: String,
    val domain: String,
    val role: String,
    val createdAt: Long,
    val answers: List<MockAnswer>,
    val aiTurns: List<InterviewTurnFeedback> = emptyList()
) {
    val reviews: List<AnswerReview> get() = answers.map { AnswerCoach.review(it.answer) }
    val average: Int get() = if (answers.isEmpty()) 0 else reviews.map { it.score }.average().toInt()

    fun checkSummary(): List<Triple<String, Int, String>> {
        return reviews.flatMap { it.checks }.groupBy { it.label }.map { (label, checks) ->
            Triple(label, checks.count { it.met }, checks.first().advice)
        }
    }

    fun asText(): String = buildString {
        appendLine("Interview Coach — Mock interview report")
        appendLine("$domain · $role")
        appendLine("Answer structure score: $average/100")
        appendLine("This score checks writing structure and detail, not technical accuracy.")
        if (aiTurns.isNotEmpty()) {
            appendLine()
            appendLine("AI practice score: ${aiTurns.map { it.score }.average().toInt()}/100")
            aiTurns.forEach { turn ->
                appendLine("Answer ${turn.answerIndex + 1}: ${turn.score}/100")
                appendLine(turn.feedback)
            }
        }
        appendLine()
        checkSummary().forEach { (label, count, advice) ->
            appendLine("$label: $count/${answers.size}")
            if (count < answers.size) appendLine("Practice tip: $advice")
        }
        answers.forEachIndexed { index, item ->
            appendLine()
            appendLine("${index + 1}. ${item.question}")
            appendLine(item.answer)
        }
    }
}

object MockInterview {
    fun questions(domain: PreparationDomain, role: String): List<PracticeQuestion> =
        PreparationStage.entries.map { stage ->
            PracticeQuestion("mock-${domain.name}-${stage.name}", role, stage.title,
                if (stage == PreparationStage.PRACTICAL) "Scenario" else "Technical",
                if (stage == PreparationStage.BASIC)
                    "As a $role, how would you apply ${CareerCatalog.focus(domain.name, role)}?"
                else domain.lessons.getValue(stage).question, "")
        } + PracticeQuestion("mock-behavioral", role, "Behavioral", "HR",
            "Tell me about a time you solved a difficult problem with a team.", "")
}
