package com.dardan.sleepguard.core.domain.common

import java.time.Instant
import kotlin.time.Duration
import kotlin.time.toJavaDuration
import kotlin.time.toKotlinDuration

/** The time from [earlier] to this instant; negative when [earlier] is later. Swift's `timeIntervalSince`. */
internal fun Instant.since(earlier: Instant): Duration = java.time.Duration.between(earlier, this).toKotlinDuration()

/** This instant moved by [duration]. Swift's `addingTimeInterval`. */
internal operator fun Instant.plus(duration: Duration): Instant = plus(duration.toJavaDuration())
