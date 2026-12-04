package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.port.HealthStore
import java.time.Instant

/**
 * A health store in memory: [available] and [writable] say what the phone and the user allow;
 * [written] keeps each night written, by id; [stages] is what other apps stored, returned for
 * every range, and [stageReads] counts the reads. Set [failure] to make the next writes and
 * reads throw it.
 */
public class FakeHealthStore(public var available: Boolean = true, public var writable: Boolean = false) :
    HealthStore {
    public val written: MutableMap<String, Pair<Night, NightSummary>> = mutableMapOf()
    public var failure: Throwable? = null
    public var stages: List<SleepStageSegment> = emptyList()
    public var stageReads: Int = 0
        private set

    override fun isAvailable(): Boolean = available

    override suspend fun canWrite(): Boolean = available && writable

    override suspend fun write(night: Night, summary: NightSummary) {
        failure?.let { throw it }
        if (!canWrite()) throw SecurityException("Writing sleep isn't allowed")
        written[night.id.value] = night to summary
    }

    override suspend fun stages(start: Instant, end: Instant): List<SleepStageSegment> {
        stageReads++
        failure?.let { throw it }
        return if (available) stages else emptyList()
    }
}
