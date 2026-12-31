package com.mertcaliskanyurek.motodash.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mertcaliskanyurek.motodash.core.designsystem.MotoDashTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun switchesSettingsSections() {
        var selectedSection: SettingsSection? = null
        composeTestRule.setContent {
            MotoDashTheme {
                SettingsScreen(
                    state = SettingsUiState(selectedSection = SettingsSection.APPEARANCE),
                    onIntent = { intent ->
                        if (intent is SettingsIntent.SelectSection) {
                            selectedSection = intent.section
                        }
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("BRAND ACCENT COLOR").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_tab_TELEMETRY").performClick()
        assertEquals(SettingsSection.TELEMETRY, selectedSection)
    }
}
