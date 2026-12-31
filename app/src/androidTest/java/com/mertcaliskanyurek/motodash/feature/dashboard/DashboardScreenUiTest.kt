package com.mertcaliskanyurek.motodash.feature.dashboard

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mertcaliskanyurek.motodash.core.designsystem.MotoDashTheme
import com.mertcaliskanyurek.motodash.domain.model.MediaPlaybackState
import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DashboardScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun rendersSpeedWarningAndHandlesTopBarTaps() {
        var settingsClicked = false
        var themeToggled = false
        val state = DashboardUiState(
            settings = UserSettings(speedWarningLimit = 110),
            speedDisplay = 128,
            isSpeedWarning = true,
            leanAngleDegrees = 22f,
            compassDegrees = 90,
            compassCardinal = "E",
            altitudeValue = 450,
            altitudeUnitLabel = "m",
            batteryPercent = 82,
            batteryTempCelsius = 36f,
            currentTime = "16:20",
            mediaState = MediaPlaybackState(hasPermission = true, title = "Highway Star", artist = "Deep Purple"),
            permissions = PermissionSnapshot(
                hasLocationPermission = true,
                hasNotificationAccess = true,
                hasOverlayPermission = true,
                isDefaultHomeApp = true
            ),
            hasGpsFix = true
        )

        composeTestRule.setContent {
            MotoDashTheme {
                DashboardScreen(
                    state = state,
                    artwork = null,
                    onIntent = { intent ->
                        when (intent) {
                            DashboardIntent.OpenSettings -> settingsClicked = true
                            DashboardIntent.ToggleDayNightMode -> themeToggled = true
                            else -> Unit
                        }
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("128").assertIsDisplayed()
        composeTestRule.onNodeWithText("LIMIT 110").assertIsDisplayed()
        composeTestRule.onNodeWithText("Highway Star").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_button").performClick()
        composeTestRule.onNodeWithTag("theme_toggle_button").performClick()

        assertTrue(settingsClicked)
        assertTrue(themeToggled)
    }

    @Test
    fun hidesDisabledSensorsDynamically() {
        val state = DashboardUiState(
            settings = UserSettings(showSpeedometer = false, showLeanAngle = false),
            permissions = PermissionSnapshot(hasLocationPermission = true, hasNotificationAccess = true)
        )

        composeTestRule.setContent {
            MotoDashTheme {
                DashboardScreen(state = state, artwork = null, onIntent = {})
            }
        }

        composeTestRule.onNodeWithTag("speedometer_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("lean_angle_card").assertDoesNotExist()
    }

    @Test
    fun exitButtonAndDialogRenderExitChoices() {
        var exitClicked = false
        val state = DashboardUiState(
            showExitDialog = true,
            permissions = PermissionSnapshot(isDefaultHomeApp = true)
        )

        composeTestRule.setContent {
            MotoDashTheme {
                DashboardScreen(
                    state = state,
                    artwork = null,
                    hasAlternativeHome = true,
                    onIntent = { intent ->
                        if (intent == DashboardIntent.ExitLauncher) {
                            exitClicked = true
                        }
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("exit_launcher_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("SWITCH DEFAULT LAUNCHER").assertIsDisplayed()
        composeTestRule.onNodeWithText("OPEN PHONE HOME ONCE").assertIsDisplayed()
        composeTestRule.onNodeWithTag("exit_button").performClick()
        assertTrue(exitClicked)
    }
}
