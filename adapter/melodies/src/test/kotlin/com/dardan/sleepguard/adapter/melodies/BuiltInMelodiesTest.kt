package com.dardan.sleepguard.adapter.melodies

import com.dardan.sleepguard.core.domain.interrupter.Melody
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** Every built-in melody has its file in this module's assets, and nothing else is there. */
class BuiltInMelodiesTest {
    @Test
    fun `each built-in melody ships as an mp3, and only they do`() {
        val folder = File("src/main/assets/${Media3MelodyPlayer.FOLDER}")
        assertEquals(
            Melody.builtIn.map { "${it.filename}.mp3" }.sorted(),
            folder.list().orEmpty().sorted()
        )
    }
}
