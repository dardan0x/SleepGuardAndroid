package com.dardan.sleepguard.core.domain.detection

import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** The time rules of [DetectionStateMachine], SleepCore's values. */
internal object DetectionTiming {
    /** Silence that ends an event. */
    val EVENT_GAP_THRESHOLD = 10.seconds

    /**
     * How long a run must last, first sample to latest, before it counts as
     * sustained: between two and three 50 ms intervals, so three samples at 20 Hz.
     */
    val SUSTAINED_RUN_DURATION = 75.milliseconds

    /** The melody plays at least this long before non-snoring can stop it. */
    val MELODY_MIN_PLAY_DURATION = 4.seconds

    /** After the melody stops, snoring must resume within this delay for the gap to count as snoring. */
    val POST_MELODY_BREATHING_DELAY = 3.seconds
}
