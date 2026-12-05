package com.dardan.sleepguard.adapter.report

import com.dardan.sleepguard.core.domain.report.NightReport
import kotlin.math.ceil

/**
 * A report page's geometry, in PDF points (SleepGuard's report): US Letter, and which page holds
 * what. Row counts are conservative, so a row is never cut off at the bottom.
 */
internal object ReportLayout {
    const val WIDTH = 612
    const val HEIGHT = 792
    const val MARGIN = 40f
    const val ROW_HEIGHT = 44f
    const val SECTION_SPACING = 32f
    const val HEADER_HEIGHT = 140f
    const val SCORE_CARD_HEIGHT = 140f
    const val STATS_HEIGHT = 196f
    const val STAGES_HEIGHT = 140f
    const val TALKING_HEIGHT = 80f

    /** The events table's title and column names. */
    const val EVENTS_TITLE_HEIGHT = 64f
    const val FOOTER_HEIGHT = 56f

    /** One page: [summary] on the first; [sleepTalking] when its card is drawn there; then [rows]. */
    data class Page(
        val summary: Boolean,
        val sleepTalking: Boolean,
        val rows: List<NightReport.Row>,
        /** An earlier page already started the events table. */
        val continued: Boolean
    )

    /**
     * The report's pages. As on iOS, the first page has the summary and the rows that fit under it.
     * When stages and sleep talking together leave the summary too tall for the page (iOS's
     * report overflows there), the sleep-talking card opens the second page instead.
     */
    fun pages(report: NightReport): List<Page> {
        val talking = report.sleepTalking != null
        val talkingFits = summaryBottom(report, withTalking = true) <= HEIGHT - FOOTER_HEIGHT
        val firstUsed = summaryBottom(report, withTalking = talking && talkingFits) + SECTION_SPACING +
            EVENTS_TITLE_HEIGHT + FOOTER_HEIGHT
        val first = (maxOf(0f, HEIGHT - firstUsed) / ROW_HEIGHT).toInt()
        val later = laterCapacity()
        val rows = report.rows
        if (!talking || talkingFits) {
            return report.pages(first, later).mapIndexed { index, pageRows ->
                Page(summary = index == 0, sleepTalking = index == 0 && talking, pageRows, continued = false)
            }.fixContinued()
        }
        val talkingRows = ceil((TALKING_HEIGHT + SECTION_SPACING) / ROW_HEIGHT).toInt()
        val second = rows.drop(first).take(later - talkingRows)
        val rest = rows.drop(first + second.size).chunked(later)
        val pages = listOf(Page(summary = true, sleepTalking = false, rows.take(first), continued = false)) +
            Page(summary = false, sleepTalking = true, second, continued = false) +
            rest.map { Page(summary = false, sleepTalking = false, it, continued = false) }
        return pages.fixContinued()
    }

    /** Rows on a page without the summary. */
    fun laterCapacity(): Int = ((HEIGHT - MARGIN - EVENTS_TITLE_HEIGHT - FOOTER_HEIGHT) / ROW_HEIGHT).toInt()

    /** Where the first page's summary ends: header, score card, stats, stages, maybe sleep talking. */
    private fun summaryBottom(report: NightReport, withTalking: Boolean): Float {
        var bottom = HEADER_HEIGHT + SECTION_SPACING + SCORE_CARD_HEIGHT + SECTION_SPACING + STATS_HEIGHT
        if (report.stages != null) bottom += SECTION_SPACING + STAGES_HEIGHT
        if (withTalking) bottom += SECTION_SPACING + TALKING_HEIGHT
        return bottom
    }

    private fun List<Page>.fixContinued(): List<Page> =
        mapIndexed { index, page -> page.copy(continued = take(index).any { it.rows.isNotEmpty() }) }
}
