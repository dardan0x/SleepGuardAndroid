package com.dardan.sleepguard.adapter.report

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.report.NightReport
import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The writer's naming and folder, and every page drawn. Robolectric can't open a `PdfDocument`,
 * so the PDF file itself is checked on the emulator (tracker).
 */
@RunWith(RobolectricTestRunner::class)
class PdfNightReportWriterTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val start = Instant.parse("2026-12-04T22:00:00Z")
    private val folder by lazy { File(temporary.root, "reports") }
    private val painter = { ReportPainter(context.resources, "SleepGuard", ZoneOffset.UTC, Locale.US) }
    private val writer by lazy {
        PdfNightReportWriter(folder, painter, "SleepGuard", { ZoneOffset.UTC }, Dispatchers.Unconfined)
    }

    private val night = Night(
        start = start,
        end = start.plus(8.hours.toJavaDuration()),
        events = (0 until 40).map {
            NightEvent(
                start = start.plus(it.minutes.toJavaDuration()),
                duration = 30.seconds,
                category = if (it % 5 == 0) SoundCategory.SLEEP_TALKING else SoundCategory.SNORING,
                intensity = SnoreIntensity.LOUD
            )
        },
        sleepStages = listOf(SleepStageSegment(SleepStage.DEEP, Duration.ZERO, 90.minutes))
    )

    @Test
    fun `a report is named for the app and the night's date`() {
        assertEquals("SleepGuard-2026-12-04.pdf", writer.fileName(NightReport.of(night)))
    }

    @Test
    fun `the folder keeps only the report being written`() {
        File(folder.apply { mkdirs() }, "SleepGuard-2026-11-01.pdf").writeText("old")
        writer.clearFolder()
        assertEquals(emptyList(), folder.list()?.toList())
    }

    @Test
    fun `every page of a long night draws, the first with each section`() {
        val report = NightReport.of(night)
        val pages = ReportLayout.pages(report)
        assertEquals(5, pages.size)
        pages.forEach { page ->
            val bitmap = Bitmap.createBitmap(ReportLayout.WIDTH, ReportLayout.HEIGHT, Bitmap.Config.ARGB_8888)
            painter().draw(PageCanvas(Canvas(bitmap)), report, page)
        }
    }
}
