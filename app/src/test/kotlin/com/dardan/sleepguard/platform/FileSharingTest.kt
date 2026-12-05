package com.dardan.sleepguard.platform

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import com.dardan.sleepguard.TestApplication
import com.dardan.sleepguard.feature.nightdetail.ShareRequest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The manifest's provider serves exactly the report and clips folders, to the share sheet. */
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class FileSharingTest {
    private val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
    private val reports = File(activity.cacheDir, "reports").apply { mkdirs() }
    private val clips = File(activity.filesDir, "clips").apply { mkdirs() }
    private val sharing = FileSharing(reports, clips)

    private fun shared(): Intent? = shadowOf(activity).nextStartedActivity?.let {
        assertEquals(Intent.ACTION_CHOOSER, it.action)
        IntentCompat.getParcelableExtra(it, Intent.EXTRA_INTENT, Intent::class.java)
    }

    private fun Intent.stream(): Uri? = IntentCompat.getParcelableExtra(this, Intent.EXTRA_STREAM, Uri::class.java)

    /**
     * One test for both folders: `FileProvider` caches its roots for the process, and Robolectric
     * gives each test a new data folder, so a second test's files would be outside the cached roots.
     */
    @Test
    fun `a report goes as a PDF and a clip as audio, each readable by the receiver`() {
        File(reports, "SleepGuard-2026-12-04.pdf").writeText("%PDF-")
        File(clips, "e1.m4a").writeText("audio")

        sharing.share(activity, ShareRequest.Report("SleepGuard-2026-12-04.pdf"))
        val report = assertNotNull(shared())
        sharing.share(activity, ShareRequest.Clip("e1.m4a"))
        val clip = assertNotNull(shared())

        assertEquals(Intent.ACTION_SEND, report.action)
        assertEquals("application/pdf", report.type)
        assertEquals(
            "content://${activity.packageName}.files/reports/SleepGuard-2026-12-04.pdf",
            report.stream().toString()
        )
        assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, report.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION)
        assertEquals("audio/mp4", clip.type)
        assertEquals("content://${activity.packageName}.files/clips/e1.m4a", clip.stream().toString())
    }

    @Test
    fun `a file that is gone shares nothing`() {
        sharing.share(activity, ShareRequest.Clip("swept.m4a"))

        assertNull(shadowOf(activity).nextStartedActivity)
    }
}
