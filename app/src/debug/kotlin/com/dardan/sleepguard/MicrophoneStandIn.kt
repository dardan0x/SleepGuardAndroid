package com.dardan.sleepguard

import android.content.Context
import java.io.File

/**
 * Debug builds only: a WAV file that, while it exists, nights hear instead of the
 * microphone, so detection can be tried on an emulator with known sound
 * (`docs/emulator-audio.md`). Release builds have none.
 */
object MicrophoneStandIn {
    fun file(context: Context): File? = File(context.filesDir, "microphone-stand-in.wav")
}
