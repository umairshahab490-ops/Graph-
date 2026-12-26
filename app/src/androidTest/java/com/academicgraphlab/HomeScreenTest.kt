package com.academicgraphlab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.academicgraphlab.presentation.common.AcademicGraphLabTheme
import com.academicgraphlab.presentation.home.HomeScreen
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI test. Requires a device or emulator; it is part of the test
 * infrastructure but is NOT executed in the Stage A headless build environment.
 */
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeShowsAllFiveEntryPoints() {
        composeRule.setContent {
            AcademicGraphLabTheme {
                HomeScreen(onOpen = {})
            }
        }
        composeRule.onNodeWithText("Graph Studio").assertIsDisplayed()
        composeRule.onNodeWithText("Physics Lab").assertIsDisplayed()
        composeRule.onNodeWithText("Calculator").assertIsDisplayed()
        composeRule.onNodeWithText("Learn").assertIsDisplayed()
        composeRule.onNodeWithText("My Projects").assertIsDisplayed()
    }
}
