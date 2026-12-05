package com.dardan.sleepguard.adapter.melodies

import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import com.dardan.sleepguard.core.domain.port.CustomMelodyStore
import com.dardan.sleepguard.core.testing.CustomMelodyStoreContract
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The file store keeps the contract's promises, with the recordings' files beside their list. */
@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher: a store is made outside runTest
@RunWith(RobolectricTestRunner::class)
class FileCustomMelodyStoreTest : CustomMelodyStoreContract() {
    @get:Rule
    val temporary = TemporaryFolder()

    private val folder: File by lazy { File(temporary.root, "melodies") }

    override fun createStore(): CustomMelodyStore = FileCustomMelodyStore(folder, UnconfinedTestDispatcher())

    override fun reopen(store: CustomMelodyStore): CustomMelodyStore = createStore()

    override fun newTake(): MelodyTake {
        folder.mkdirs()
        File(folder, AudioRecordMelodyRecorder.TAKE).writeBytes(byteArrayOf(1, 2, 3))
        return MelodyTake(AudioRecordMelodyRecorder.TAKE)
    }

    @Test
    fun `keeping moves the take's file under the recording's name, and deleting removes it`() = runTest {
        val store = createStore()
        val mine = store.keep(newTake(), "Mine")
        assertFalse(File(folder, AudioRecordMelodyRecorder.TAKE).exists())
        assertEquals(listOf<Byte>(1, 2, 3), File(folder, mine.filename).readBytes().toList())

        store.delete(mine)
        assertFalse(File(folder, mine.filename).exists())
    }

    @Test
    fun `a list that can't be read is no recordings, and recording starts again`() = runTest {
        folder.mkdirs()
        File(folder, MelodyIndex.FILE).writeText("{not json")
        val store = createStore()
        assertTrue(store.observe().first().isEmpty())
        assertEquals("custom_100.m4a", store.keep(newTake(), "Again").filename)
    }
}
