package com.dardan.sleepguard.adapter.report

import android.graphics.pdf.PdfDocument
import com.dardan.sleepguard.core.domain.port.NightReportWriter
import com.dardan.sleepguard.core.domain.report.NightReport
import java.io.File
import java.io.IOException
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Draws the report's pages into a PDF (US Letter) in [folder], as "<app name>-<date>.pdf". The
 * folder holds only the latest report: it is written to be shared, then has no further use.
 */
internal class PdfNightReportWriter(
    private val folder: File,
    private val painter: () -> ReportPainter,
    private val appName: String,
    private val zone: () -> ZoneId,
    private val ioDispatcher: CoroutineDispatcher
) : NightReportWriter {
    override suspend fun write(report: NightReport): String = withContext(ioDispatcher) {
        val name = fileName(report)
        clearFolder()
        val document = PdfDocument()
        try {
            draw(document, report)
            File(folder, name).outputStream().use { document.writeTo(it) }
        } finally {
            document.close()
        }
        name
    }

    /** "<app name>-<night's date>.pdf". */
    internal fun fileName(report: NightReport): String =
        "$appName-${FILE_DATE.withZone(zone()).format(report.start)}.pdf"

    /** Makes the folder, empty: it only ever holds the report being shared. */
    internal fun clearFolder() {
        if (!folder.isDirectory && !folder.mkdirs()) throw IOException("Can't make the reports folder")
        folder.listFiles()?.forEach { it.delete() }
    }

    private fun draw(document: PdfDocument, report: NightReport) {
        val painter = painter()
        ReportLayout.pages(report).forEachIndexed { index, plan ->
            val info = PdfDocument.PageInfo.Builder(ReportLayout.WIDTH, ReportLayout.HEIGHT, index + 1).create()
            val page = document.startPage(info)
            painter.draw(PageCanvas(page.canvas), report, plan)
            document.finishPage(page)
        }
    }

    private companion object {
        val FILE_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    }
}
