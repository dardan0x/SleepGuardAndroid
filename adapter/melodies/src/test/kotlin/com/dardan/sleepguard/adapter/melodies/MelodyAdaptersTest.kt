package com.dardan.sleepguard.adapter.melodies

import kotlin.test.Test
import kotlin.test.assertEquals

/** The recordings' folder is the one `:adapter:persistence`'s backup rules exclude. */
class MelodyAdaptersTest {
    @Test
    fun `recordings live in the folder the backup rules exclude`() {
        assertEquals("melodies", MelodyAdapters.RECORDINGS_FOLDER)
    }
}
