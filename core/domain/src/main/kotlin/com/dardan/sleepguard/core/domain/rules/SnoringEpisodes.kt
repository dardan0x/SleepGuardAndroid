package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.NightEpisode
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.SoundCategory
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toKotlinDuration

/**
 * Groups snoring events into episodes, so every screen shows and scores a night
 * the same way (SleepCore's `SnoringEpisodes`).
 */
public object SnoringEpisodes {
    /** Events at most this far apart (previous episode end → next start) merge. */
    public val mergeGap: kotlin.time.Duration = 5.minutes

    /**
     * Episodes shorter than this (summed event spans) are hidden and not counted
     * as events: likely false positives. Their time still counts as snoring.
     */
    public val minimumDisplayDuration: kotlin.time.Duration = 3.seconds

    /** Every episode, in time order. Non-snoring events are ignored. */
    public fun all(events: List<NightEvent>): List<NightEpisode> {
        val snoring = events.filter { it.category == SoundCategory.SNORING }.sortedBy { it.start }
        if (snoring.isEmpty()) return emptyList()

        val episodes = mutableListOf<NightEpisode>()
        var current = mutableListOf(snoring.first())
        var currentEnd = snoring.first().end
        for (event in snoring.drop(1)) {
            if (java.time.Duration.between(currentEnd, event.start).toKotlinDuration() <= mergeGap) {
                current += event
                if (event.end.isAfter(currentEnd)) currentEnd = event.end
            } else {
                episodes += NightEpisode(current)
                current = mutableListOf(event)
                currentEnd = event.end
            }
        }
        episodes += NightEpisode(current)
        return episodes
    }

    /** The episodes worth showing. */
    public fun displayable(events: List<NightEvent>): List<NightEpisode> =
        all(events).filter { it.snoreDuration >= minimumDisplayDuration }

    /**
     * What to play when a list row for [event] is tapped. A snoring row stands for
     * a whole episode and is keyed by its representative event, so that event
     * plays the episode's events in order; anything else plays alone.
     */
    public fun playbackEvents(event: NightEvent, events: List<NightEvent>): List<NightEvent> =
        displayable(events).firstOrNull { it.representativeEvent.id == event.id }?.events ?: listOf(event)
}
