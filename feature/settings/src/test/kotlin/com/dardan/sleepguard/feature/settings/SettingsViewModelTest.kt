package com.dardan.sleepguard.feature.settings

import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.domain.usecase.DeleteNightsUseCase
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    // Lazy: built inside the test, after the rule has replaced Dispatchers.Main.
    private val viewModel by lazy { SettingsViewModel(preferences, nights, DeleteNightsUseCase(nights, clips)) }

    /** Collects the state for the test's length, as the screen would. */
    private fun TestScope.observe() = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
        viewModel.uiState.collect {}
    }

    private val shown: SleepPreferences
        get() = (viewModel.uiState.value.content as SettingsUiState.Content.Loaded).preferences

    @Test
    fun `starts loading`() {
        assertEquals(SettingsUiState(SettingsUiState.Content.Loading), viewModel.uiState.value)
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

        val expected = SleepPreferences(DetectionSensitivity.HIGH, true, false, 2000, false, 90)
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
}
