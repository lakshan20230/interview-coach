package dev.interviewcoach.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JobDescriptionCoachTest {
    @Test fun extractsSkillsAndCreatesInterview() {
        val analysis = JobDescriptionCoach.analyze(
            "Data Analyst\nRequired skills include SQL, Excel and Statistics.\n" +
                "Three years of experience required.\nResponsibilities include analyzing data.\n" +
                "Bachelor degree preferred.", "sample.txt")
        assertTrue(analysis.skills.containsAll(listOf("SQL", "Excel", "Statistics")))
        assertTrue(analysis.experience.isNotEmpty())
        assertTrue(analysis.qualifications.isNotEmpty())
        assertTrue(analysis.responsibilities.isNotEmpty())
        assertEquals(5, analysis.questions.size)
        assertEquals(4, analysis.mockQuestions().size)
        assertEquals("HR", analysis.mockQuestions().last().type)
    }

    @Test fun skillMatchingUsesWordBoundaries() {
        val analysis = JobDescriptionCoach.analyze("Developer using JavaScript and Android", "pasted")
        assertTrue("JavaScript" in analysis.skills)
        assertTrue("Java" !in analysis.skills)
        assertEquals("Software Development", analysis.domain.name)
    }
}
