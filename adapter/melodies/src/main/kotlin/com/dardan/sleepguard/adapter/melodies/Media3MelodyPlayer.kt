package com.dardan.sleepguard.adapter.melodies

import android.content.Context
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.port.MelodyPlaybackException
import com.dardan.sleepguard.core.domain.port.MelodyPlayer
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * A melody over Media3's ExoPlayer, built on first use and driven on [main] (its thread). As
 * media, at the media volume: it plays with the screen off, from the recording service. Audio
 * focus is ExoPlayer's: another app or a call taking it away ends the melody, as its file
 * running out does (a loop never runs out).
 */
internal class Media3MelodyPlayer(
    private val context: Context,
    /** Where one's own recordings (and a take) are. */
    private val recordings: File,
    private val main: CoroutineDispatcher
) : MelodyPlayer {
    private var player: ExoPlayer? = null

    @Volatile
    private var ended = CompletableDeferred(Unit)

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) ended.complete(Unit)
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            val takenAway = reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS ||
                reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY
            if (!playWhenReady && takenAway) ended.complete(Unit)
        }

        override fun onPlayerError(error: PlaybackException) {
            ended.complete(Unit)
        }
    }

    override suspend fun start(melody: Melody, loops: Boolean): Unit = withContext(main) {
        val uri = uri(melody)
        val player = player ?: build().also { player = it }
        ended.complete(Unit)
        ended = CompletableDeferred()
        player.repeatMode = if (loops) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        awaitReady(player)
        player.playWhenReady = true
    }

    override suspend fun awaitEnd() {
        ended.await()
    }

    override suspend fun stop(): Unit = withContext(main) {
        player?.stop()
        ended.complete(Unit)
    }

    override suspend fun release(): Unit = withContext(main) {
        player?.release()
        player = null
        ended.complete(Unit)
    }

    private fun build(): ExoPlayer = ExoPlayer.Builder(context)
        .setAudioAttributes(
            AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_SONIFICATION).build(),
            true
        )
        .setHandleAudioBecomingNoisy(true)
        .build()
        .also { it.addListener(listener) }

    /** A built-in's file in this module's assets, or a recording's in [recordings]. */
    private fun uri(melody: Melody): Uri {
        if (!melody.isCustom) return Uri.parse("asset:///$FOLDER/${melody.filename}.mp3")
        val file = File(recordings, melody.filename)
        if (!file.exists()) throw MelodyPlaybackException("The recording is gone")
        return Uri.fromFile(file)
    }

    private suspend fun awaitReady(player: ExoPlayer) = suspendCancellableCoroutine { continuation ->
        val waiting = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY && continuation.isActive) {
                    player.removeListener(this)
                    continuation.resume(Unit)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                player.removeListener(this)
                if (continuation.isActive) {
                    continuation.resumeWithException(MelodyPlaybackException("Can't play", error))
                }
            }
        }
        if (player.playbackState == Player.STATE_READY) return@suspendCancellableCoroutine continuation.resume(Unit)
        player.addListener(waiting)
        // Cancelled on the main dispatcher, where the player lives.
        continuation.invokeOnCancellation { player.removeListener(waiting) }
    }

    companion object {
        /** Where the built-in melodies are in the assets. */
        const val FOLDER = "melodies"
    }
}
