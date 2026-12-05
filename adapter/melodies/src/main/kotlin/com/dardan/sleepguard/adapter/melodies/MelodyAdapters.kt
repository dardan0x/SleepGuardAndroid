package com.dardan.sleepguard.adapter.melodies

import android.content.Context
import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher

/**
 * This module's whole public surface: the Snore Interrupter's sounds. The built-in melodies
 * ship in this module's assets (only the brands that link it carry the files); one's own
 * recordings are app-private files in [RECORDINGS_FOLDER]. Players run on [mainDispatcher],
 * Media3's thread; recording and files on [ioDispatcher]. Every implementation type stays internal.
 */
public class MelodyAdapters(
    context: Context,
    private val mainDispatcher: CoroutineDispatcher,
    private val ioDispatcher: CoroutineDispatcher
) {
    private val appContext = context.applicationContext
    private val recordingsFolder = File(appContext.filesDir, RECORDINGS_FOLDER)

    /** One per process: the recordings' list is kept in memory. */
    public val sounds: InterrupterSounds = InterrupterSounds(
        newPlayer = { Media3MelodyPlayer(appContext, recordingsFolder, mainDispatcher) },
        newRecorder = { AudioRecordMelodyRecorder(appContext, recordingsFolder, ioDispatcher) },
        recordings = FileCustomMelodyStore(recordingsFolder, ioDispatcher)
    )

    public companion object {
        /** Under `filesDir`; excluded from backup with the clips (`:adapter:persistence`'s rules). */
        public const val RECORDINGS_FOLDER: String = "melodies"
    }
}
