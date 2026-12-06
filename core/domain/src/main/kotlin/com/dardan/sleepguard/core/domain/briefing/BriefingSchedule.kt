package com.dardan.sleepguard.core.domain.briefing

import com.dardan.sleepguard.core.domain.model.NightSummary
import java.time.Instant
import java.time.ZoneId

/** When the briefing opens: once per new night, the morning after (SleepCore's `BriefingSchedule`). */
public object BriefingSchedule {
    /** There's a scored night, it didn't start today, and the briefing hasn't been shown since it ended. */
    public fun isDue(latest: NightSummary?, lastShown: Instant?, now: Instant, zone: ZoneId): Boolean =
        latest != null &&
            latest.start.atZone(zone).toLocalDate() != now.atZone(zone).toLocalDate() &&
            (lastShown == null || lastShown < latest.end)
}
