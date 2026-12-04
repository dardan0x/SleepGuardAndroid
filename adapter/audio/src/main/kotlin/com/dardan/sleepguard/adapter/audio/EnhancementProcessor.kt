package com.dardan.sleepguard.adapter.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import com.dardan.sleepguard.core.domain.playback.PlaybackEnhancement
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * "Enhanced audio" in the player's sink: a band-pass ([PlaybackEnhancement]) and the
 * clip's boost ([gainDb], from `PlaybackGain`) on 16-bit PCM. Off, samples pass through
 * untouched. Both settings may change while playing (read once per buffer).
 */
@UnstableApi
internal class EnhancementProcessor : BaseAudioProcessor() {
    @Volatile
    var enabled: Boolean = true

    @Volatile
    var gainDb: Float = 0f

    private var filters: List<Pair<Biquad, Biquad>> = emptyList()

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        filters = List(inputAudioFormat.channelCount) {
            Biquad.highPass(PlaybackEnhancement.HIGH_PASS_HZ, inputAudioFormat.sampleRate) to
                Biquad.lowPass(PlaybackEnhancement.LOW_PASS_HZ, inputAudioFormat.sampleRate)
        }
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val size = inputBuffer.remaining()
        if (size == 0) return
        val output = replaceOutputBuffer(size)
        val input = inputBuffer.order(ByteOrder.nativeOrder())
        if (!enabled) {
            output.put(input)
        } else {
            val gain = DB_BASE.pow(gainDb / DB_PER_DECADE).toDouble()
            var channel = 0
            while (input.hasRemaining()) {
                val (highPass, lowPass) = filters[channel]
                val filtered = lowPass.process(highPass.process(input.short.toDouble())) * gain
                output.putShort(
                    filtered.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                )
                channel = (channel + 1) % filters.size
            }
        }
        output.flip()
    }

    override fun onFlush(streamMetadata: AudioProcessor.StreamMetadata) {
        filters.forEach { (highPass, lowPass) ->
            highPass.reset()
            lowPass.reset()
        }
    }

    private companion object {
        const val DB_BASE = 10f
        const val DB_PER_DECADE = 20f
    }
}
