package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import java.time.Instant
import kotlin.time.Duration

/** Which events a night's event list shows. Mirrors SleepCore's `EventFilter`. */
public enum class EventFilter {
    ALL,
    SNORING,
    SLEEP_TALKING,
    NOISE;

    public fun includes(category: SoundCategory): Boolean = when (this) {
        ALL -> true
        SNORING -> category == SoundCategory.SNORING
        SLEEP_TALKING -> category == SoundCategory.SLEEP_TALKING
        NOISE -> category.isNoise
    }

    public companion object {
        /**
         * The filters to offer: every one, when the night has more than one kind
         * of event (otherwise none, and no picker). Without sleep-talking
         * detection, that filter and that kind don't count.
         */
        public fun options(events: List<NightEvent>, includeSleepTalking: Boolean = true): List<EventFilter> {
            val kinds = events.mapNotNullTo(mutableSetOf()) { event ->
                when {
                    event.category == SoundCategory.SNORING -> SNORING
                    event.category == SoundCategory.SLEEP_TALKING -> SLEEP_TALKING.takeIf { includeSleepTalking }
                    else -> NOISE
                }
            }
            if (kinds.size <= 1) return emptyList()
            return entries.filter { includeSleepTalking || it != SLEEP_TALKING }
        }
    }
}

private val SoundCategory.isNoise: Boolean
    get() = this == SoundCategory.NOISE || this == SoundCategory.COUGHING || this == SoundCategory.OTHER

/** One row of a night's event list. Mirrors SleepCore's `EventListRow`. */
public data class EventListRow(
    /**
     * The event that plays first when the row is tapped: a snoring episode's
     * representative (its longest event), or the event itself.
     */
    val id: NightEventId,
    /** When it began: for snoring, the episode's start. */
    val start: Instant,
    /** For snoring, the episode's snoring time. */
    val duration: Duration,
    val category: SoundCategory,
    val intensity: SnoreIntensity
) {
    /** What tapping the row plays: a snoring row's whole episode in order, anything else alone. */
    public fun playback(events: List<NightEvent>): List<NightEvent> {
        val event = events.firstOrNull { it.id == id } ?: return emptyList()
        return SnoringEpisodes.playbackEvents(event, events)
    }

    public companion object {
        /**
         * The list both apps show: snoring as one row per displayable episode,
         * every other event on its own, under [filter], in time order.
         */
        public fun rows(night: Night, filter: EventFilter = EventFilter.ALL): List<EventListRow> {
            val snoring = night.displayableEpisodes.map { episode ->
                EventListRow(
                    id = episode.representativeEvent.id,
                    start = episode.start,
                    duration = episode.snoreDuration,
                    category = SoundCategory.SNORING,
                    intensity = episode.intensity
                )
            }
            val others = night.events.filter { it.category != SoundCategory.SNORING }.map { event ->
                EventListRow(event.id, event.start, event.duration, event.category, event.intensity)
            }
            return (snoring + others).filter { filter.includes(it.category) }.sortedBy { it.start }
        }
    }
}
