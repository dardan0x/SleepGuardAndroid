package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import com.dardan.sleepguard.core.testing.FakeAudioCapture
import com.dardan.sleepguard.core.testing.Sample
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope

/** [Sample.start] plus [millis]. */
internal fun at(millis: Long): Instant = Sample.at(millis.milliseconds)

internal fun reading(millis: Long, db: Float, snore: Float = 0f, speech: Float = 0f) = CaptureSample(
    at(millis),
    db = db,
    peakDb = db,
    spectralScore = 0f,
    snoreConfidence = snore,
    speechConfidence = speech
)

/**
 * Drives a [RecordingSession] with scripted 50 ms samples, past the decimator, waiting
 * for detection after each, as the iOS app's harness does.
 */
internal class SessionHarness(
    scope: TestScope,
    sensitivity: DetectionSensitivity = DetectionSensitivity.MEDIUM,
    sleepTalking: Boolean = false,
    checkpoints: RecordingCheckpointStore? = null,
    interrupter: ((Clock) -> InterrupterSetup)? = null
) {
    val capture = FakeAudioCapture()

    /** The time of the latest sample: when the night's melody stops, by its clock. */
    val clock = object : Clock() {
        override fun getZone(): ZoneId = ZoneOffset.UTC

        override fun withZone(zone: ZoneId?): Clock = this

        override fun instant(): Instant = at(SAMPLE_MILLIS * tick)
    }
    val session = RecordingSession(
        capture,
        scope.backgroundScope,
        StandardTestDispatcher(scope.testScheduler),
        Sample.start,
        RecordingSettings(sensitivity, sleepTalking),
        checkpoints,
        interrupterSetup = interrupter?.invoke(clock)
    )
    private var tick = 0
    private var stopped: RecordingDraft? = null

    suspend fun snore(seconds: Double, db: Float, confidence: Float) = feed(seconds, db, snore = confidence)

    suspend fun speech(seconds: Double, db: Float, confidence: Float) = feed(seconds, db, speech = confidence)

    suspend fun silence(seconds: Double) = feed(seconds, db = -60f)

    /** Ends the night at the last sample. */
    suspend fun stop(): RecordingDraft = session.stop(at(SAMPLE_MILLIS * tick)).also { stopped = it }

    private suspend fun feed(seconds: Double, db: Float, snore: Float = 0f, speech: Float = 0f) {
        repeat(Math.round(seconds / 0.05).toInt()) {
            tick += 1
            session.ingest(reading(SAMPLE_MILLIS * tick, db, snore, speech))
            session.awaitProcessed()
        }
    }

    /** One line per event in time order, in the iOS harness's format. */
    suspend fun summary(): List<String> {
        val draft = stopped ?: session.currentDraft()
        return draft.events.sortedBy { it.start }.map { event ->
            val bursts = event.bursts.joinToString(", ") { "${f(it.startOffset)}-${f(it.endOffset)}" }
            "${camel(event.category)} ${event.intensity.name.lowercase()} " +
                "t=${f(java.time.Duration.between(Sample.start, event.start).toNanos() / 1e9)} " +
                "d=${f(event.duration)} avg=${f(event.averageDb, 1)} peak=${f(event.peakDb, 1)} " +
                "conf=${f(event.averageConfidence)} bursts=[$bursts]"
        }
    }

    private fun camel(category: SoundCategory) = if (category ==
        SoundCategory.SLEEP_TALKING
    ) {
        "sleepTalking"
    } else {
        "snoring"
    }

    private fun f(value: Duration) = f(value.toDouble(DurationUnit.SECONDS))

    private fun f(value: Double, digits: Int = 2) = String.format(Locale.ROOT, "%.${digits}f", value)

    companion object {
        const val SAMPLE_MILLIS = 50L
    }
}

/** A checkpoint store whose first save waits until the test opens it: a disk stuck on one write. */
internal class GatedCheckpointStore : RecordingCheckpointStore {
    val saved = mutableListOf<Night>()
    private val gate = CompletableDeferred<Unit>()
    private var isFirst = true

    fun open() {
        gate.complete(Unit)
    }

    override suspend fun save(night: Night) {
        if (isFirst) {
            isFirst = false
            gate.await()
        }
        saved += night
    }

    override suspend fun load(): Night? = saved.lastOrNull()

    override suspend fun clear() = Unit
}
