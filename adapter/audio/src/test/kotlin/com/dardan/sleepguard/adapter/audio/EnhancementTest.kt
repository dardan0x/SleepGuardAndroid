package com.dardan.sleepguard.adapter.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.test.assertContentEquals
import kotlin.test.assertTrue
import org.junit.Test

@UnstableApi
class EnhancementTest {
    private val rate = 16_000

    private fun tone(hz: Double, amplitude: Double, frames: Int = rate) =
        DoubleArray(frames) { amplitude * sin(2 * PI * hz * it / rate) }

    /** The steady-state peak after the filter (the first half second skipped). */
    private fun peakThrough(filter: (Double) -> Double, input: DoubleArray): Double =
        input.map(filter).drop(rate / 2).maxOf { abs(it) }

    private fun bandPass(): (Double) -> Double {
        val highPass = Biquad.highPass(80f, rate)
        val lowPass = Biquad.lowPass(1500f, rate)
        return { lowPass.process(highPass.process(it)) }
    }

    @Test
    fun `the band-pass keeps snoring and drops rumble and hiss`() {
        assertTrue(peakThrough(bandPass(), tone(400.0, 1.0)) > 0.95, "400 Hz passes")
        assertTrue(peakThrough(bandPass(), tone(20.0, 1.0)) < 0.1, "20 Hz rumble is cut")
        assertTrue(peakThrough(bandPass(), tone(6000.0, 1.0)) < 0.1, "6 kHz hiss is cut")
    }

    private fun process(processor: EnhancementProcessor, samples: ShortArray): ShortArray {
        processor.configure(AudioProcessor.AudioFormat(rate, 1, C.ENCODING_PCM_16BIT))
        processor.flush(AudioProcessor.StreamMetadata.DEFAULT)
        val input = ByteBuffer.allocateDirect(samples.size * 2).order(ByteOrder.nativeOrder())
        samples.forEach(input::putShort)
        input.flip()
        processor.queueInput(input)
        val output = processor.output.order(ByteOrder.nativeOrder()).asShortBuffer()
        return ShortArray(output.remaining()).also(output::get)
    }

    @Test
    fun `off, samples pass through untouched`() {
        val samples = tone(30.0, 8000.0).map { it.roundToInt().toShort() }.toShortArray()
        val processor = EnhancementProcessor().apply { enabled = false }
        assertContentEquals(samples, process(processor, samples))
    }

    @Test
    fun `on, the boost raises a quiet clip, and loud samples are clipped, not wrapped`() {
        val quiet = tone(400.0, 4000.0).map { it.roundToInt().toShort() }.toShortArray()
        val boosted = process(EnhancementProcessor().apply { gainDb = 6.02f }, quiet)
        val peak = boosted.drop(rate / 2).maxOf { abs(it.toInt()) }
        assertTrue(peak in 7600..8400, "about twice as loud: $peak")

        val loud = tone(400.0, 30000.0).map { it.roundToInt().toShort() }.toShortArray()
        val clipped = process(EnhancementProcessor().apply { gainDb = 12f }, loud)
        assertTrue(clipped.drop(rate / 2).maxOf { it.toInt() } == Short.MAX_VALUE.toInt())
    }
}
