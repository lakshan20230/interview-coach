package dev.interviewcoach.app.core

enum class PreparationStage(val title: String, val description: String) {
    BASIC("Basic", "Build your foundation"),
    ADVANCED("Advanced", "Explore deeper concepts"),
    PRACTICAL("Practice", "Work through a scenario")
}

data class PreparationLesson(
    val topic: String,
    val question: String,
    val explanation: String,
    val steps: List<String> = emptyList()
)

data class PreparationDomain(
    val name: String,
    val roles: List<String>,
    val lessons: Map<PreparationStage, PreparationLesson>
)

/** Offline starting material. Each domain has one lesson per stage. */
object PreparationCatalog {
    private fun domain(
        name: String, roles: List<String>,
        basic: PreparationLesson, advanced: PreparationLesson, practical: PreparationLesson
    ) = PreparationDomain(name, roles, mapOf(
        PreparationStage.BASIC to basic,
        PreparationStage.ADVANCED to advanced,
        PreparationStage.PRACTICAL to practical
    ))

    private val starterDomains = listOf(
        domain("Software Development", listOf("Software Engineer", "Android Developer", "Backend Developer"),
            PreparationLesson("Functions", "What is a function and why use one?",
                "A function groups a reusable task behind a name. Inputs can vary while the same logic is reused."),
            PreparationLesson("Performance", "How would you investigate a slow application screen?",
                "Measure the slow interaction first. Compare rendering and data-loading time, then optimize the largest measured delay."),
            PreparationLesson("Feature design", "A screen loads slowly after adding a large list. How would you approach it?",
                "Measure the delay before changing the implementation.", listOf(
                    "Reproduce the delay with a realistic list.", "Measure data loading and rendering separately.",
                    "Load only visible items and measure again."))),
        domain("Data Analytics", listOf("Data Analyst", "Business Analyst", "BI Analyst"),
            PreparationLesson("Summary statistics", "When is the median useful?",
                "The median is the middle value after sorting. It is often more representative than the mean when values contain large outliers."),
            PreparationLesson("Cohort analysis", "Why compare users in cohorts?",
                "Cohorts group people by a shared starting point. Comparing their behavior over equal periods helps distinguish changes in retention from changes in audience mix."),
            PreparationLesson("Metric changes", "Sales rose this month. How would you check what changed?",
                "Separate changes in volume, price and product mix.", listOf(
                    "Check that both periods use the same definitions.", "Compare orders, average order value and product mix.",
                    "Break down the change by segment and note limitations."))),
        domain("Database Administration", listOf("Database Administrator", "Database Developer"),
            PreparationLesson("Relational tables", "What is a primary key?",
                "A primary key uniquely identifies a row. A foreign key can reference a key in another table."),
            PreparationLesson("Query performance", "What trade-offs do indexes introduce?",
                "Indexes can speed up reads by helping locate rows. They also consume storage and add work when rows change."),
            PreparationLesson("Slow queries", "A reporting query is slow. How would you investigate?",
                "Inspect the query plan and workload before changing indexes.", listOf(
                    "Reproduce the query with representative data.", "Inspect the plan for expensive operations.",
                    "Compare an appropriate query or index change against the baseline."))),
        domain("Cloud Computing", listOf("Cloud Engineer", "Cloud Architect"),
            PreparationLesson("Compute models", "How do virtual machines and managed services differ?",
                "Virtual machines give you more control over the operating system. Managed services take on more routine platform work."),
            PreparationLesson("Scaling", "How would you choose a scaling signal?",
                "Choose a signal tied to demand, such as request rate or queue depth. Observe latency and capacity to validate the choice."),
            PreparationLesson("Traffic spikes", "A service gets a short traffic spike. How would you plan capacity?",
                "Estimate demand and validate capacity with a realistic load test.", listOf(
                    "Measure baseline throughput and latency.", "Estimate peak demand and capacity limits.",
                    "Test scaling behavior and review cost."))),
        domain("IT Support", listOf("Support Specialist", "Service Desk Analyst"),
            PreparationLesson("Issue triage", "What information helps you triage a support ticket?",
                "Capture the symptoms, when they began, who is affected and the steps to reproduce the issue."),
            PreparationLesson("Recurring incidents", "How would you investigate a recurring support issue?",
                "Compare incidents for common conditions, document evidence and identify a repeatable cause before proposing a fix."),
            PreparationLesson("Application support", "Several users report an application freezing. What would you do?",
                "Determine the scope and collect reproducible details.", listOf(
                    "Ask when the issue started and which versions are affected.", "Reproduce it with the same steps.",
                    "Document findings and escalate with useful evidence if needed."))),
        domain("Software Testing", listOf("QA Engineer", "Test Automation Engineer"),
            PreparationLesson("Test cases", "What makes a useful test case?",
                "A test case describes the starting conditions, actions and expected result so another tester can repeat it."),
            PreparationLesson("Test coverage", "How would you prioritize tests for a release?",
                "Consider impact, likelihood of failure and recent changes. Cover critical paths and important edge cases first."),
            PreparationLesson("Checkout testing", "How would you test a new checkout form?",
                "Cover the main path and meaningful boundary cases.", listOf(
                    "List required fields and expected outcomes.", "Test valid, missing and boundary values.",
                    "Record failures with repeatable steps."))),
        domain("Artificial Intelligence", listOf("ML Engineer", "AI Application Developer"),
            PreparationLesson("Model training", "What is the purpose of a test dataset?",
                "A test dataset estimates how a trained model performs on unseen examples. Keep it separate from training data."),
            PreparationLesson("Model evaluation", "Why can accuracy be misleading?",
                "When one class dominates, a model can achieve high accuracy while missing important cases. Examine precision and recall as well."),
            PreparationLesson("Prediction quality", "A classifier performs well in training but poorly in use. What would you check?",
                "Compare training and real-world data and examine generalization.", listOf(
                    "Evaluate on a held-out dataset.", "Compare data distributions and error patterns.",
                    "Test improvements on fresh examples.")))
    ) + CareerCatalog.domains

    val domains = starterDomains
}
