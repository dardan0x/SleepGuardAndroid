package com.dardan.sleepguard

import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.testing.FakeAudioCapture
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeClipPlayer
import com.dardan.sleepguard.core.testing.FakeClipWaveformSource
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.assertNotNull
import org.junit.Rule
import org.junit.Test

/**
 * The composition root builds every ViewModel for this variant's brand. Runs once
 * per brand: each variant's tests compile against its own `Brand`.
 */
class AppGraphTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val graph =
        AppGraph(
            Infrastructure(
                FakeNightRepository(),
                FakeClipFileStore(),
                FakeRecordingCheckpointStore(),
                FakePreferencesStore(),
                newCapture = ::FakeAudioCapture,
                isCharging = { true },
                newClipPlayer = ::FakeClipPlayer,
                waveforms = FakeClipWaveformSource()
            ),
            Brand.configuration
        )

    @Test
    fun `every ViewModel factory builds`() {
        assertNotNull(graph.historyViewModel())
        assertNotNull(graph.nightDetailViewModel(NightId("n")))
        assertNotNull(graph.playerViewModel(NightId("n"), NightEventId("e")))
        assertNotNull(graph.statisticsViewModel())
        assertNotNull(graph.trendsViewModel())
        assertNotNull(graph.calendarViewModel())
        assertNotNull(graph.lastSevenNightsViewModel())
        assertNotNull(graph.settingsViewModel())
        assertNotNull(graph.prestartViewModel())
        assertNotNull(graph.countdownViewModel())
        assertNotNull(graph.bedsideClockViewModel())
        assertNotNull(graph.sessionSummaryViewModel(Sample.night()))
        assertNotNull(graph.commitNight)
        assertNotNull(graph.recoverInterruptedNight)
        assertNotNull(graph.storageSweeper)
    }
}
