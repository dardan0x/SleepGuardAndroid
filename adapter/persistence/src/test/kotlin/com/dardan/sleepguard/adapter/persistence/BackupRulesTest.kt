package com.dardan.sleepguard.adapter.persistence

import android.content.Context
import android.content.res.XmlResourceParser
import androidx.test.core.app.ApplicationProvider
import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Clips and one's own interrupter recordings never leave the phone in a backup or a device
 * transfer, and the rules name the folder the clip store actually writes to
 * (security-and-privacy.md). The recordings' folder is `:adapter:melodies`' `RECORDINGS_FOLDER`,
 * which this module can't see: `MelodyAdaptersTest` checks the name from that side.
 */
@RunWith(RobolectricTestRunner::class)
class BackupRulesTest {
    private val clipsExclusion = Exclusion(domain = "file", path = "${PersistenceAdapters.CLIPS_FOLDER}/")
    private val recordingsExclusion = Exclusion(domain = "file", path = "melodies/")
    private val excludedFolders = listOf(clipsExclusion, recordingsExclusion)

    @Test
    fun `Android 12 and later exclude clips and recordings from cloud backup and device transfer`() {
        val excluded = exclusions(R.xml.data_extraction_rules)

        assertEquals(excludedFolders, excluded["cloud-backup"])
        assertEquals(excludedFolders, excluded["device-transfer"])
    }

    @Test
    fun `Android 11 excludes clips and recordings from backup`() {
        assertEquals(excludedFolders, exclusions(R.xml.backup_rules)["full-backup-content"])
    }

    private data class Exclusion(val domain: String?, val path: String?)

    /** Each section's `<exclude>` elements, keyed by the section's tag. */
    private fun exclusions(xml: Int): Map<String, List<Exclusion>> {
        val parser = ApplicationProvider.getApplicationContext<Context>().resources.getXml(xml)
        val found = mutableMapOf<String, MutableList<Exclusion>>()
        val sections = ArrayDeque<String>()
        while (parser.next() != XmlResourceParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlResourceParser.START_TAG if parser.name == "exclude" ->
                    found.getOrPut(sections.last()) { mutableListOf() } += Exclusion(
                        domain = parser.getAttributeValue(null, "domain"),
                        path = parser.getAttributeValue(null, "path")
                    )

                XmlResourceParser.START_TAG -> sections.addLast(parser.name)

                XmlResourceParser.END_TAG if parser.name != "exclude" -> sections.removeLast()
            }
        }
        return found
    }
}
