package dev.interviewcoach.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MockInterviewTest {
    @Test fun sessionsIncludeTechnicalScenarioAndHrQuestions() {
        PreparationCatalog.domains.forEach { domain ->
            val questions = MockInterview.questions(domain, domain.roles.first())
            assertEquals(4, questions.size)
            assertEquals(listOf("Technical", "Technical", "Scenario", "HR"), questions.map { it.type })
            assertTrue(questions.all { it.role == domain.roles.first() && it.text.isNotBlank() })
        }
    }

    @Test fun reportSummarizesStructureAndIncludesAnswers() {
        val detailed = "When our team had a problem, I improved the process because it was slow. " +
            "For example, I measured the result and reduced the waiting time for everyone on the team."
        val report = MockReport("id", "Data Analytics", "Data Analyst", 1L, listOf(
            MockAnswer("Question one", detailed, "Technical"),
            MockAnswer("Question two", "", "HR")
        ))
        assertEquals(50, report.average)
        assertTrue(report.checkSummary().all { it.second == 1 })
        assertTrue(report.asText().contains("Question one"))
        assertTrue(report.asText().contains("technical accuracy"))
    }
}
