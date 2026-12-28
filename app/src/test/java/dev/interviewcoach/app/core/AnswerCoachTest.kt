package dev.interviewcoach.app.core

import org.junit.Assert.*
import org.junit.Test

class AnswerCoachTest {
    @Test fun emptyAnswerHasNoChecks() {
        assertEquals(0, AnswerCoach.review("").score)
    }

    @Test fun completeExampleGetsHighScore() {
        val result = AnswerCoach.review(
            "During a project I planned the work because the team had a problem. " +
                "I created a simple plan and tested it with 12 people. The result improved our process and I learned a lot."
        )
        assertTrue("Expected >= 90, got ${result.score}", result.score >= 90)
        assertTrue(result.checks.all { it.met })
    }

    @Test fun reasonableAnswerGetsFairHrMarks() {
        val result = AnswerCoach.review(
            "A function helps reuse code so programs stay clean and easy to maintain",
            "What is a function, and when would you use one?"
        )
        assertTrue("Expected reasonable HR score >= 70, got ${result.score}", result.score >= 70)
        assertTrue(AnswerCoach.hrFeedback(result.score, result.checks).isNotBlank())
    }

    @Test fun shortAnswerGetsEncouragingScoreAndAdvice() {
        val result = AnswerCoach.review("I built it")
        assertTrue("Expected modest HR score in 30..50, got ${result.score}", result.score in 30..50)
        assertTrue(result.checks.any { !it.met && it.advice.isNotBlank() })
    }
}
