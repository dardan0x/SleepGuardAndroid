package com.dardan.sleepguard.adapter.persistence.files

import com.dardan.sleepguard.adapter.persistence.room.RecordingGapCodec
import com.dardan.sleepguard.adapter.persistence.room.SleepStageCodec
import com.dardan.sleepguard.adapter.persistence.room.SnoreBurstCodec
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds
import org.json.JSONArray
import org.json.JSONObject

/**
 * A checkpointed night as JSON (`org.json`, part of Android). Times in epoch
 * milliseconds, as the database stores them; value lists in the database's codecs.
 * Tested by round trip (FileCheckpointStoreTest).
 */
internal object CheckpointCodec {
    /** Raised when the format changes; a checkpoint of another version is not read. */
    private const val VERSION = 1

    fun encode(night: Night): String = JSONObject()
        .put("version", VERSION)
        .put("id", night.id.value)
        .put("startMs", night.start.toEpochMilli())
        .put("endMs", night.end.toEpochMilli())
        .put("averageDb", night.averageDb)
        .put("peakDb", night.peakDb)
        .put("endReason", night.endReason.name)
        .put("recordingGaps", RecordingGapCodec.encode(night.recordingGaps))
        .put("sleepStages", SleepStageCodec.encode(night.sleepStages))
        .put("events", JSONArray(night.events.map(::encode)))
        .toString()

    /**
     * The night, or `null` for a checkpoint of another version. Throws `JSONException`
     * or `IllegalArgumentException` on a damaged one.
     */
    fun decode(text: String): Night? {
        val json = JSONObject(text)
        if (json.getInt("version") != VERSION) return null
        val events = json.getJSONArray("events")
        return Night(
            id = NightId(json.getString("id")),
            start = Instant.ofEpochMilli(json.getLong("startMs")),
            end = Instant.ofEpochMilli(json.getLong("endMs")),
            averageDb = json.getDouble("averageDb"),
            peakDb = json.getDouble("peakDb"),
            events = (0 until events.length()).map { decodeEvent(events.getJSONObject(it)) },
            recordingGaps = RecordingGapCodec.decode(json.getString("recordingGaps")),
            sleepStages = SleepStageCodec.decode(json.getString("sleepStages")),
            endReason = Night.EndReason.valueOf(json.getString("endReason"))
        )
    }

    private fun encode(event: NightEvent): JSONObject = JSONObject()
        .put("id", event.id.value)
        .put("startMs", event.start.toEpochMilli())
        .put("durationMs", event.duration.inWholeMilliseconds)
        .put("category", event.category.name)
        .put("intensity", event.intensity.name)
        .put("averageDb", event.averageDb)
        .put("peakDb", event.peakDb)
        .put("averageConfidence", event.averageConfidence)
        .put("bursts", SnoreBurstCodec.encode(event.bursts))
        .put("clipFileName", event.clipFileName ?: JSONObject.NULL)
        .put("averageSpectralScore", event.averageSpectralScore)
        .put("dominantFrequency", event.dominantFrequency)
        .put("spectralCentroid", event.spectralCentroid)
        .put("lowFreqRatio", event.lowFreqRatio)

    private fun decodeEvent(json: JSONObject) = NightEvent(
        id = NightEventId(json.getString("id")),
        start = Instant.ofEpochMilli(json.getLong("startMs")),
        duration = json.getLong("durationMs").milliseconds,
        category = SoundCategory.valueOf(json.getString("category")),
        intensity = SnoreIntensity.valueOf(json.getString("intensity")),
        averageDb = json.getDouble("averageDb"),
        peakDb = json.getDouble("peakDb"),
        averageConfidence = json.getDouble("averageConfidence"),
        bursts = SnoreBurstCodec.decode(json.getString("bursts")),
        clipFileName = if (json.isNull("clipFileName")) null else json.getString("clipFileName"),
        averageSpectralScore = json.getDouble("averageSpectralScore"),
        dominantFrequency = json.getDouble("dominantFrequency"),
        spectralCentroid = json.getDouble("spectralCentroid"),
        lowFreqRatio = json.getDouble("lowFreqRatio")
    )
}
