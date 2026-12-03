package com.dardan.sleepguard.adapter.audio

import android.content.res.AssetManager
import java.io.Closeable
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.tensorflow.lite.Interpreter

/**
 * YAMNet on LiteRT: 0.975 s of audio in, one score per AudioSet class out. One
 * inference at a time; [Listening] never overlaps two.
 */
internal class YamnetClassifier(model: ByteBuffer) : Closeable {
    private val interpreter = Interpreter(model)
    private val output = arrayOf(FloatArray(YamnetClasses.COUNT))

    init {
        val input = interpreter.getInputTensor(0).shape()
        check(input.contentEquals(intArrayOf(ClassifierWindow.YAMNET_INPUT))) {
            "Unexpected YAMNet input ${input.toList()}"
        }
    }

    fun scores(window: FloatArray): FloatArray {
        interpreter.run(window, output)
        return output[0]
    }

    override fun close() {
        interpreter.close()
    }

    companion object {
        private const val ASSET = "yamnet.tflite"

        /** The model in a direct buffer, as LiteRT wants it (assets may be compressed, so not mapped). */
        fun loadModel(assets: AssetManager): ByteBuffer {
            val bytes = assets.open(ASSET).use { it.readBytes() }
            return ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).put(bytes).apply { rewind() }
        }
    }
}
