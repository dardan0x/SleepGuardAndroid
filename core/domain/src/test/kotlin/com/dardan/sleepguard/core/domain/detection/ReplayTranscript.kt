package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.model.NightEventId
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.DurationUnit

/** One fixture row: seconds from the excerpt's start, and the classified input. */
internal data class ReplaySample(val elapsed: Double, val input: DetectionInput)

/** SleepCore's replay fixtures and goldens (test resources, `replay/`). */
internal object ReplayFixture {
    val names = listOf("sustained-snoring", "sparse-snores", "loud-onset", "short-bursts-and-quiet")

    /** Medium sensitivity; sleep talking off (the source log predates speech confidence). */
    val settings = DetectionStateMachine.Settings(
        minEventDuration = kotlin.time.Duration.parse("1s"),
        highConfidenceGate = 0.55f,
        detectSleepTalking = false
    )

    fun load(name: String): List<ReplaySample> = resource("$name.csv").lineSequence().drop(1)
        .filter { it.isNotEmpty() }
        .map { line ->
            val (elapsed, db, spectral, confidence, state) = line.split(',')
            ReplaySample(
                elapsed.toDouble(),
                DetectionInput(
                    db = db.toFloat(),
                    spectralScore = spectral.toFloat(),
                    snoreConfidence = confidence.toFloat(),
                    snoreState = DetectionState.valueOf(state.uppercase())
                )
            )
        }.toList()

    fun golden(name: String): String = resource("$name.golden.txt")

    private fun resource(name: String): String =
        checkNotNull(ReplayFixture::class.java.getResource("/replay/$name")) { "No fixture $name" }.readText()
}

/**
 * A readable, line-per-decision record of a replay, the same text SleepCore's
 * `ReplayTranscript` writes. Times are seconds from the excerpt's start.
 */
internal object ReplayTranscript {
    val origin: Instant = Instant.EPOCH

    /** Batches from the samples, then from the night's end. */
    data class Run(val samples: List<DetectionEngine.Batch>, val sessionEnd: List<DetectionEngine.Batch> = emptyList())

    fun at(elapsed: Double): Instant = origin.plusNanos(Math.round(elapsed * NANOS_PER_SECOND))

    fun sampleMessages(samples: List<ReplaySample>): List<DetectionEngine.Message> =
        samples.map { DetectionEngine.Message.Sample(it.input, at(it.elapsed)) }

    fun endTime(samples: List<ReplaySample>): Instant = at(samples.lastOrNull()?.elapsed ?: 0.0)

    /** The bare machine, one batch per call that produced outputs. */
    fun machineRun(samples: List<ReplaySample>, settings: DetectionStateMachine.Settings): Run {
        val machine = DetectionStateMachine(settings)
        val batches = samples.mapNotNull { sample ->
            val now = at(sample.elapsed)
            machine.ingest(sample.input, now).takeIf { it.isNotEmpty() }?.let { DetectionEngine.Batch(it, now) }
        }
        val end = endTime(samples)
        val last = machine.finalizeActiveEvents(end).takeIf { it.isNotEmpty() }?.let { DetectionEngine.Batch(it, end) }
        return Run(batches, listOfNotNull(last))
    }

    fun make(name: String, samples: List<ReplaySample>, settings: DetectionStateMachine.Settings): String =
        render(name, samples, settings, machineRun(samples, settings))

    /** Event ids are random, so they are numbered in order of appearance. */
    fun render(name: String, samples: List<ReplaySample>, settings: DetectionStateMachine.Settings, run: Run): String {
        val numbers = mutableMapOf<NightEventId, Int>()
        var melodyRequests = 0
        val lines = mutableListOf(
            "# $name: ${samples.size} samples, ${seconds(samples.lastOrNull()?.elapsed ?: 0.0)} s",
            "# minEventDuration ${settings.minEventDuration.toDouble(DurationUnit.SECONDS)} s, " +
                "highConfidenceGate ${settings.highConfidenceGate}, " +
                "sleep talking ${if (settings.detectSleepTalking) "on" else "off"}"
        )
        fun record(batch: DetectionEngine.Batch) {
            for (output in batch.outputs) {
                if (output == DetectionOutput.MelodyRequested) {
                    melodyRequests += 1
                } else {
                    lines += line(output, batch.time, numbers)
                }
            }
        }
        run.samples.forEach(::record)
        lines += "# session end"
        run.sessionEnd.forEach(::record)
        lines += "# melodyRequested $melodyRequests"
        return lines.joinToString("\n") + "\n"
    }

    private fun line(output: DetectionOutput, at: Instant, numbers: MutableMap<NightEventId, Int>): String {
        val now = time(at)
        return when (output) {
            is DetectionOutput.SnoreEventStarted -> {
                numbers[output.id] = numbers.size + 1
                "$now started #${numbers[output.id]} from ${time(output.start)}"
            }

            is DetectionOutput.SnoreEventFinalized -> with(output.event) {
                val end = since(start) + duration.toDouble(DurationUnit.SECONDS)
                "$now finalized #${numbers[id] ?: 0} ${time(start)}–${seconds(end)} " +
                    "${intensity.name.lowercase()} avg ${fixed(averageDb, 2)} peak ${fixed(peakDb, 2)} " +
                    "conf ${fixed(averageConfidence, 3)} spectral ${fixed(averageSpectralScore, 3)} " +
                    "bursts ${bursts.size}"
            }

            is DetectionOutput.SnoreEventDiscarded -> "$now discarded #${numbers[output.id] ?: 0} ${reason(
                output.reason
            )}"

            is DetectionOutput.SpeechEventFinalized ->
                "$now speech ${time(output.event.start)} for ${seconds(output.event.duration)}"

            else -> "$now $output"
        }
    }

    private fun time(instant: Instant) = seconds(since(instant))

    /** The first differing line, or `null` when equal. */
    fun firstDifference(expected: String, actual: String): String? {
        if (expected == actual) return null
        val old = expected.split("\n")
        val new = actual.split("\n")
        val index = old.indices.firstOrNull { it >= new.size || old[it] != new[it] } ?: old.size
        return "First difference at line ${index + 1}:\n  golden: ${old.getOrElse(index) { "<end>" }}\n" +
            "  actual: ${new.getOrElse(index) { "<end>" }}"
    }

    /** Ids renumbered in order of appearance, so two runs compare. */
    fun Run.normalizingIds(): Run {
        val numbers = mutableMapOf<NightEventId, NightEventId>()
        fun id(original: NightEventId) = numbers.getOrPut(original) { NightEventId("#${numbers.size + 1}") }
        fun map(batch: DetectionEngine.Batch) = batch.copy(
            outputs = batch.outputs.map { output ->
                when (output) {
                    is DetectionOutput.SnoreEventStarted -> output.copy(id = id(output.id))

                    is DetectionOutput.SnoreEventDiscarded -> output.copy(id = id(output.id))

                    is DetectionOutput.SnoreEventFinalized -> output.copy(
                        event = output.event.copy(id = id(output.event.id))
                    )

                    else -> output
                }
            }
        )
        return Run(samples.map(::map), sessionEnd.map(::map))
    }

    private fun since(instant: Instant): Double =
        java.time.Duration.between(origin, instant).toNanos().nanoseconds.toDouble(DurationUnit.SECONDS)

    private fun seconds(value: Double) = fixed(value, 3)

    private fun seconds(value: Duration) = fixed(value.toDouble(DurationUnit.SECONDS), 3)

    /** Swift's `belowMinimumDuration`, `lowConfidenceShortEvent`. */
    private fun reason(reason: DetectionOutput.DiscardReason) = when (reason) {
        DetectionOutput.DiscardReason.BELOW_MINIMUM_DURATION -> "belowMinimumDuration"
        DetectionOutput.DiscardReason.LOW_CONFIDENCE_SHORT_EVENT -> "lowConfidenceShortEvent"
    }

    /**
     * `%.<digits>f` as C's printf writes it (SleepCore's goldens): the double's exact
     * binary value, rounded half-even. Java's `String.format` rounds ties differently.
     */
    private fun fixed(value: Double, digits: Int): String =
        BigDecimal(value).setScale(digits, RoundingMode.HALF_EVEN).toPlainString()

    private const val NANOS_PER_SECOND = 1_000_000_000.0
}
