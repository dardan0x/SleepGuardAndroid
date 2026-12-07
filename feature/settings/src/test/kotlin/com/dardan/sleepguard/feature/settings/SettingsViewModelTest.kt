package com.dardan.sleepguard.feature.settings

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.domain.usecase.DeleteNightsUseCase
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeHealthStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val first = Sample.night(
        id = NightId("a"),
        events = listOf(Sample.event(at = 60.seconds, clipFileName = "a.m4a"))
    )
    private val second = Sample.night(id = NightId("b"), start = Sample.start.plus(24.hours.toJavaDuration()))
    private val preferences = FakePreferencesStore()
    private val nights = FakeNightRepository(listOf(first, second))
    private val clips = FakeClipFileStore()
    private val config = MutableStateFlow(AppConfig.defaults(learn = null))

    // Lazy: built inside the test, after the rule has replaced Dispatchers.Main.
    private val viewModel by lazy {
        SettingsViewModel(preferences, nights, DeleteNightsUseCase(nights, clips), health = null, config)
    }

    /** Collects the state for the test's length, as the screen would. */
    private fun TestScope.observe(observed: SettingsViewModel = viewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { observed.uiState.collect {} }

    private val shown: SleepPreferences
        get() = (viewModel.uiState.value.content as SettingsUiState.Content.Loaded).preferences

    @Test
    fun `starts loading`() {
        assertEquals(SettingsUiState(SettingsUiState.Content.Loading), viewModel.uiState.value)
    }

    @Test
    fun `the briefing's switch follows remote config`() = runTest {
        observe()
        assertTrue(viewModel.uiState.value.hasBriefing)
        config.value = config.value.copy(flags = mapOf(FeatureFlag.SLEEP_BRIEFING to false))
        assertFalse(viewModel.uiState.value.hasBriefing)
    }

    @Test
    fun `shows the stored settings, and every later change`() = runTest {
        observe()
        assertEquals(SleepPreferences(), shown)
        preferences.current.value = SleepPreferences(maxDays = 7)
        assertEquals(SleepPreferences(maxDays = 7), shown)
    }

    @Test
    fun `each intent stores its setting`() = runTest {
        observe()
        viewModel.onSensitivitySelected(DetectionSensitivity.HIGH)
        viewModel.onSleepTalkingChanged(true)
        viewModel.onLimitStorageChanged(false)
        viewModel.onStorageLimitSelected(2000)
        viewModel.onLimitDaysChanged(false)
        viewModel.onMaxDaysSelected(90)
        viewModel.onBriefingChanged(false)

        val expected =
            SleepPreferences(DetectionSensitivity.HIGH, true, false, 2000, false, 90, briefingEnabled = false)
        assertEquals(expected, preferences.current.value)
        assertEquals(expected, shown)
    }

    @Test
    fun `a setting that can't be stored is an alert, and the old value stays`() = runTest {
        observe()
        preferences.failure = IOException("disk full")
        viewModel.onSleepTalkingChanged(true)

        assertEquals(SettingsAlert.SaveFailed, viewModel.uiState.value.alert)
        assertEquals(false, shown.detectSleepTalking)
        viewModel.onAlertDismissed()
        assertNull(viewModel.uiState.value.alert)
    }

    @Test
    fun `what the system allows is shown once checked`() = runTest {
        observe()
        assertNull(viewModel.uiState.value.access)
        viewModel.onAccessChecked(SettingsAccess(microphone = false, batteryUnrestricted = true))
        assertEquals(SettingsAccess(microphone = false, batteryUnrestricted = true), viewModel.uiState.value.access)
    }

    @Test
    fun `deleting everything asks first, then removes every night and its clips`() = runTest {
        observe()
        viewModel.onDeleteAllRequested()
        assertEquals(SettingsAlert.ConfirmDeleteAll, viewModel.uiState.value.alert)

        viewModel.onAlertConfirmed()

        assertNull(viewModel.uiState.value.alert)
        assertEquals(setOf(NightId("a"), NightId("b")), nights.deletedIds.single().toSet())
        assertEquals(listOf("a.m4a"), clips.removed)
    }

    @Test
    fun `cancelling the delete keeps everything`() = runTest {
        observe()
        viewModel.onDeleteAllRequested()
        viewModel.onAlertDismissed()
        assertNull(viewModel.uiState.value.alert)
        assertEquals(emptyList(), nights.deletedIds)
    }

    @Test
    fun `a failed delete is an alert`() = runTest {
        observe()
        nights.failure = IOException("disk")
        viewModel.onDeleteAllRequested()
        viewModel.onAlertConfirmed()
        assertEquals(SettingsAlert.DeleteAllFailed, viewModel.uiState.value.alert)
    }

    @Test
    fun `a lower storage limit asks first, and is stored once confirmed`() = runTest {
        observe()
        viewModel.onStorageLimitSelected(100)
        assertEquals(SettingsAlert.ConfirmStorageLimit(100), viewModel.uiState.value.alert)
        assertEquals(500, preferences.current.value.storageLimitMegabytes)

        viewModel.onAlertConfirmed()

        assertNull(viewModel.uiState.value.alert)
        assertEquals(100, preferences.current.value.storageLimitMegabytes)
    }

    @Test
    fun `a lower day limit asks first, and cancelling keeps the old one`() = runTest {
        observe()
        viewModel.onMaxDaysSelected(7)
        assertEquals(SettingsAlert.ConfirmDayLimit(7), viewModel.uiState.value.alert)

        viewModel.onAlertDismissed()

        assertNull(viewModel.uiState.value.alert)
        assertEquals(30, preferences.current.value.maxDays)
    }

    @Test
    fun `turning a limit on asks first, and is stored once confirmed`() = runTest {
        preferences.current.value = SleepPreferences(limitStorage = false, limitDays = false)
        observe()
        viewModel.onLimitStorageChanged(true)
        assertEquals(SettingsAlert.ConfirmStorageLimit(500, turningOn = true), viewModel.uiState.value.alert)
        assertEquals(false, preferences.current.value.limitStorage)

        viewModel.onAlertConfirmed()
        assertEquals(true, preferences.current.value.limitStorage)

        viewModel.onLimitDaysChanged(true)
        assertEquals(SettingsAlert.ConfirmDayLimit(30, turningOn = true), viewModel.uiState.value.alert)
        viewModel.onAlertDismissed()
        assertEquals(false, preferences.current.value.limitDays)
    }

    @Test
    fun `turning a limit off doesn't ask`() = runTest {
        observe()
        viewModel.onLimitDaysChanged(false)
        assertNull(viewModel.uiState.value.alert)
        assertEquals(false, preferences.current.value.limitDays)
    }

    private val health = FakeHealthStore()
    private val withHealth by lazy {
        SettingsViewModel(preferences, nights, DeleteNightsUseCase(nights, clips), health, config)
    }

    @Test
    fun `the Health switches show only in an app with Health Connect`() = runTest {
        observe()
        observe(withHealth)
        assertFalse(viewModel.uiState.value.hasHealth)
        assertTrue(withHealth.uiState.value.hasHealth)
    }

    @Test
    fun `turning a Health switch on asks Health Connect, and stays off when refused`() = runTest {
        observe(withHealth)
        withHealth.onHealthSettingChanged(HealthSetting.SYNC, on = true)
        assertEquals(HealthSetting.SYNC, withHealth.uiState.value.askingHealth)

        withHealth.onHealthAccessResult(granted = false)
        assertNull(withHealth.uiState.value.askingHealth)
        assertFalse(preferences.current.value.syncToHealth)
    }

    @Test
    fun `granted, the switch that asked turns on, and only that one`() = runTest {
        observe(withHealth)
        withHealth.onHealthSettingChanged(HealthSetting.ENHANCED_TRACKING, on = true)
        withHealth.onHealthAccessResult(granted = true)
        assertTrue(preferences.current.value.enhancedSleepTracking)
        assertFalse(preferences.current.value.syncToHealth)
    }

    @Test
    fun `with access already given, a switch turns on without asking`() = runTest {
        observe(withHealth)
        health.writable = true
        withHealth.onHealthSettingChanged(HealthSetting.SYNC, on = true)
        assertNull(withHealth.uiState.value.askingHealth)
        assertTrue(preferences.current.value.syncToHealth)
    }

    @Test
    fun `turning a switch off never asks`() = runTest {
        observe(withHealth)
        preferences.current.value = SleepPreferences(syncToHealth = true)
        withHealth.onHealthSettingChanged(HealthSetting.SYNC, on = false)
        assertNull(withHealth.uiState.value.askingHealth)
        assertFalse(preferences.current.value.syncToHealth)
    }

    @Test
    fun `on a phone without Health Connect, turning a switch on says so`() = runTest {
        observe(withHealth)
        health.available = false
        withHealth.onHealthSettingChanged(HealthSetting.SYNC, on = true)
        assertEquals(SettingsAlert.HealthUnavailable, withHealth.uiState.value.alert)
        assertFalse(preferences.current.value.syncToHealth)
    }
}
