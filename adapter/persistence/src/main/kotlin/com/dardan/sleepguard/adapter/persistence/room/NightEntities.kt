package com.dardan.sleepguard.adapter.persistence.room

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

/*
 * Persistence records. Internal: no row type leaves this module; the repository
 * maps them to domain values (NightMappers.kt). Enums are stored by name, so
 * renaming a domain enum constant needs a migration.
 */

@Entity(tableName = "nights")
internal data class NightEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "start_epoch_ms") val startEpochMs: Long,
    @ColumnInfo(name = "end_epoch_ms") val endEpochMs: Long,
    @ColumnInfo(name = "average_db") val averageDb: Double,
    @ColumnInfo(name = "peak_db") val peakDb: Double,
    @ColumnInfo(name = "end_reason") val endReason: String,
    /** Encoded by [RecordingGapCodec]. */
    @ColumnInfo(name = "recording_gaps") val recordingGaps: String,
    /** Encoded by [SleepStageCodec]. */
    @ColumnInfo(name = "sleep_stages") val sleepStages: String,
    // The summary, stored with the night so lists never read events.
    val score: Int,
    @ColumnInfo(name = "snoring_ms") val snoringMs: Long,
    @ColumnInfo(name = "event_count") val eventCount: Int,
    @ColumnInfo(name = "loudest_intensity") val loudestIntensity: String?,
    /** `SleepScore.cacheVersion` of the config that computed the summary. */
    @ColumnInfo(name = "score_version") val scoreVersion: String
)

@Entity(
    tableName = "night_events",
    foreignKeys = [
        ForeignKey(
            entity = NightEntity::class,
            parentColumns = ["id"],
            childColumns = ["night_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("night_id")]
)
internal data class NightEventEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "night_id") val nightId: String,
    @ColumnInfo(name = "start_epoch_ms") val startEpochMs: Long,
    @ColumnInfo(name = "duration_ms") val durationMs: Long,
    val category: String,
    val intensity: String,
    @ColumnInfo(name = "average_db") val averageDb: Double,
    @ColumnInfo(name = "peak_db") val peakDb: Double,
    @ColumnInfo(name = "average_confidence") val averageConfidence: Double,
    /** Encoded by [SnoreBurstCodec]. */
    val bursts: String,
    @ColumnInfo(name = "clip_file_name") val clipFileName: String?,
    @ColumnInfo(name = "average_spectral_score") val averageSpectralScore: Double,
    @ColumnInfo(name = "dominant_frequency") val dominantFrequency: Double,
    @ColumnInfo(name = "spectral_centroid") val spectralCentroid: Double,
    @ColumnInfo(name = "low_freq_ratio") val lowFreqRatio: Double
)

internal data class NightWithEvents(
    @Embedded val night: NightEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["night_id"])
    val events: List<NightEventEntity>
)

/** One row of [NightDao.nightClips]: a night and one of its clip names (`null` when it has none). */
internal data class NightClipRow(
    @ColumnInfo(name = "night_id") val nightId: String,
    @ColumnInfo(name = "start_epoch_ms") val startEpochMs: Long,
    @ColumnInfo(name = "clip_file_name") val clipFileName: String?
)
