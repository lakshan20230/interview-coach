package dev.interviewcoach.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import dev.interviewcoach.app.ui.CoachTheme
import dev.interviewcoach.app.ui.HomeScreen
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule val compose = createComposeRule()
    @Test fun homeShowsPracticeEntry() {
        compose.setContent { CoachTheme(false) {
            HomeScreen(emptyList(), 0, {}, {}, {}, {}, {}, {})
        } }
        compose.onNodeWithText("Interview Coach").assertIsDisplayed()
        compose.onNodeWithText("Explore preparation").assertIsDisplayed()
    }
}
