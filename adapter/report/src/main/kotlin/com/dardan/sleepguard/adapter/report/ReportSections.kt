package com.dardan.sleepguard.adapter.report

import android.content.res.Resources
import com.dardan.sleepguard.adapter.report.ReportLayout.MARGIN
import com.dardan.sleepguard.adapter.report.ReportLayout.ROW_HEIGHT
import com.dardan.sleepguard.adapter.report.ReportLayout.WIDTH
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.StageStats
import com.dardan.sleepguard.core.domain.report.NightReport
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** The report's sections below the score card. Each draws from [top] and returns its bottom. */
internal class ReportSections(private val resources: Resources, zone: ZoneId, locale: Locale) {
    private val timeFormat = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).withZone(zone)
    private val right = WIDTH - MARGIN

    /** Duration, snoring share, snore time, events, and sleep talking when there was some: three a row. */
    fun stats(page: PageCanvas, report: NightReport, top: Float): Float {
        val stats = buildList {
            add(Triple("⏱", R.string.report_stat_duration, ReportText.duration(report.duration)))
            add(Triple("📊", R.string.report_stat_snoring, ReportText.percent(report.snoringShare)))
            add(Triple("🔊", R.string.report_stat_snore_time, ReportText.duration(report.snoringDuration)))
            add(Triple("🔔", R.string.report_stat_events, "${report.eventCount}"))
            report.sleepTalking?.let { add(Triple("🗣", R.string.report_sleep_talking, "${it.count}")) }
        }
        val width = (right - MARGIN - 2 * GAP) / COLUMNS
        stats.forEachIndexed { index, (icon, label, value) ->
            val x = MARGIN + index % COLUMNS * (width + GAP)
            val y = top + index / COLUMNS * (STAT_HEIGHT + GAP)
            page.box(x, y, x + width, y + STAT_HEIGHT, radius = 16f, color = ReportPalette.CARD)
            var line = page.text(icon, x = x + PADDING, top = y + 12f, size = 20f, color = ReportPalette.TEXT_PRIMARY)
            line = page.text(
                resources.getString(label).uppercase(),
                x = x + PADDING,
                top = line + 2f,
                size = 11f,
                color = ReportPalette.TEXT_SECONDARY,
                weight = PageCanvas.Weight.SEMIBOLD
            )
            page.text(
                value,
                x = x + PADDING,
                top = line + 2f,
                size = 22f,
                color = ReportPalette.TEXT_PRIMARY,
                weight = BOLD
            )
        }
        val rows = (stats.size + COLUMNS - 1) / COLUMNS
        return top + rows * STAT_HEIGHT + (rows - 1) * GAP
    }

    fun stages(page: PageCanvas, stats: StageStats, top: Float): Float {
        val bottom = top + ReportLayout.STAGES_HEIGHT
        page.box(MARGIN, top, right, bottom, radius = 16f, color = ReportPalette.CARD)
        var y = page.text(
            resources.getString(R.string.report_sleep_stages),
            x = MARGIN + PADDING,
            top = top + PADDING,
            size = 14f,
            color = ReportPalette.TEXT_PRIMARY,
            weight = BOLD
        )
        STAGES.forEach { (stage, name) ->
            y += LINE_GAP
            page.dot(
                MARGIN + PADDING + DOT_RADIUS,
                y + LINE_GAP,
                radius = DOT_RADIUS,
                color = ReportPalette.stage(stage)
            )
            page.text(resources.getString(name), x = MARGIN + PADDING + LABEL_INSET, top = y, size = 12f, color = TEXT)
            y = page.text(
                ReportText.percent(stats.percent(stage)),
                x = right - PADDING,
                top = y,
                size = 12f,
                color = TEXT,
                weight = PageCanvas.Weight.SEMIBOLD,
                align = android.graphics.Paint.Align.RIGHT
            )
        }
        return bottom
    }

    fun sleepTalking(page: PageCanvas, talking: NightReport.SleepTalking, top: Float): Float {
        val bottom = top + ReportLayout.TALKING_HEIGHT
        page.box(MARGIN, top, right, bottom, radius = 16f, color = ReportPalette.CARD)
        val line = page.text(
            resources.getString(R.string.report_sleep_talking),
            x = MARGIN + PADDING,
            top = top + PADDING,
            size = 14f,
            color = TEXT,
            weight = BOLD
        )
        val summary = resources.getQuantityString(
            R.plurals.report_sleep_talking_summary,
            talking.count,
            talking.count,
            ReportText.duration(talking.duration),
            ReportText.percent(talking.share)
        )
        page.text(summary, x = MARGIN + PADDING, top = line + 8f, size = 13f, color = ReportPalette.TEXT_SECONDARY)
        return bottom
    }

    /** The events table: its title, the column names, then one row per event. */
    fun events(page: PageCanvas, rows: List<NightReport.Row>, top: Float, continued: Boolean) {
        val title = if (continued) R.string.report_events_continued else R.string.report_events
        var y = page.text(resources.getString(title), x = MARGIN, top = top, size = 14f, color = TEXT, weight = BOLD)
        val first = MARGIN + 10f + 24f
        val column = (right - 10f - first) / COLUMNS_IN_TABLE
        HEADINGS.forEachIndexed { index, heading ->
            page.text(
                resources.getString(heading),
                x = first + index * column,
                top = y + 8f,
                size = 11f,
                color = TEXT,
                weight = PageCanvas.Weight.SEMIBOLD
            )
        }
        y += HEADINGS_HEIGHT
        page.box(MARGIN, y, right, y + 1f, radius = 0f, color = ReportPalette.DIVIDER)
        y += 1f + LINE_GAP
        rows.forEach { row ->
            page.box(MARGIN, y, right, y + ROW_HEIGHT - LINE_GAP, radius = 8f, color = ReportPalette.ROW)
            page.dot(
                MARGIN + ROW_DOT_X,
                y + ROW_DOT_Y,
                radius = DOT_RADIUS,
                color = ReportPalette.intensity(row.intensity)
            )
            listOf(
                timeFormat.format(row.start),
                resources.kind(row.kind),
                ReportText.duration(row.duration),
                resources.intensity(row.intensity)
            )
                .forEachIndexed { index, value ->
                    page.text(value, x = first + index * column, top = y + 11f, size = 12f, color = TEXT)
                }
            y += ROW_HEIGHT
        }
    }

    private companion object {
        val BOLD = PageCanvas.Weight.BOLD
        const val TEXT = ReportPalette.TEXT_PRIMARY
        const val COLUMNS = 3
        const val COLUMNS_IN_TABLE = 4
        const val GAP = 16f
        const val PADDING = 16f
        const val STAT_HEIGHT = 90f
        const val LINE_GAP = 8f
        const val DOT_RADIUS = 5f
        const val LABEL_INSET = 18f
        const val HEADINGS_HEIGHT = 30f
        const val ROW_DOT_X = 15f
        const val ROW_DOT_Y = 18f
        val STAGES = listOf(
            SleepStage.DEEP to R.string.report_stage_deep,
            SleepStage.LIGHT to R.string.report_stage_light,
            SleepStage.REM to R.string.report_stage_rem,
            SleepStage.AWAKE to R.string.report_stage_awake
        )
        val HEADINGS = listOf(
            R.string.report_column_time,
            R.string.report_column_type,
            R.string.report_column_duration,
            R.string.report_column_intensity
        )
    }
}
