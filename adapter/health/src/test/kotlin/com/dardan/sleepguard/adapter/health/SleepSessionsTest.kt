package com.dardan.sleepguard.adapter.health

import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.records.metadata.Metadata.Companion.RECORDING_METHOD_ACTIVELY_RECORDED
import com.dardan.sleepguard.core.testing.Sample
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class SleepSessionsTest {
    private val zone = ZoneId.of("Europe/Berlin")

    @Test
    fun `a night is one session over it, titled, with the snoring in its notes and no stages`() {
        val night = Sample.night(hours = 7.5)

        val record = SleepSessions.record(night, title = "SleepGuard", notes = "Snoring: 3 events", zone = zone)

        assertEquals(night.start, record.startTime)
        assertEquals(night.end, record.endTime)
        assertEquals("SleepGuard", record.title)
        assertEquals("Snoring: 3 events", record.notes)
        assertTrue(record.stages.isEmpty())
    }

    @Test
    fun `the night's id is the record's client id, so writing it again keeps one session`() {
        val night = Sample.night()

        val metadata: Metadata = SleepSessions.record(night, "SleepGuard", "", zone).metadata

        assertEquals(night.id.value, metadata.clientRecordId)
        assertEquals(RECORDING_METHOD_ACTIVELY_RECORDED, metadata.recordingMethod)
        assertEquals(Device.TYPE_PHONE, metadata.device?.type)
    }

    @Test
    fun `each end carries the zone's offset at that moment, across a clock change`() {
        // Berlin went from summer to winter time at 01:00 UTC on 2026-10-25.
        val night = Sample.night(hours = 8.0, start = Instant.parse("2026-10-24T21:00:00Z"))

        val record = SleepSessions.record(night, "SleepGuard", "", zone)

        assertEquals(ZoneOffset.ofHours(2), record.startZoneOffset)
        assertEquals(ZoneOffset.ofHours(1), record.endZoneOffset)
    }
}
