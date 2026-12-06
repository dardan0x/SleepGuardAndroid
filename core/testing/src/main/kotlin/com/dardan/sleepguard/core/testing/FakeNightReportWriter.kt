package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.NightReportWriter
import com.dardan.sleepguard.core.domain.report.NightReport
import kotlinx.coroutines.CompletableDeferred

/**
 * Records each report written and returns [FILE]. [failure] is thrown on the next write; while
 * [gate] is set, a write waits until it completes (to see the screen while the report is made).
 */
public class FakeNightReportWriter : NightReportWriter {
    public val written: MutableList<NightReport> = mutableListOf()
    public var failure: Throwable? = null
    public var gate: CompletableDeferred<Unit>? = null

    override suspend fun write(report: NightReport): String {
        gate?.await()
        failure?.let { throw it }
        written += report
        return FILE
    }

    public companion object {
        public const val FILE: String = "SleepGuard-2026-12-05.pdf"
    }
}
