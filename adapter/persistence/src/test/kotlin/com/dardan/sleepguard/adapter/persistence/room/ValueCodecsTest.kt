package com.dardan.sleepguard.adapter.persistence.room

import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SnoreBurst
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import org.junit.Test

class ValueCodecsTest {
    @Test
    fun `bursts round-trip, in order`() {
        val bursts = listOf(SnoreBurst(0.seconds, 1500.milliseconds), SnoreBurst(3.seconds, 7.seconds))

        assertEquals("0:1500;3000:7000", SnoreBurstCodec.encode(bursts))
        assertEquals(bursts, SnoreBurstCodec.decode(SnoreBurstCodec.encode(bursts)))
    }

    @Test
    fun `gaps round-trip with their kind and whether snoring resumed`() {
        val gaps = listOf(
            RecordingGap(startOffset = 60.seconds, duration = 30.seconds),
            RecordingGap(
                startOffset = 600.seconds,
                duration = 90.seconds,
                snoringResumed = false,
                kind = RecordingGap.Kind.INTERRUPTION
            )
        )

        assertEquals(gaps, RecordingGapCodec.decode(RecordingGapCodec.encode(gaps)))
    }

    @Test
    fun `stage segments round-trip`() {
        val segments = SleepStage.entries.mapIndexed { index, stage ->
            SleepStageSegment(stage, startOffset = (index * 600).seconds, duration = 600.seconds)
        }

        assertEquals(segments, SleepStageCodec.decode(SleepStageCodec.encode(segments)))
    }

    @Test
    fun `an empty list is an empty column and back`() {
        assertEquals("", SnoreBurstCodec.encode(emptyList()))
        assertEquals(emptyList(), SnoreBurstCodec.decode(""))
        assertEquals(emptyList(), RecordingGapCodec.decode(RecordingGapCodec.encode(emptyList())))
        assertEquals(emptyList(), SleepStageCodec.decode(SleepStageCodec.encode(emptyList())))
    }
}
