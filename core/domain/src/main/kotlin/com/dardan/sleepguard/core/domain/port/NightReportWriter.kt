package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.report.NightReport

/** Makes a night's report into a document the user can share. */
public interface NightReportWriter {
    /**
     * Writes [report] as a PDF titled with the app's name, replacing any report written before,
     * and returns its file name (the app shares it from the reports folder).
     * Throws [java.io.IOException] when it can't be written.
     */
    public suspend fun write(report: NightReport): String
}
