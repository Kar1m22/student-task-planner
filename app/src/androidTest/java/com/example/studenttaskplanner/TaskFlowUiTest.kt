package com.example.studenttaskplanner

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end UI tests that run on a device/emulator against the real app.
 * The screens are Jetpack Compose, so they are driven with the Compose test
 * rule (the Compose counterpart of Espresso) on top of the Espresso/AndroidX
 * test runner.
 */
@RunWith(AndroidJUnit4::class)
class TaskFlowUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun clearDatabase() {
        // Start every test from an empty list. Runs on the instrumentation
        // thread (not the main thread), which Room requires.
        ApplicationProvider.getApplicationContext<PlannerApplication>()
            .database.clearAllTables()
    }

    @Test
    fun appLaunch_showsTaskListScreen() {
        composeRule.onNodeWithText("My tasks").assertIsDisplayed()
        composeRule.onNodeWithText("Add task").assertIsDisplayed()
    }

    @Test
    fun emptyList_showsEmptyState() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText("No tasks yet"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("No tasks yet").assertIsDisplayed()
    }

    @Test
    fun tappingAddTask_opensTheForm() {
        composeRule.onNodeWithText("Add task").performClick()

        composeRule.onNodeWithText("Add a New task").assertIsDisplayed()
        composeRule.onNodeWithText("Save and return").assertIsDisplayed()
    }

    @Test
    fun savingWithEmptyTitle_showsValidationError() {
        composeRule.onNodeWithText("Add task").performClick()

        composeRule.onNodeWithText("Save and return").performClick()

        composeRule.onNodeWithText("This CANNOT be empty").assertIsDisplayed()
        // Still on the form, nothing was saved.
        composeRule.onNodeWithText("Add a New task").assertIsDisplayed()
    }

    @Test
    fun addingATask_returnsToListAndShowsIt() {
        val title = "Espresso task"

        composeRule.onNodeWithText("Add task").performClick()
        // First text field on the form is the Title field.
        composeRule.onAllNodes(hasSetTextAction())[0].performTextInput(title)
        composeRule.onNodeWithText("Save and return").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText(title))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("My tasks").assertIsDisplayed()
        composeRule.onNodeWithText(title).assertIsDisplayed()
    }
}
