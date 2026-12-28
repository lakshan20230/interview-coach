package dev.interviewcoach.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SignUpValidationTest {
    @Test fun validInputPasses() {
        assertNull(
            FirebaseAuthManager.validateSignUp(
                fullName = "Ada Lovelace",
                email = "ada@example.com",
                password = "password123",
                confirmPassword = "password123"
            )
        )
    }

    @Test fun blankFullNameFails() {
        assertEquals(
            "Full name cannot be empty.",
            FirebaseAuthManager.validateSignUp("   ", "ada@example.com", "password123", "password123")
        )
    }

    @Test fun mismatchedPasswordsFail() {
        assertEquals(
            "Passwords do not match.",
            FirebaseAuthManager.validateSignUp("Ada", "ada@example.com", "password123", "password456")
        )
    }

    @Test fun blankConfirmPasswordFails() {
        assertEquals(
            "Please confirm your password.",
            FirebaseAuthManager.validateSignUp("Ada", "ada@example.com", "password123", "")
        )
    }

    @Test fun shortPasswordFails() {
        assertEquals(
            "Password must be at least 6 characters.",
            FirebaseAuthManager.validateSignUp("Ada", "ada@example.com", "12345", "12345")
        )
    }
}
