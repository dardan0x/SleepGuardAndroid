package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.briefing.LifestyleLog

/** The briefing survey's answers, on this device only. */
public interface LifestyleLogStore {
    /** Every answer, oldest first. Nothing stored, or storage that can't be read, is none. */
    public suspend fun logs(): List<LifestyleLog>

    /**
     * Keeps [log]; an earlier answer for the same night (the same start) is replaced. Throws
     * [java.io.IOException] when the write fails; the stored answers are then unchanged.
     */
    public suspend fun save(log: LifestyleLog)
}
