package com.dardan.sleepguard

import android.content.Context
import java.io.File

/** Release builds: nights always hear the microphone. */
object MicrophoneStandIn {
    @Suppress("UNUSED_PARAMETER", "FunctionOnlyReturningConstant")
    fun file(context: Context): File? = null
}
