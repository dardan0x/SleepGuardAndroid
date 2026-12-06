package com.dardan.sleepguard.adapter.persistence.files

import com.dardan.sleepguard.core.domain.briefing.LifestyleChip
import com.dardan.sleepguard.core.domain.briefing.LifestyleLog
import com.dardan.sleepguard.core.domain.port.LifestyleLogStore
import com.dardan.sleepguard.core.testing.LifestyleLogStoreContract
import java.io.File
import java.io.IOException
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The file store keeps the contract's promises, and copes with a damaged or newer file. */
@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher: a store is made outside runTest
@RunWith(RobolectricTestRunner::class)
class FileLifestyleLogStoreTest : LifestyleLogStoreContract() {
    @get:Rule
    val temporary = TemporaryFolder()

    private val folder: File by lazy { temporary.newFolder("logs") }
    private val file: File by lazy { File(folder, "lifestyle-logs.json") }

    override fun createStore(): LifestyleLogStore = FileLifestyleLogStore(file, UnconfinedTestDispatcher())

    @Test
    fun `a damaged file is no answers, and the next answer starts it again`() = runTest {
        file.writeText("not json")
        val store = createStore()
        assertEquals(emptyList(), store.logs())
        val log = LifestyleLog(Instant.ofEpochMilli(1_000), setOf(LifestyleChip.ALCOHOL))
        store.save(log)
        assertEquals(listOf(log), store.logs())
    }

    @Test
    fun `a chip this version doesn't know is skipped`() = runTest {
        file.writeText("""[{"nightMs":1000,"chips":["alcohol","meditated"]}]""")
        assertEquals(
            listOf(LifestyleLog(Instant.ofEpochMilli(1_000), setOf(LifestyleChip.ALCOHOL))),
            createStore().logs()
        )
    }

    @Test
    fun `a failed write throws and keeps the earlier answers`() = runTest {
        val store = createStore()
        val log = LifestyleLog(Instant.ofEpochMilli(1_000), setOf(LifestyleChip.ALCOHOL))
        store.save(log)
        folder.setWritable(false)
        try {
            assertFailsWith<IOException> { store.save(LifestyleLog(Instant.ofEpochMilli(2_000), emptySet())) }
        } finally {
            folder.setWritable(true)
        }
        assertEquals(listOf(log), store.logs())
    }
}
