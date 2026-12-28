package dev.interviewcoach.app.core

import org.junit.Assert.*
import org.junit.Test

class OfflineQuestionsTest {
    @Test fun everySelectionHasQuestions() {
        for (role in OfflineQuestions.roles) for (level in OfflineQuestions.levels)
            for (type in OfflineQuestions.types) {
                val questions = OfflineQuestions.forSelection(role, level, type)
                assertEquals(2, questions.size)
                assertTrue(questions.all { it.text.isNotBlank() && it.role == role && it.level == level && it.type == type })
                assertEquals(questions.size, questions.map { it.id }.distinct().size)
            }
    }

    @Test fun unlimitedPracticeSupportsAnyCatalogRoleAndAvoidsRepeats() {
        val domain = PreparationCatalog.domains.first { it.name == "Accounting & Finance" }
        val role = domain.roles.first()
        val asked = mutableSetOf<String>()
        repeat(15) { step ->
            val q = OfflineQuestions.nextQuestion(domain, role, "Intermediate", "Technical", asked, step = step)
            assertEquals(role, q.role)
            assertTrue(q.text.isNotBlank())
            asked += q.text
        }
        assertTrue("Expected varied questions, got ${asked.size}", asked.size >= 12)
    }

    @Test fun findDomainLocatesCatalogRoles() {
        val accountantDomain = OfflineQuestions.findDomainForRole("Accountant")
        assertEquals("Accounting & Finance", accountantDomain.name)
    }
}
