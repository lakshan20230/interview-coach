package dev.interviewcoach.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveInterviewFlowTest {
    private val domain = PreparationCatalog.domains.first()
    private val role = domain.roles.first()

    @Test fun startsWithIntroductionAndFitsFiveMinutes() {
        assertEquals(300_000L, LiveInterviewFlow.DURATION_MS)
        assertEquals(5, LiveInterviewFlow.QUESTION_COUNT)
        assertTrue(LiveInterviewFlow.question(0, domain, role).contains("introduce yourself"))
    }

    @Test fun followUpRespondsToAnswerLength() {
        val short = LiveInterviewFlow.question(1, domain, role, "I like the role")
        val detailed = LiveInterviewFlow.question(1, domain, role, (1..20).joinToString(" ") { "example" })
        assertTrue(short != detailed)
        assertTrue(LiveInterviewFlow.question(2, domain, role).isNotBlank())
        assertTrue(LiveInterviewFlow.question(3, domain, role).isNotBlank())
        assertTrue(LiveInterviewFlow.question(4, domain, role).isNotBlank())
    }

    @Test fun adaptiveHrFollowUpContinuesBeyondFiveQuestions() {
        val q5 = LiveInterviewFlow.nextHrQuestion(
            index = 5,
            domain = domain,
            role = role,
            previousAnswer = "I worked with a team to meet a tight deadline.",
            askedQuestions = emptySet()
        )
        assertTrue(q5.isNotBlank())
        val q6 = LiveInterviewFlow.nextHrQuestion(
            index = 6,
            domain = domain,
            role = role,
            previousAnswer = "I worked with a team to meet a tight deadline.",
            askedQuestions = setOf(q5)
        )
        assertTrue(q6.isNotBlank() && q6 != q5)
    }
}
                               