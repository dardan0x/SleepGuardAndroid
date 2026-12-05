package com.dardan.sleepguard.feature.recording

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.detection.DetectionState
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.testing.Sample
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RecordingScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun prestart(state: PrestartUiState) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) {
            PrestartScreen(
                state,
                appName = "SleepGuard",
                PrestartActions(
                    onDelaySelected = { calls += "delay $it" },
                    onStart = { calls += "start" },
                    onCancel = { calls += "cancel" },
                    onStartAnyway = { calls += "anyway" },
                    onOpenSettings = { calls += "settings" },
                    onOpenBatterySettings = { calls += "battery" },
                    onAlertDismissed = { calls += "dismiss" },
                    interrupter = InterrupterActions(
                        onOpen = { calls += "interrupter" },
                        onModeSelected = { calls += "mode $it" },
                        onSound = { calls += "sound" },
                        onMelodySelected = { calls += "melody $it" },
                        onSoundDone = { calls += "sound done" },
                        onSave = { calls += "save" },
                        onCancel = { calls += "cancel sheet" },
                        onRecord = { calls += "record" },
                        onDelete = { calls += "delete ${it.id}" },
                        recordPage = {}
                    )
                )
            )
        }
    }

    @Test
    fun `the prestart shows the chosen delay and sends Start and a new delay`() {
        prestart(PrestartUiState(delayMinutes = 30))
        compose.onNodeWithText("30m").performScrollTo().assertIsSelected()
        compose.onNodeWithText("1h").performScrollTo().performClick()
        compose.onNodeWithText("Start Recording").performClick()
        assertEquals(listOf("delay 60", "start"), calls)
    }

    @Test
    fun `a restricted battery adds a tip that opens its settings`() {
        prestart(PrestartUiState(batteryRestricted = true))
        compose.onNodeWithText("Let it run in the background", substring = true).performScrollTo().performClick()
        assertEquals(listOf("battery"), calls)
    }

    @Test
    fun `an unrestricted battery has no tip`() {
        prestart(PrestartUiState())
        compose.onNodeWithText("Let it run in the background", substring = true).assertDoesNotExist()
    }

    @Test
    fun `without the microphone, the alert names the app and opens Settings`() {
        prestart(PrestartUiState(alert = PrestartAlert.MICROPHONE))
        compose.onNodeWithText("SleepGuard needs microphone access", substring = true).assertExists()
        compose.onNodeWithText("Open Settings").performClick()
        assertEquals(listOf("dismiss", "settings"), calls)
    }

    private fun bedside(state: BedsideUiState) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) {
            BedsideClockScreen(
                state,
                BedsideActions(
                    { calls += "stop" },
                    { calls += "keep" },
                    { calls += "anyway" },
                    { calls += "ok" },
                    { calls += "stop melody" },
                    { calls += "mute" }
                ),
                minimumMinutes = 30,
                zone = ZoneOffset.UTC
            )
        }
    }

    private val listening = BedsideUiState(
        time = Sample.start.plusSeconds(72 * 60),
        elapsed = 72.minutes,
        eventCount = 3,
        db = -40f,
        snoreState = DetectionState.LOUD,
        canStop = true
    )

    @Test
    fun `the bedside clock shows the night so far`() {
        bedside(listening)
        compose.onNodeWithText("3 EVENTS").assertExists()
        compose.onNodeWithText("Recording · 1 h 12 min").assertExists()
        compose.onNodeWithText("Loud snoring detected · just now").assertExists()
        compose.onNodeWithText("Stop Recording").performClick()
        assertEquals(listOf("stop"), calls)
    }

    @Test
    fun `stopping early asks first, and Stop until the microphone listens is off`() {
        bedside(listening.copy(canStop = false, alert = BedsideAlert.EARLY_STOP))
        compose.onNodeWithText("Recordings under 30 minutes can't be saved", substring = true).assertExists()
        compose.onNodeWithText("Stop Anyway").performClick()
        assertEquals(listOf("anyway"), calls)
    }

    @Test
    fun `a starting night's Stop is off`() {
        bedside(listening.copy(canStop = false))
        compose.onNodeWithText("Stop Recording").assertIsNotEnabled()
    }

    @Test
    fun `the summary shows the night, its interruptions, and sends Save and Discard`() {
        val night = Sample.night(hours = 7.5)
        val state = SessionSummaryUiState(night, night.summary(), interruptions = 12.minutes)
        compose.setContent {
            SleepGuardTheme(SleepGuardPalette) {
                SessionSummaryScreen(state, 30, { calls += "save" }, { calls += "discard" }, { calls += "dismiss" })
            }
        }
        compose.onNodeWithText("You slept 7h 30 mins").assertExists()
        compose.onNodeWithText("Recording paused for 12 mins", substring = true).assertExists()
        compose.onNodeWithText("Save Session").performScrollTo().performClick()
        compose.onNodeWithText("Discard").performScrollTo().performClick()
        assertEquals(listOf("save", "discard"), calls)
    }
}
