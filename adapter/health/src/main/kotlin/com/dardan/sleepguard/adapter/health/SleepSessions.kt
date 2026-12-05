package com.dardan.sleepguard.adapter.health

import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import com.dardan.sleepguard.core.domain.model.Night
import java.time.ZoneId

/**
 * A night as Health Connect sees it, as iOS writes it to Apple Health: one session over the
 * night, with no stages (the phone doesn't measure them). Health Connect has no custom
 * metadata, so the snoring goes into the notes. The night's id is the record's client id, so
 * writing a night again never adds a second session.
 */
internal object SleepSessions {
    fun record(night: Night, title: String, notes: String, zone: ZoneId): SleepSessionRecord = SleepSessionRecord(
        startTime = night.start,
        startZoneOffset = zone.rules.getOffset(night.start),
        endTime = night.end,
        endZoneOffset = zone.rules.getOffset(night.end),
        metadata = Metadata.activelyRecorded(Device(type = Device.TYPE_PHONE), clientRecordId = night.id.value),
        title = title,
        notes = notes
    )
}
