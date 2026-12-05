package com.dardan.sleepguard.core.testing

import app.cash.turbine.test
import com.dardan.sleepguard.core.domain.interrupter.CustomMelodies
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import com.dardan.sleepguard.core.domain.port.CustomMelodyStore
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * What every [CustomMelodyStore] promises (SleepGuardShared's `MelodyFilesTests`, as far as
 * they hold for any store). The fake and the file adapter each extend this class.
 */
public abstract class CustomMelodyStoreContract {
    protected abstract fun createStore(): CustomMelodyStore

    /** The same recordings, opened again (the app relaunched). */
    protected abstract fun reopen(store: CustomMelodyStore): CustomMelodyStore

    /** A take, as the recorder leaves one. */
    protected abstract fun newTake(): MelodyTake

    @Test
    public fun `nothing kept is no recordings`(): Unit = runTest {
        assertEquals(emptyList(), createStore().observe().first())
    }

    @Test
    public fun `a kept take is a recording that survives a relaunch`(): Unit = runTest {
        val store = createStore()
        val first = store.keep(newTake(), "My Sound 1")
        val second = store.keep(newTake(), "My Sound 2")
        assertEquals(FIRST, first.id)
        assertEquals(FIRST + 1, second.id)
        assertEquals("custom_100.m4a", first.filename)
        assertEquals("My Sound 1", first.customName)
        assertEquals(listOf(first, second), reopen(store).observe().first())
    }

    @Test
    public fun `deleting removes it and never reuses its id`(): Unit = runTest {
        val store = createStore()
        val first = store.keep(newTake(), "A")
        store.delete(first)
        assertTrue(store.observe().first().isEmpty())
        assertEquals(FIRST + 1, store.keep(newTake(), "B").id)
    }

    @Test
    public fun `deleting a built-in changes nothing`(): Unit = runTest {
        val store = createStore()
        val mine = store.keep(newTake(), "A")
        store.delete(Melody.builtIn.first())
        assertEquals(listOf(mine), store.observe().first())
    }

    @Test
    public fun `observers see each change`(): Unit = runTest {
        val store = createStore()
        store.observe().test {
            assertEquals(emptyList(), awaitItem())
            val mine = store.keep(newTake(), "A")
            assertEquals(listOf(mine), awaitItem())
            store.delete(mine)
            assertEquals(emptyList(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private companion object {
        /** A recording's first id: 100. */
        const val FIRST = CustomMelodies.FIRST_ID
    }
}
