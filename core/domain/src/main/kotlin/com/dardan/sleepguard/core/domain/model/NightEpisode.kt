package com.dardan.sleepguard.core.domain.model

import java.time.Instant
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toKotlinDuration

/**
 * Snoring events close enough in time to read as one episode. Built by
 * `SnoringEpisodes` from a night's snoring events; never stored.
 *
 * Not a data class: the constructor sorts its events, as SleepCore's does, so
 * equality is defined on the sorted list.
 */
public class NightEpisode(events: List<NightEvent>) {
    init {
        require(events.isNotEmpty()) { "An episode has at least one event" }
    }

    /** Time-ordered; never empty. */
    public val events: List<NightEvent> = events.sortedBy { it.start }

    /** The first event's id, so an episode keeps its identity between builds. */
    public val id: NightEventId get() = events.first().id

    public val start: Instant get() = events.first().start

    /** The latest event end. */
    public val end: Instant get() = events.maxOf { it.end }

    /** From the first event's start to the latest event end. */
    public val duration: Duration get() = java.time.Duration.between(start, end).toKotlinDuration()

    /** The loudest intensity of any event in the episode. */
    public val intensity: SnoreIntensity get() = events.maxOf { it.intensity }

    /** Sum of the events' spans. */
    public val snoreDuration: Duration get() = events.fold(Duration.ZERO) { sum, event -> sum + event.duration }

    /** Sum of measured sound (bursts), melody gaps excluded. */
    public val measuredDuration: Duration
        get() = events.fold(Duration.ZERO) { sum, event -> sum + event.measuredDuration }

    /** The loudest moment in the episode. */
    public val peakDb: Double get() = events.maxOf { it.peakDb }

    /** Duration-weighted mean of the events' average level. */
    public val averageDb: Double
        get() {
            val total = snoreDuration.toDouble(DurationUnit.SECONDS)
            if (total <= 0.0) return 0.0
            return events.sumOf { it.averageDb * it.duration.toDouble(DurationUnit.SECONDS) } / total
        }

    /** The longest event: the one a list row plays first. The first of equals wins. */
    public val representativeEvent: NightEvent get() = events.maxBy { it.duration }

    override fun equals(other: Any?): Boolean = other is NightEpisode && other.events == events

    override fun hashCode(): Int = events.hashCode()

    override fun toString(): String = "NightEpisode(events=$events)"
}
