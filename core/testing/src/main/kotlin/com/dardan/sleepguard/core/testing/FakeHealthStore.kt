package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.HealthStore

/**
 * A health store in memory: [available] and [writable] say what the phone and the user allow;
 * [written] keeps each night written, by id. Set [failure] to make the next writes throw it.
 */
public class FakeHealthStore(public var available: Boolean = true, public var writable: Boolean = false) :
    HealthStore {
    public val written: MutableMap<String, Pair<Night, NightSummary>> = mutableMapOf()
    public var failure: Throwable? = null

    override fun isAvailable(): Boolean = available

    override suspend fun canWrite(): Boolean = available && writable

    override suspend fun write(night: Night, summary: NightSummary) {
        failure?.let { throw it }
        if (!canWrite()) throw SecurityException("Writing sleep isn't allowed")
        written[night.id.value] = night to summary
    }
}
