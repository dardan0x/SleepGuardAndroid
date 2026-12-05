package com.dardan.sleepguard.adapter.report

import android.content.Context
import com.dardan.sleepguard.core.domain.port.NightReportWriter
import java.io.File
import java.time.ZoneId
import kotlinx.coroutines.CoroutineDispatcher

/**
 * The night report adapter's public surface: [writer] draws a night's PDF report into
 * [reportsDirectory], in the app's cache (never backed up), where the app shares it from.
 */
public class ReportAdapters(context: Context, ioDispatcher: CoroutineDispatcher) {
    private val appContext = context.applicationContext

    public val reportsDirectory: File = File(appContext.cacheDir, REPORTS_FOLDER)

    public val writer: NightReportWriter by lazy {
        val appName = appContext.applicationInfo.loadLabel(appContext.packageManager).toString()
        PdfNightReportWriter(
            folder = reportsDirectory,
            painter = {
                val zone = ZoneId.systemDefault()
                ReportPainter(appContext.resources, appName, zone, appContext.resources.configuration.locales[0])
            },
            appName = appName,
            zone = ZoneId::systemDefault,
            ioDispatcher = ioDispatcher
        )
    }

    internal companion object {
        const val REPORTS_FOLDER = "reports"
    }
}
