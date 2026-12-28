package dev.interviewcoach.app.core

object LiveInterviewFlow {
    const val DURATION_MS = 300_000L
    const val QUESTION_COUNT = 5

    fun question(index: Int, domain: PreparationDomain, role: String, previousAnswer: String = ""): String =
        when (index) {
            0 -> "Hi! Welcome to your 5-minute interview for the $role role. Please introduce yourself and tell me what excites you about this position."
            1 -> if (previousAnswer.trim().split(Regex("\\s+")).size < 12)
                "Thanks for sharing! Could you tell me a bit more — maybe a specific experience that makes you a good fit for the $role role?"
            else "That sounds great! As a $role, how do you usually approach ${CareerCatalog.focus(domain.name, role)}?"
            2 -> domain.lessons.getValue(PreparationStage.ADVANCED).question
            3 -> domain.lessons.getValue(PreparationStage.PRACTICAL).question
            4 -> "Tell me about a difficult problem you solved with a team. What was the outcome?"
            else -> nextHrQuestion(index, domain, role, previousAnswer, emptySet())
        }

    /** Generates real-time HR-style fallback follow-up questions based on the user's answer. */
    fun nextHrQuestion(
        index: Int,
        domain: PreparationDomain,
        role: String,
        previousAnswer: String,
        askedQuestions: Set<String>
    ): String {
        val lower = previousAnswer.lowercase()
        val focus = CareerCatalog.focus(domain.name, role)
        val adaptive = when {
            lower.contains("team") || lower.contains("colleague") || lower.contains("together") ->
                "You mentioned working with others — what was your specific contribution to the team, and how did you handle any differing opinions?"
            lower.contains("deadline") || lower.contains("time") || lower.contains("urgent") ->
                "Good point about timing! How do you decide what to prioritize first when multiple deadlines compete?"
            lower.contains("problem") || lower.contains("issue") || lower.contains("bug") || lower.contains("challenge") ->
                "Interesting challenge. Looking back, what did you learn from that experience and what would you do differently next time?"
            lower.contains("customer") || lower.contains("user") || lower.contains("client") ->
                "I appreciate your focus on users. How did you check that your solution actually met their expectations?"
            lower.contains("learn") || lower.contains("new") || lower.contains("skill") ->
                "It's great that you value learning. What's a new skill you're working on right now for the $role role?"
            else -> null
        }
        if (adaptive != null && adaptive !in askedQuestions) return adaptive

        val pool = listOf(
            "Thanks for that answer! Could you walk me through a concrete example of $focus from your experience?",
            "How do you handle constructive feedback when someone suggests a different way of working?",
            "What kind of work environment or team culture helps you do your best work as a $role?",
            "Tell me about a moment you had to make a quick decision without having all the information.",
            "How would you describe your communication style when collaborating across teams?",
            "What achievement are you most proud of so far, and why does it matter to you?",
            "If you joined us as a $role, what would you focus on in your first 30 days?",
            "What questions do you have about the $role role or how our team works?"
        )
        return pool.firstOrNull { it !in askedQuestions } ?: pool[index % pool.size]
    }
}
