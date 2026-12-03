package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.SnoreBurst
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Ported from SleepCore's `DetectionStateMachineTests`: samples and times in,
 * outputs out. Times are exact here (50 ms ticks), where Swift's are `Double`s.
 */
class DetectionStateMachineTest {
    private val eventId = NightEventId("00000000-0000-0000-0000-000000000001")
    private val t0 = Instant.ofEpochSecond(1_000_000)
    private var tick = 0

    private val snoring = DetectionInput(db = -35f, snoreConfidence = 0.6f, snoreState = DetectionState.LIGHT)
    private val silence = DetectionInput(db = -60f, snoreState = DetectionState.NONE)
    private val speech = DetectionInput(db = -40f, snoreState = DetectionState.NONE, isSpeech = true)

    private fun machine(
        minEventDuration: Duration = 1.seconds,
        highConfidenceGate: Float = 0.55f,
        sleepTalking: Boolean = false
    ) = DetectionStateMachine(
        DetectionStateMachine.Settings(minEventDuration, highConfidenceGate, sleepTalking),
        makeId = { eventId }
    )

    private fun time(tick: Int): Instant = t0.plusMillis(50L * tick)

    /** Feeds [count] samples 50 ms apart after the current tick; every output. */
    private fun DetectionStateMachine.feed(input: DetectionInput, count: Int): List<DetectionOutput> =
        (1..count).flatMap { ingest(input, time(++tick)) }

    private fun finalized(outputs: List<DetectionOutput>) =
        outputs.filterIsInstance<DetectionOutput.SnoreEventFinalized>().map { it.event }

    // Onset

    @Test
    fun `an event starts on the third sustained sample, backdated to the first`() {
        val machine = machine()
        assertTrue(machine.feed(snoring, 2).isEmpty())
        assertEquals(
            listOf(DetectionOutput.SnoreEventStarted(eventId, time(1)), DetectionOutput.MelodyRequested),
            machine.feed(snoring, 1)
        )
        assertTrue(machine.hasActiveSnoreEvent)
    }

    @Test
    fun `silence between samples resets the onset count`() {
        val machine = machine()
        machine.feed(snoring, 2)
        machine.feed(silence, 1)
        machine.feed(snoring, 2)
        assertFalse(machine.hasActiveSnoreEvent)
    }

    // Finalization

    @Test
    fun `ten seconds of silence finalizes the event`() {
        val machine = machine()
        machine.feed(snoring, 60)
        assertTrue(finalized(machine.feed(silence, 199)).isEmpty())
        val event = finalized(machine.feed(silence, 1)).single()
        assertEquals(time(1), event.start)
        assertEquals(2950.milliseconds, event.duration)
        assertEquals(SnoreIntensity.LIGHT, event.intensity)
        assertEquals(listOf(SnoreBurst(Duration.ZERO, 3.seconds)), event.bursts)
        assertFalse(machine.hasActiveSnoreEvent)
    }

    @Test
    fun `silence doesn't finalize while the melody plays`() {
        val machine = machine()
        machine.feed(snoring, 60)
        machine.feed(silence.copy(isMelodyPlaying = true), 300)
        assertTrue(machine.hasActiveSnoreEvent)
    }

    @Test
    fun `events shorter than the minimum are discarded`() {
        for ((minimum, kept) in listOf(500.milliseconds to true, 1.seconds to false)) {
            tick = 0
            val machine = machine(minEventDuration = minimum, highConfidenceGate = 0f)
            machine.feed(snoring, 16) // span 0.75 s
            val outputs = machine.feed(silence, 200)
            assertEquals(if (kept) 1 else 0, finalized(outputs).size, "minimum $minimum")
            val discarded =
                DetectionOutput.SnoreEventDiscarded(eventId, DetectionOutput.DiscardReason.BELOW_MINIMUM_DURATION)
            assertEquals(!kept, discarded in outputs, "minimum $minimum")
        }
    }

    @Test
    fun `short events need the high confidence gate`() {
        for ((confidence, kept) in listOf(0.5f to false, 0.6f to true)) {
            tick = 0
            val machine = machine(highConfidenceGate = 0.55f)
            machine.feed(DetectionInput(db = -35f, snoreConfidence = confidence, snoreState = DetectionState.LIGHT), 40)
            val outputs = machine.feed(silence, 200)
            assertEquals(if (kept) 1 else 0, finalized(outputs).size, "confidence $confidence")
            val discarded =
                DetectionOutput.SnoreEventDiscarded(eventId, DetectionOutput.DiscardReason.LOW_CONFIDENCE_SHORT_EVENT)
            assertEquals(!kept, discarded in outputs, "confidence $confidence")
        }
    }

    @Test
    fun `long events skip the confidence gate`() {
        val machine = machine(highConfidenceGate = 0.99f)
        machine.feed(snoring, 80) // span 3.95 s
        assertEquals(1, finalized(machine.feed(silence, 200)).size)
    }

    @Test
    fun `intensity keeps the loudest tier and the stats average`() {
        val machine = machine()
        machine.feed(snoring, 30)
        machine.feed(DetectionInput(db = -15f, snoreConfidence = 0.8f, snoreState = DetectionState.LOUD), 30)
        machine.feed(snoring, 10)
        val event = finalized(machine.feed(silence, 200)).single()
        assertEquals(SnoreIntensity.LOUD, event.intensity)
        assertEquals(-15.0, event.peakDb)
        assertTrue(event.averageDb > -35 && event.averageDb < -15)
    }

    @Test
    fun `the night's end finalizes without waiting for silence`() {
        val machine = machine()
        machine.feed(snoring, 80)
        assertEquals(1, finalized(machine.finalizeActiveEvents(time(tick))).size)
        assertFalse(machine.hasActiveSnoreEvent)
    }

    // Snore Interrupter

    @Test
    fun `the melody's start closes the clip and the burst but not the event`() {
        val machine = machine()
        machine.feed(snoring, 3)
        assertEquals(listOf(DetectionOutput.EventClipClosed), machine.melodyDidStart(time(tick)))
        assertTrue(machine.hasActiveSnoreEvent)
    }

    @Test
    fun `the melody's stop emits the gap only after a start`() {
        val machine = machine()
        assertTrue(machine.melodyDidStop(t0).isEmpty())
        machine.melodyDidStart(t0)
        assertEquals(
            listOf(DetectionOutput.RecordingGapOutput(t0, 5.seconds)),
            machine.melodyDidStop(t0.plusSeconds(5))
        )
    }

    @Test
    fun `snoring within the breathing delay keeps the event across the gap`() {
        val machine = machine()
        machine.feed(snoring, 3)
        machine.melodyDidStart(time(tick))
        tick += 100 // microphone paused for 5 s: no samples
        machine.melodyDidStop(time(tick))
        machine.feed(silence, 20)
        assertEquals(DetectionOutput.SnoringResumedAfterMelody, machine.feed(snoring, 3).first())
        val event = finalized(machine.feed(silence, 200)).single()
        assertEquals(time(1), event.start)
        assertEquals(java.time.Duration.between(time(1), time(126)).toMillis().milliseconds, event.duration)
    }

    @Test
    fun `silence through the breathing delay cuts the event before the gap`() {
        val machine = machine()
        machine.feed(snoring, 3)
        machine.melodyDidStart(time(tick))
        tick += 100
        machine.melodyDidStop(time(tick))
        assertTrue(machine.feed(silence, 59).isEmpty())
        assertEquals(
            listOf(DetectionOutput.SnoreEventDiscarded(eventId, DetectionOutput.DiscardReason.BELOW_MINIMUM_DURATION)),
            machine.feed(silence, 1)
        )
    }

    @Test
    fun `sustained silence stops the melody only after its minimum play time`() {
        val machine = machine()
        machine.feed(snoring, 3)
        machine.melodyDidStart(time(tick))
        val playing = silence.copy(isMelodyPlaying = true)
        assertFalse(DetectionOutput.MelodyStopRequested in machine.feed(playing, 79)) // 3.95 s
        assertEquals(listOf(DetectionOutput.MelodyStopRequested), machine.feed(playing, 1))
    }

    // Sleep talking

    @Test
    fun `speech becomes an event after the gap`() {
        val machine = machine(sleepTalking = true)
        machine.feed(speech, 40)
        assertTrue(machine.hasActiveSpeechEvent)
        val event = machine.feed(silence, 200).filterIsInstance<DetectionOutput.SpeechEventFinalized>().single().event
        assertEquals(time(1), event.start)
        assertEquals(1950.milliseconds, event.duration)
    }

    @Test
    fun `speech is ignored when sleep talking is off`() {
        val machine = machine(sleepTalking = false)
        machine.feed(speech, 40)
        assertFalse(machine.hasActiveSpeechEvent)
    }

    @Test
    fun `utterances under half a second are dropped`() {
        val machine = machine(sleepTalking = true)
        machine.feed(speech, 10) // span 0.45 s
        assertTrue(machine.finalizeActiveEvents(time(tick)).isEmpty())
        assertFalse(machine.hasActiveSpeechEvent)
    }

    @Test
    fun `snoring ends the speech event at that sample`() {
        val machine = machine(sleepTalking = true)
        machine.feed(speech, 40)
        val first = machine.feed(snoring, 1).first()
        assertIs<DetectionOutput.SpeechEventFinalized>(first)
        assertEquals(2000.milliseconds, first.event.duration) // time(41) − time(1)
    }
}
