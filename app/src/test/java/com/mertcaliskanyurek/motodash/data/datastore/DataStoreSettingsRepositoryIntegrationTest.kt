package com.mertcaliskanyurek.motodash.data.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.mertcaliskanyurek.motodash.domain.model.BrandAccent
import com.mertcaliskanyurek.motodash.domain.model.OverlayConfig
import com.mertcaliskanyurek.motodash.domain.model.OverlayPosition
import com.mertcaliskanyurek.motodash.domain.model.OverlaySize
import com.mertcaliskanyurek.motodash.domain.model.QuickActionSlot
import com.mertcaliskanyurek.motodash.domain.model.QuickActionType
import com.mertcaliskanyurek.motodash.domain.model.SpeedUnit
import com.mertcaliskanyurek.motodash.domain.model.ThemeMode
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreSettingsRepositoryIntegrationTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun persistsAndReloadsAllUserSettingsAcrossInstances() = runTest {
        val file = File(tempFolder.newFolder(), "motodash_test.preferences_pb")
        val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        val dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { file }
        )

        val repo1 = DataStoreSettingsRepository(dataStore)
        repo1.setBrandAccent(BrandAccent.YAMAHA_BLUE)
        repo1.setThemeMode(ThemeMode.DAY)
        repo1.setKeepScreenOn(false)
        repo1.setAutoMaxBrightnessOnCharge(true)
        repo1.setHapticFeedbackEnabled(false)
        repo1.setShowSpeedometer(true)
        repo1.setShowLeanAngle(false)
        repo1.setShowCompass(true)
        repo1.setShowAltitude(false)
        repo1.setShowBattery(true)
        repo1.setShowClock(false)
        repo1.setSpeedUnit(SpeedUnit.MPH)
        repo1.setSpeedWarningLimit(999) // should clamp to 300
        repo1.setBatteryTempWarningCelsius(10) // should clamp to 30
        repo1.setLeanCalibrationOffsetDeg(4.25f)
        repo1.setQuickActionSlot(QuickActionSlot(0, QuickActionType.CUSTOM_APP, "com.waze", "Waze"))
        repo1.setOverlayConfig(OverlayConfig(false, OverlayPosition.LEFT_EDGE, OverlaySize.LARGE, 0.75f))
        repo1.setOnboardingCompleted(true)

        val repo2 = DataStoreSettingsRepository(dataStore)
        val loaded = repo2.settings.first()

        assertEquals(BrandAccent.YAMAHA_BLUE, loaded.brandAccent)
        assertEquals(ThemeMode.DAY, loaded.themeMode)
        assertFalse(loaded.keepScreenOn)
        assertTrue(loaded.autoMaxBrightnessOnCharge)
        assertFalse(loaded.hapticFeedbackEnabled)
        assertTrue(loaded.showSpeedometer)
        assertFalse(loaded.showLeanAngle)
        assertTrue(loaded.showCompass)
        assertFalse(loaded.showAltitude)
        assertTrue(loaded.showBattery)
        assertFalse(loaded.showClock)
        assertEquals(SpeedUnit.MPH, loaded.speedUnit)
        assertEquals(UserSettings.MAX_SPEED_WARNING_LIMIT, loaded.speedWarningLimit)
        assertEquals(UserSettings.MIN_BATTERY_TEMP_WARNING_C, loaded.batteryTempWarningCelsius)
        assertEquals(4.25f, loaded.leanCalibrationOffsetDeg, 0.01f)
        assertEquals("com.waze", loaded.quickActionSlots[0].packageName)
        assertEquals("Waze", loaded.quickActionSlots[0].label)
        assertEquals(OverlayConfig(false, OverlayPosition.LEFT_EDGE, OverlaySize.LARGE, 0.75f), loaded.overlayConfig)
        assertTrue(loaded.onboardingCompleted)
    }
}
