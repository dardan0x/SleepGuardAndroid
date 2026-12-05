package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.port.MelodyPlaybackException
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakeAudioCapture.Call
import com.dardan.sleepguard.core.testing.FakeMelodyPlayer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** The Snore Interrupter in a [RecordingSession]: the melody, the microphone paused, the gap. */
@OptIn(ExperimentalCoroutinesApi::class)
class RecordingSessionMelodyTest {
    private val player = FakeMelodyPlayer()
    private val chime = Melody.resolve(Melody.DEFAULT_ID, emptyList())

    private suspend fun TestScope.harness(mode: SnoreInterrupterMode = SnoreInterrupterMode.FIVE_SECONDS) =
        SessionHarness(this, interrupter = { InterrupterSetup(player, mode, chime, it) }).also { it.session.start() }

    private val SessionHarness.calls get() = capture.calls.filter { it !is Call.Start }

    @Test
    fun `sustained snoring plays the melody with the microphone paused, and the clip closes`() = runTest {
        val harness = harness()
        harness.silence(1.0)
        harness.snore(0.2, db = -35f, confidence = 0.6f)

        assertEquals(listOf(chime to false), player.starts)
        assertEquals(chime, harness.session.interrupter?.status?.value?.playing)
        val (id) = harness.calls.first() as Call.StartClip
        assertEquals(listOf(Call.StartClip(id), Call.Pause, Call.CloseClip), harness.calls)
    }

    @Test
    fun `samples while it plays are left out, and its end is a melody gap with the microphone back`() = runTest {
        val harness = harness()
        harness.snore(0.2, db = -35f, confidence = 0.6f)
        harness.snore(2.0, db = -20f, confidence = 0.9f)
        player.finish()
        runCurrent()
        harness.session.awaitProcessed()

        assertEquals(Call.Resume, harness.calls.last())
        assertNull(harness.session.interrupter?.status?.value?.playing)
        val draft = harness.session.currentDraft()
        assertEquals(-35.0, draft.peakDb)
        assertEquals(
            listOf(RecordingGap(150.milliseconds, 2_050.milliseconds, snoringResumed = false)),
            draft.recordingGaps
        )
    }

    @Test
    fun `the mode's length cuts it, and Always loops until stopped`() = runTest {
        val harness = harness()
        harness.snore(0.2, db = -35f, confidence = 0.6f)
        advanceTimeBy(5.seconds)
        runCurrent()
        assertNull(player.playing)

        val always = harness(SnoreInterrupterMode.ALWAYS)
        always.snore(0.2, db = -35f, confidence = 0.6f)
        advanceTimeBy(1_000.seconds)
        assertEquals(chime to true, player.starts.last())
        always.session.interrupter?.stop()
        assertNull(player.playing)
        assertEquals(Call.Resume, always.calls.last())
    }

    @Test
    fun `muted, it stops and nothing plays again tonight`() = runTest {
        val harness = harness()
        harness.snore(0.2, db = -35f, confidence = 0.6f)
        harness.session.interrupter?.mute()
        harness.silence(15.0)
        harness.snore(1.0, db = -35f, confidence = 0.6f)

        assertEquals(1, player.starts.size)
        assertEquals(InterrupterStatus(playing = null, muted = true), harness.session.interrupter?.status?.value)
    }

    @Test
    fun `a melody that can't play leaves the microphone on and no gap`() = runTest {
        player.failure = MelodyPlaybackException("no file")
        val harness = harness()
        harness.snore(1.0, db = -35f, confidence = 0.6f)

        // Each sustained sample asks again, as on iOS.
        val (id) = harness.calls.first() as Call.StartClip
        assertEquals(listOf(Call.StartClip(id), Call.Pause, Call.Resume), harness.calls.take(3))
        assertEquals(Call.Resume, harness.calls.last())
        assertTrue(harness.session.currentDraft().recordingGaps.isEmpty())
    }

    @Test
    fun `the night ending stops the melody, keeps its gap and frees the player`() = runTest {
        val harness = harness(SnoreInterrupterMode.ALWAYS)
        harness.snore(0.2, db = -35f, confidence = 0.6f)
        harness.snore(1.0, db = -35f, confidence = 0.6f)
        val draft = harness.stop()

        assertTrue(player.isReleased)
        assertEquals(1, draft.recordingGaps.size)
    }

    @Test
    fun `tonight's interrupter needs a player and a mode that is on`() {
        val clock = java.time.Clock.systemUTC()
        val on = SleepPreferences(interrupterMode = SnoreInterrupterMode.THIRTY_SECONDS, melodyId = 3)
        val setup = InterrupterSetup.tonight(on, { player }, emptyList(), clock)
        assertEquals(3, setup?.melody?.id)
        assertNull(InterrupterSetup.tonight(on, null, emptyList(), clock))
        assertNull(InterrupterSetup.tonight(SleepPreferences(), { player }, emptyList(), clock))
        val mine = Melody(100, "custom_100.m4a", customName = "Mine")
        assertEquals(mine, InterrupterSetup.tonight(on.copy(melodyId = 100), { player }, listOf(mine), clock)?.melody)
    }
}
