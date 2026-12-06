package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.briefing.LifestyleLog
import com.dardan.sleepguard.core.domain.port.LifestyleLogStore

/** Keeps the answers in memory. Set [failure] to make the next reads and saves throw it. */
public class FakeLifestyleLogStore(initial: List<LifestyleLog> = emptyList()) : LifestyleLogStore {
    public val stored: MutableList<LifestyleLog> = initial.toMutableList()
    public var failure: Throwable? = null

    override suspend fun logs(): List<LifestyleLog> {
        failure?.let { throw it }
        return stored.toList()
    }

    override suspend fun save(log: LifestyleLog) {
        failure?.let { throw it }
        stored.removeAll { it.night == log.night }
        stored += log
    }
}
