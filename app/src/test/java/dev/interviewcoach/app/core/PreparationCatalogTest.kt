package dev.interviewcoach.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreparationCatalogTest {
    @Test fun everyDomainHasRolesAndAllStudyStages() {
        val domains = PreparationCatalog.domains
        assertTrue(domains.isNotEmpty())
        assertEquals(domains.size, domains.map { it.name }.distinct().size)
        domains.forEach { domain ->
            assertTrue(domain.roles.isNotEmpty())
            assertEquals(PreparationStage.entries.toSet(), domain.lessons.keys)
            domain.lessons.values.forEach { lesson ->
                assertTrue(lesson.topic.isNotBlank())
                assertTrue(lesson.question.isNotBlank())
                assertTrue(lesson.explanation.isNotBlank())
            }
            assertTrue(domain.lessons.getValue(PreparationStage.PRACTICAL).steps.isNotEmpty())
        }
    }

    @Test fun careerFamiliesProvideRoleFocusAndStudyPrompts() {
        assertTrue(CareerCatalog.domains.size >= 15)
        CareerCatalog.domains.forEach { domain ->
            domain.roles.forEach { role ->
                assertTrue(CareerCatalog.focus(domain.name, role).isNotBlank())
                PreparationStage.entries.forEach { stage ->
                    assertTrue(CareerCatalog.extraPrompts(domain, role, stage).isNotEmpty())
                }
            }
        }
    }

    @Test fun searchMatchesDomainsRolesAndFocus() {
        assertTrue(CareerCatalog.matches("Human Resources", "Recruiter", "human resources"))
        assertTrue(CareerCatalog.matches("Human Resources", "Recruiter", "candidate screening"))
        assertTrue(CareerCatalog.matches("Education & Training", "Teacher", "teacher"))
        assertTrue(!CareerCatalog.matches("Education & Training", "Teacher", "accountant"))
    }
}
