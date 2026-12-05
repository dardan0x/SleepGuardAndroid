package com.dardan.sleepguard.adapter.audio

import kotlin.test.assertContentEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Test

class ClassifierWindowTest {
    private fun ramp(from: Int, count: Int) = FloatArray(count) { (from + it).toFloat() }

    @Test
    fun `nothing until the window has filled once`() {
        val window = ClassifierWindow(size = 10, hop = 4)
        assertNull(window.add(ramp(0, 9), 9))
        assertNotNull(window.add(ramp(9, 1), 1))
    }

    @Test
    fun `then one window every hop, the latest samples oldest first`() {
        val window = ClassifierWindow(size = 10, hop = 4)
        window.add(ramp(0, 10), 10)
        assertNull(window.add(ramp(10, 3), 3))
        assertContentEquals(ramp(4, 10), window.add(ramp(13, 1), 1))
        assertNull(window.add(ramp(14, 3), 3))
        assertContentEquals(ramp(8, 10), window.add(ramp(17, 1), 1))
    }

    @Test
    fun `only the counted samples of a buffer are used`() {
        val window = ClassifierWindow(size = 4, hop = 4)
        val buffer = floatArrayOf(1f, 2f, 3f, 4f, 99f, 99f)
        assertContentEquals(floatArrayOf(1f, 2f, 3f, 4f), window.add(buffer, 4))
    }

    @Test
    fun `cleared, it waits to fill again with only what came after`() {
        val window = ClassifierWindow(size = 4, hop = 4)
        window.add(floatArrayOf(1f, 2f, 3f), 3)
        window.clear()
        assertNull(window.add(floatArrayOf(5f, 6f, 7f), 3))
        assertContentEquals(floatArrayOf(5f, 6f, 7f, 8f), window.add(floatArrayOf(8f), 1))
    }

    @Test
    fun `half a second of 16 kHz audio between windows of 0_975 s`() {
        val window = ClassifierWindow()
        val buffer = FloatArray(AudioFormat16k.BUFFER_FRAMES)
        val due = (1..200).count { window.add(buffer, buffer.size) != null } // 6.4 s
        // The first at 0.975 s, then every 0.5 s: 1 + floor((6.4 − 0.975) / 0.5), give or take a buffer.
        assert(due in 11..12) { "$due" }
    }
}
