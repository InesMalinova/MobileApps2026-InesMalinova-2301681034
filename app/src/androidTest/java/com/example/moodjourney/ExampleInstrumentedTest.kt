package com.example.moodjourney

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ExampleInstrumentedTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        System.setProperty("espresso.injection.strategy", "main_thread")
    }

    @Test
    fun test_main_screen_title_is_displayed() {
        composeTestRule.onNodeWithText("Mood Journey 📝").assertIsDisplayed()
    }
}