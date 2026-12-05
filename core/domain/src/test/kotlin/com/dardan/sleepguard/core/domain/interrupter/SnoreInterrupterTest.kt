package com.dardan.sleepguard.core.domain.interrupter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/** Ported from SleepCore's `SnoreInterrupterTests` (`SnoreInterrupterModeTests`, `MelodyTests`). */
class SnoreInterrupterModeTest {
    @Test
    fun `stored values read back, and an unknown one is off`() {
        assertEquals(SnoreInterrupterMode.FIFTEEN_SECONDS, SnoreInterrupterMode.fromStored("fifteenSeconds"))
        assertEquals(SnoreInterrupterMode.NEVER, SnoreInterrupterMode.fromStored("never"))
        assertEquals(SnoreInterrupterMode.NEVER, SnoreInterrupterMode.fromStored("loud"))
        assertEquals(SnoreInterrupterMode.NEVER, SnoreInterrupterMode.fromStored(null))
    }

    @Test
    fun `durations and looping`() {
        assertEquals(5.seconds, SnoreInterrupterMode.FIVE_SECONDS.playDuration)
        assertEquals(60.seconds, SnoreInterrupterMode.SIXTY_SECONDS.playDuration)
        assertNull(SnoreInterrupterMode.ALWAYS.playDuration)
        assertTrue(SnoreInterrupterMode.ALWAYS.loops)
        assertFalse(SnoreInterrupterMode.THIRTY_SECONDS.loops)
        assertFalse(SnoreInterrupterMode.NEVER.isOn)
        assertTrue(SnoreInterrupterMode.ALWAYS.isOn)
    }
}

class MelodyTest {
    @Test
    fun `the catalog is SleepGuard's`() {
        assertEquals((1..11).toList(), Melody.builtIn.map { it.id })
        assertEquals(11, Melody.builtIn.map { it.filename }.toSet().size)
        assertTrue(Melody.builtIn.none { it.isCustom })
    }

    @Test
    fun `resolve finds a built-in, then a recording, then the default`() {
        val mine = Melody(id = 100, filename = "custom_100.m4a", customName = "My Sound 1")
        assertEquals(3, Melody.resolve(3, listOf(mine)).id)
        assertEquals(mine, Melody.resolve(100, listOf(mine)))
        assertEquals(Melody.DEFAULT_ID, Melody.resolve(101, listOf(mine)).id)
        assertEquals(Melody.DEFAULT_ID, Melody.resolve(0, emptyList()).id)
    }

    @Test
    fun `custom rules`() {
        val a = Melody(id = 100, filename = CustomMelodies.filename(100), customName = "A")
        val b = Melody(id = 104, filename = CustomMelodies.filename(104), customName = "B")
        assertEquals("custom_100.m4a", a.filename)
        assertEquals(100, CustomMelodies.nextId(stored = 0, existing = emptyList()))
        assertEquals(102, CustomMelodies.nextId(stored = 102, existing = listOf(a)))
        assertEquals(105, CustomMelodies.nextId(stored = 0, existing = listOf(a, b)))
        assertEquals(3, CustomMelodies.nameNumber(existing = listOf(a, b)))
    }
}
