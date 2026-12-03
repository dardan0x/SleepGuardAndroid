package com.dardan.sleepguard.feature.recording

import java.time.Clock
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toKotlinDuration
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** The time now, then once a second: the countdown and the bedside clock redraw on it. */
internal fun Clock.ticks(): Flow<Instant> = flow {
    while (true) {
        emit(instant())
        delay(1.seconds)
    }
}

internal fun Instant.since(earlier: Instant): Duration = java.time.Duration.between(earlier, this).toKotlinDuration()
