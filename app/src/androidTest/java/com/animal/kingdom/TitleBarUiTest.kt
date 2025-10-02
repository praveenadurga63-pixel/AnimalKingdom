package com.animal.kingdom

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.animal.kingdom.ui.MainActivity
import org.junit.Rule
import org.junit.Test

class TitleBarUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun titleBarIsDisplayed() {
        // Check TopAppBar title via tag
        composeTestRule.onNodeWithTag("titleBar")
            .assertIsDisplayed()

        // Also verify by text (fallback)
        composeTestRule.onNodeWithText("Animal Browser", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun contentAreaIsDisplayed() {
        // Verify search box label is visible (part of Scaffold content)
        composeTestRule.onNodeWithText("Search by name or common name", useUnmergedTree = true)
            .assertIsDisplayed()
    }
}