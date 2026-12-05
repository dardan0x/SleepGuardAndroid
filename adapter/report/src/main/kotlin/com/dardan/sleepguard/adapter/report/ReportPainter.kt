package com.dardan.sleepguard.adapter.report

import android.content.res.Resources
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import com.dardan.sleepguard.adapter.report.ReportLayout.HEADER_HEIGHT
import com.dardan.sleepguard.adapter.report.ReportLayout.HEIGHT
import com.dardan.sleepguard.adapter.report.ReportLayout.MARGIN
import com.dardan.sleepguard.adapter.report.ReportLayout.SCORE_CARD_HEIGHT
import com.dardan.sleepguard.adapter.report.ReportLayout.SECTION_SPACING
import com.dardan.sleepguard.adapter.report.ReportLayout.WIDTH
import com.dardan.sleepguard.core.domain.report.NightReport
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * One page of a night's report (SleepGuard's report), as [ReportLayout.pages] plans it: the
 * summary (header, score card, stats, stages), sleep talking, then events. Every page ends with
 * the footer.
 */
internal class ReportPainter(
    private val resources: Resources,
    private val appName: String,
    zone: ZoneId,
    locale: Locale
) {
    private val sections = ReportSections(resources, zone, locale)
    private val dateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale).withZone(zone)

    fun draw(canvas: PageCanvas, report: NightReport, page: ReportLayout.Page) {
        canvas.box(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), radius = 0f, color = ReportPalette.WHITE)
        var top = MARGIN
        if (page.summary) {
            header(canvas, report)
            top = HEADER_HEIGHT + SECTION_SPACING
            scoreCard(canvas, report, top)
            top += SCORE_CARD_HEIGHT + SECTION_SPACING
            top = sections.stats(canvas, report, top) + SECTION_SPACING
            report.stages?.let { top = sections.stages(canvas, it, top) + SECTION_SPACING }
        }
        if (page.sleepTalking) {
            report.sleepTalking?.let { top = sections.sleepTalking(canvas, it, top) + SECTION_SPACING }
        }
        if (page.rows.isNotEmpty()) sections.events(canvas, page.rows, top, page.continued)
        canvas.text(
            resources.getString(R.string.report_footer, appName),
            x = WIDTH / 2f,
            top = HEIGHT - MARGIN,
            size = 10f,
            color = ReportPalette.TEXT_SECONDARY,
            align = Paint.Align.CENTER
        )
    }

    private fun header(page: PageCanvas, report: NightReport) {
        val gradient = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                WIDTH.toFloat(),
                HEADER_HEIGHT,
                intArrayOf(ReportPalette.GRADIENT_TOP, ReportPalette.GRADIENT_MIDDLE, ReportPalette.GRADIENT_BOTTOM),
                null,
                Shader.TileMode.CLAMP
            )
        }
        page.canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEADER_HEIGHT, gradient)
        val title = resources.getString(R.string.report_title, appName)
        val bottom = page.text(title, x = MARGIN, top = 38f, size = 32f, color = ReportPalette.WHITE, weight = BOLD)
        page.text(
            dateFormat.format(report.start),
            x = MARGIN,
            top = bottom + 10f,
            size = 14f,
            color = ReportPalette.HEADER_SUBTITLE
        )
        val haloX = WIDTH - HALO_INSET
        page.dot(haloX, HEADER_HEIGHT / 2, radius = 40f, color = ReportPalette.HEADER_HALO)
        page.dot(haloX, HEADER_HEIGHT / 2, radius = 24f, color = ReportPalette.HEADER_HALO_INNER)
    }

    private fun scoreCard(page: PageCanvas, report: NightReport, top: Float) {
        val right = WIDTH - MARGIN
        page.box(MARGIN, top, right, top + SCORE_CARD_HEIGHT, radius = 20f, color = ReportPalette.CARD)
        val color = ReportPalette.score(report.rating)
        val centerX = MARGIN + CARD_PADDING + RING_RADIUS
        val centerY = top + SCORE_CARD_HEIGHT / 2
        page.ring(centerX, centerY, radius = RING_RADIUS - 3f, width = 6f, color = color)
        page.text(
            "${report.score}",
            x = centerX,
            top = centerY - 21f,
            size = 36f,
            color = color,
            weight = BOLD,
            align = Paint.Align.CENTER
        )
        val x = centerX + RING_RADIUS + 32f
        var y = top + 24f
        y = page.text(
            resources.getString(R.string.report_score_label),
            x = x,
            top = y,
            size = 12f,
            color = ReportPalette.TEXT_SECONDARY,
            weight = PageCanvas.Weight.SEMIBOLD
        ) + LINE_GAP
        y =
            page.text(
                resources.rating(report.rating),
                x = x,
                top = y,
                size = 24f,
                color = ReportPalette.TEXT_PRIMARY,
                weight = BOLD
            )
        val divider = y + LINE_GAP
        page.box(x, divider, right - CARD_PADDING, divider + 1f, radius = 0f, color = ReportPalette.DIVIDER)
        val basis = if (report.stages == null) R.string.report_based_on else R.string.report_based_on_stages
        page.text(
            resources.getString(basis),
            x = x,
            top = divider + 1f + LINE_GAP,
            size = 12f,
            color = ReportPalette.TEXT_SECONDARY
        )
    }

    private companion object {
        val BOLD = PageCanvas.Weight.BOLD
        const val CARD_PADDING = 16f
        const val RING_RADIUS = 44f
        const val HALO_INSET = 60f
        const val LINE_GAP = 8f
    }
}
