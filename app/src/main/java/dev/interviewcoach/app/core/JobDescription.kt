package dev.interviewcoach.app.core

import java.util.Locale

data class JdQuestion(val category: String, val question: String, val answerGuide: String)

data class JdAnalysis(
    val source: String,
    val title: String,
    val domain: PreparationDomain,
    val skills: List<String>,
    val qualifications: List<String>,
    val experience: List<String>,
    val responsibilities: List<String>,
    val questions: List<JdQuestion>
) {
    fun mockQuestions(): List<PracticeQuestion> = questions.filter { it.category != "Exercise" }
        .take(4).mapIndexed { index, item ->
            PracticeQuestion("jd-$index", title, item.category, item.category, item.question, "")
        }
}

/** Offline keyword-based preparation. Results are suggestions for practice. */
object JobDescriptionCoach {
    private val skillNames = listOf("Kotlin", "Java", "Python", "JavaScript", "TypeScript", "SQL",
        "Android", "React", "Excel", "Power BI", "Tableau", "Statistics", "PostgreSQL", "MySQL",
        "AWS", "Azure", "Google Cloud", "Docker", "Kubernetes", "Jira", "Selenium", "Appium",
        "Machine Learning", "TensorFlow", "PyTorch", "Data Analysis", "APIs", "Troubleshooting")
    private val domainTerms = mapOf(
        "Software Development" to listOf("Kotlin", "Java", "JavaScript", "TypeScript", "Android", "React", "APIs"),
        "Data Analytics" to listOf("Excel", "Power BI", "Tableau", "Statistics", "Data Analysis"),
        "Database Administration" to listOf("SQL", "PostgreSQL", "MySQL", "database"),
        "Cloud Computing" to listOf("AWS", "Azure", "Google Cloud", "Docker", "Kubernetes"),
        "IT Support" to listOf("Troubleshooting", "support", "service desk"),
        "Software Testing" to listOf("Selenium", "Appium", "testing", "QA"),
        "Artificial Intelligence" to listOf("Machine Learning", "TensorFlow", "PyTorch", "AI")
    )

    fun analyze(text: String, source: String): JdAnalysis {
        val clean = text.trim().take(60000)
        require(clean.isNotBlank()) { "Add a job description first." }
        fun containsTerm(term: String) = Regex("(?i)(?<![\\p{L}\\p{N}])" +
            Regex.escape(term) + "(?![\\p{L}\\p{N}])").containsMatchIn(clean)
        val skills = skillNames.filter { containsTerm(it) }
        val ranked = PreparationCatalog.domains.map { item ->
            val score = domainTerms[item.name].orEmpty().count { containsTerm(it) } +
                item.roles.count { containsTerm(it) } * 3 + if (containsTerm(item.name)) 2 else 0
            item to score
        }.maxByOrNull { it.second }
        val domain = ranked?.takeIf { it.second > 0 }?.first
            ?: PreparationCatalog.domains.first { it.name == "Other Careers" }
        val lines = clean.lines().map { it.trim().trimStart('•', '-', '*', ' ') }
            .filter { it.length in 12..300 }.distinct()
        fun matching(vararg terms: String) = lines.filter { line ->
            terms.any { line.contains(it, ignoreCase = true) }
        }.take(5)
        val title = clean.lines().firstOrNull { it.isNotBlank() }?.trim()?.take(70) ?: "Job role"
        val topic = skills.firstOrNull() ?: domain.lessons.getValue(PreparationStage.BASIC).topic
        val advanced = domain.lessons.getValue(PreparationStage.ADVANCED)
        val practical = domain.lessons.getValue(PreparationStage.PRACTICAL)
        val questions = listOf(
            JdQuestion("Basic", "What are the fundamentals of $topic, and where would you use it?",
                "Define the concept, give a simple example and explain its purpose."),
            JdQuestion("Advanced", "For this role, ${advanced.question.replaceFirstChar { it.lowercase(Locale.ROOT) }}",
                advanced.explanation),
            JdQuestion("Scenario", practical.question, practical.explanation),
            JdQuestion("HR", "Why are you interested in this role, and how does your experience fit its responsibilities?",
                "Connect one relevant experience to a responsibility and explain the outcome."),
            JdQuestion("Exercise", "Practice explaining this scenario step by step: ${practical.question}",
                practical.steps.joinToString("\n") { "• $it" })
        )
        return JdAnalysis(source, title, domain, skills,
            matching("qualification", "degree", "bachelor", "master", "certification", "graduate"),
            matching("experience", "years", "year of", "prior work"),
            matching("responsib", "you will", "develop", "maintain", "analyze", "manage", "build"),
            questions)
    }
}
