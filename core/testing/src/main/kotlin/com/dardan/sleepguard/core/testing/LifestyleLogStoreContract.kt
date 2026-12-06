package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.briefing.LifestyleChip
import com.dardan.sleepguard.core.domain.briefing.LifestyleLog
import com.dardan.sleepguard.core.domain.port.LifestyleLogStore
import java.time.Instant
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * What every [LifestyleLogStore] promises (SleepFiles' `aNewAnswerForANightReplacesTheOldOne`).
 * The fake and the file adapter each extend this class.
 */
public abstract class LifestyleLogStoreContract {
    protected abstract fun createStore(): LifestyleLogStore

    private val night = Instant.ofEpochSecond(978_307_200L + 800_000_000L)
    private val other = night.plusSeconds(86_400)

    @Test
    public fun `nothing stored is no answers`(): Unit = runTest {
        assertEquals(emptyList(), createStore().logs())
    }

    @Test
    public fun `a new answer for a night replaces the old one`(): Unit = runTest {
        val store = createStore()
        store.save(LifestyleLog(night, setOf(LifestyleChip.ALCOHOL)))
        store.save(LifestyleLog(other, setOf(LifestyleChip.EXERCISED)))
        store.save(LifestyleLog(night, setOf(LifestyleChip.LATE_MEAL)))
        assertEquals(
            listOf(
                LifestyleLog(other, setOf(LifestyleChip.EXERCISED)),
                LifestyleLog(night, setOf(LifestyleChip.LATE_MEAL))
            ),
            store.logs()
        )
    }

    @Test
    public fun `every chip and an empty answer load back equal`(): Unit = runTest {
        val store = createStore()
        store.save(LifestyleLog(night, LifestyleChip.entries.toSet()))
        store.save(LifestyleLog(other, emptySet()))
        assertEquals(
            listOf(LifestyleLog(night, LifestyleChip.entries.toSet()), LifestyleLog(other, emptySet())),
            store.logs()
        )
    }
}
