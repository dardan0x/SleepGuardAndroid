package com.dardan.sleepguard.adapter.audio

import java.io.File
import java.util.zip.ZipFile
import kotlin.test.assertEquals
import org.junit.Test

/** The classes the adapter relies on are where the committed model says they are. */
class YamnetClassesTest {
    /** The model's own label list, from its metadata (the `.tflite` is also a zip). */
    private val labels: List<String> by lazy {
        ZipFile(File("src/main/assets/yamnet.tflite")).use { zip ->
            zip.getInputStream(zip.getEntry("yamnet_label_list.txt")).bufferedReader().readLines()
        }
    }

    @Test
    fun `the model has one label per class`() {
        assertEquals(YamnetClasses.COUNT, labels.size)
    }

    @Test
    fun `every snore and speech class names the model's class at its index`() {
        for ((index, name) in YamnetClasses.snore + YamnetClasses.speech) {
            assertEquals(
                name,
                labels[index],
                "class $index"
            )
        }
    }

    @Test
    fun `the confidences are the highest score in each group`() {
        val scores = FloatArray(YamnetClasses.COUNT).apply {
            this[38] = 0.7f // Snoring
            this[0] = 0.2f // Speech
            this[23] = 0.4f // Sigh
            this[5] = 0.9f // Speech synthesizer: not a sleeper
        }
        assertEquals(YamnetClasses.Confidences(snore = 0.7f, speech = 0.4f), YamnetClasses.confidences(scores))
    }
}
