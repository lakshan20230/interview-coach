package dev.interviewcoach.app.core

import java.util.UUID

object OfflineQuestions {
    val roles = listOf("Software Engineer", "Data Analyst", "Product Manager", "General")
    val levels = listOf("Beginner", "Intermediate", "Advanced")
    val types = listOf("Technical", "Behavioral")

    private val technical = mapOf(
        "Software Engineer" to listOf(
            "What is a function, and when would you use one?",
            "How would you break a large feature into smaller parts?",
            "How would you investigate a feature that becomes slow as usage grows?",
            "How do you make your code easy for teammates to read and maintain?",
            "What steps do you take when debugging an unexpected crash or bug?",
            "How do you decide whether to write automated tests for a new change?",
            "How would you design a simple API for saving and retrieving user data?",
            "When would you choose simplicity over optimizing for speed early?"
        ),
        "Data Analyst" to listOf(
            "What is the difference between a mean and a median?",
            "How would you handle missing values in a dataset?",
            "How would you check whether a change in a metric is meaningful?",
            "How do you explain a complex chart or insight to a non-technical team?",
            "What checks do you run to make sure your data is accurate before reporting?",
            "How would you investigate a sudden drop in weekly active users?",
            "How do you pick the right KPIs for a new business goal?",
            "How would you compare two marketing channels using historical data?"
        ),
        "Product Manager" to listOf(
            "How do you define a product's main user?",
            "How would you prioritize two competing feature requests?",
            "How would you evaluate a launch that missed its goal?",
            "How do you gather useful feedback from customers after a release?",
            "How do you balance quick customer requests with a long-term roadmap?",
            "How would you write clear success metrics for a new feature?",
            "How do you handle disagreement between engineering and design priorities?",
            "What makes a great onboarding experience for new users?"
        ),
        "General" to listOf(
            "How do you plan your work for a busy week?",
            "How would you learn a new tool for an upcoming task?",
            "How would you make a decision with incomplete information?",
            "How do you stay organized when juggling multiple priorities?",
            "How do you check the quality of your work before sharing it?",
            "What helps you communicate clearly with people outside your team?",
            "How do you approach a problem you haven't seen before?",
            "How do you keep improving your skills over time?"
        )
    )

    private val behavioral = listOf(
        "Tell me about a time you worked with a team.",
        "Describe a difficult deadline and how you handled it.",
        "Tell me about a decision you would make differently today.",
        "Tell me about a time you helped a teammate who was stuck.",
        "Describe a situation where you received constructive feedback and acted on it.",
        "Tell me about a time priorities changed suddenly and how you adapted.",
        "Share an example of a project or task you are proud of.",
        "Describe a disagreement at work and how you resolved it respectfully.",
        "Tell me about a time you took ownership of a mistake.",
        "Describe a moment when you had to explain something complex simply.",
        "Tell me about a goal you set for yourself and how you achieved it.",
        "Share a time when you improved a process or made something easier for your team."
    )

    private val followUps = listOf(
        "How did you decide what to do first?",
        "Describe a time you received useful feedback.",
        "How did you measure the outcome, and what did you learn?"
    )

    private val hrScenarios = listOf(
        "Walk me through your approach when starting a brand-new assignment as a %s.",
        "What strengths make you effective in a %s role?",
        "How do you stay calm when two urgent %s tasks arrive at the same time?",
        "Describe a challenge related to %s and how you handled it.",
        "How would you explain the importance of %s to someone outside your team?",
        "What would your first 30 days look like if you joined our team as a %s?",
        "Tell me about a time you had to learn something new quickly to handle %s.",
        "How do you measure whether you're doing a great job as a %s?",
        "A stakeholder disagrees with your plan for %s. How do you respond?",
        "How do you keep improving your skills in %s?"
    )

    fun forSelection(role: String, level: String, type: String): List<PracticeQuestion> {
        val index = levels.indexOf(level).coerceAtLeast(0)
        val first = if (type == "Behavioral") behavioral[index] else
            (technical[role] ?: technical.getValue("General"))[index]
        return listOf(first, followUps[index]).mapIndexed { i, text ->
            PracticeQuestion("local-$role-$level-$type-$i", role, level, type, text,
                "Give the context, explain your action and finish with the result.")
        }
    }

    /** Generates an unlimited, varied, role-specific question bank avoiding repeats. */
    fun buildRolePool(
        domain: PreparationDomain,
        role: String,
        level: String,
        type: String
    ): List<PracticeQuestion> {
        val focus = CareerCatalog.focus(domain.name, role)
        val basicLesson = domain.lessons.getValue(PreparationStage.BASIC)
        val advancedLesson = domain.lessons.getValue(PreparationStage.ADVANCED)
        val practicalLesson = domain.lessons.getValue(PreparationStage.PRACTICAL)
        val tip = "Share brief context, your action, and the outcome."

        val texts = mutableListOf<String>()
        if (type == "Behavioral") {
            texts += behavioral
            texts += listOf(
                "Tell me about a time you handled $focus under a tight deadline.",
                "Describe a time you collaborated with others to solve a $focus challenge.",
                "Share an example of feedback that helped you grow as a $role.",
                "Tell me about a mistake you made while working on ${basicLesson.topic.lowercase()} and what you learned.",
                "Describe how you handled competing priorities as a $role.",
                "Tell me about a decision you made around $focus that had a positive impact.",
                "How have you mentored or supported someone new to $focus?",
                "What motivates you most about working as a $role?"
            )
            texts += hrScenarios.mapIndexed { i, template ->
                if (i in listOf(0, 1, 2, 4, 5, 7)) template.format(role) else template.format(focus)
            }
        } else {
            val specific = technical[role]
            if (specific != null) texts += specific
            texts += listOf(
                basicLesson.question,
                advancedLesson.question,
                practicalLesson.question,
                "As a $role, how would you apply $focus in a real project?",
                "What common mistake should a $level $role avoid when working with $focus?",
                "How would you evaluate the quality of work related to $focus?",
                "How would you explain ${basicLesson.topic} to a beginner joining your $role team?",
                "What trade-offs do you consider when tackling ${advancedLesson.topic.lowercase()} as a $role?",
                "If a project involving $focus ran behind schedule, what steps would you take?",
                "What tools, habits, or methods help you excel in $focus?",
                "How do you stay up to date with best practices for a $role?",
                "Walk me through how you would start a new ${advancedLesson.topic.lowercase()} task for a $level role."
            )
            PreparationStage.entries.forEach { stage ->
                texts += CareerCatalog.extraPrompts(domain, role, stage).map { it.first }
            }
            if (specific == null) texts += technical.getValue("General").take(4)
        }

        return texts.distinct().mapIndexed { idx, text ->
            PracticeQuestion("gen-$role-$level-$type-$idx", role, level, type, text, tip)
        }
    }

    /** Picks a fresh question for unlimited practice; never runs out even after many questions. */
    fun nextQuestion(
        domain: PreparationDomain,
        role: String,
        level: String,
        type: String,
        askedTexts: Set<String>,
        remotePool: List<PracticeQuestion> = emptyList(),
        step: Int = 0
    ): PracticeQuestion {
        val combined = (remotePool + buildRolePool(domain, role, level, type))
            .distinctBy { it.text.trim().lowercase() }
        val unasked = combined.filter { it.text !in askedTexts }
        if (unasked.isNotEmpty()) {
            return unasked.random().copy(
                id = "q-${UUID.randomUUID()}",
                role = role,
                level = level,
                type = type
            )
        }
        val focus = CareerCatalog.focus(domain.name, role)
        val round = (step / combined.size.coerceAtLeast(1)) + 1
        val dynamicVariants = listOf(
            "Scenario #$round: A new stakeholder asks you to change direction on $focus. As a $role, how do you handle it?",
            "Scenario #$round: You notice a recurring issue with $focus affecting your team. What steps would you take?",
            "Scenario #$round: If you had to deliver a $level $role project focused on $focus in half the time, what would you prioritize?",
            "Scenario #$round: Tell me about a real or hypothetical win involving $focus and how you would measure success.",
            "Scenario #$round: A junior teammate asks for advice on $focus. What three tips would you share as a $role?"
        )
        val text = dynamicVariants[step % dynamicVariants.size]
        return PracticeQuestion(
            id = "dyn-${UUID.randomUUID()}",
            role = role,
            level = level,
            type = type,
            text = text,
            tip = "Share brief context, your action, and the outcome."
        )
    }

    fun findDomainForRole(role: String): PreparationDomain =
        PreparationCatalog.domains.firstOrNull { domain ->
            domain.roles.any { it.equals(role, ignoreCase = true) }
        } ?: PreparationCatalog.domains.last()
}
