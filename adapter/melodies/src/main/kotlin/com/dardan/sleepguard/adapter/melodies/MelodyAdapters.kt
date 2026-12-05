package com.dardan.sleepguard.adapter.melodies

import android.content.Context
import com.dardan.sleepguard.core.domain.port.MelodyPlayer
import kotlinx.coroutines.CoroutineDispatcher

/**
 * This module's whole public surface: Snore Interrupter players over the built-in melodies,
 * which ship in this module's assets (only the brands that link it carry the files). The
 * player runs on [mainDispatcher], Media3's thread. Every implementation type stays internal.
 */
public class MelodyAdapters(context: Context, private val mainDispatcher: CoroutineDispatcher) {
    private val appContext = context.applicationContext

    /** A player for one night or one picker; released by its owner. */
    public fun newPlayer(): MelodyPlayer = Media3MelodyPlayer(appContext, mainDispatcher)
}
