package com.dardan.sleepguard.adapter.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.PlayerMessage
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import com.dardan.sleepguard.core.domain.playback.PlaybackGain
import com.dardan.sleepguard.core.domain.port.ClipPlaybackException
import com.dardan.sleepguard.core.domain.port.ClipPlayer
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * One clip at a time over Media3's ExoPlayer, with [EnhancementProcessor] in its audio
 * sink. A segment ends with a message at its end position. Audio focus is ExoPlayer's:
 * a lasting loss (another app plays) or headphones unplugged pause it and report an
 * interruption; a short loss (a notification, a call ringing) only ducks or holds it,
 * and it resumes by itself. Main thread only.
 */
@UnstableApi
internal class Media3ClipPlayer(
    context: Context,
    private val clipsDirectory: File,
    private val ioDispatcher: CoroutineDispatcher
) : ClipPlayer {
    private val enhancement = EnhancementProcessor()
    private val player: ExoPlayer = ExoPlayer.Builder(context, EnhancedRenderers(context, enhancement))
        .setAudioAttributes(
            AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_SPEECH).build(),
            true
        )
        .setHandleAudioBecomingNoisy(true)
        .setLooper(Looper.getMainLooper())
        .build()
    private var segmentEnd: PlayerMessage? = null
    private var finish: (() -> Unit)? = null
    private var boostDb = 0f

    override var onInterruption: (() -> Unit)? = null

    override var isEnhanced: Boolean = true
        set(value) {
            field = value
            enhancement.enabled = value
            enhancement.gainDb = if (value) boostDb else 0f
        }

    override val position: Duration get() = player.currentPosition.milliseconds

    init {
        player.addListener(object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                val takenAway = reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS ||
                    reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY
                if (!playWhenReady && takenAway && finish != null) {
                    endSegment()
                    onInterruption?.invoke()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) segmentFinished()
            }
        })
    }

    override suspend fun load(fileName: String): Duration {
        endSegment()
        val file = File(clipsDirectory, fileName)
        if (!file.exists()) throw ClipPlaybackException("No clip $fileName")
        val peak = withContext(ioDispatcher) { peak(file) }
        boostDb = peak?.let(PlaybackGain::boostDb) ?: 0f
        isEnhanced = isEnhanced
        player.setMediaItem(MediaItem.fromUri(file.toURI().toString()))
        player.prepare()
        awaitReady()
        return player.duration.milliseconds
    }

    override fun play(offset: Duration, length: Duration, onFinish: () -> Unit) {
        endSegment()
        if (length <= Duration.ZERO) return onFinish()
        finish = onFinish
        player.seekTo(offset.inWholeMilliseconds)
        segmentEnd = player.createMessage { _, _ -> segmentFinished() }
            .setLooper(Looper.getMainLooper())
            .setPosition((offset + length).inWholeMilliseconds)
            .setDeleteAfterDelivery(true)
            .send()
        player.playWhenReady = true
    }

    override fun pause() {
        endSegment()
    }

    override fun release() {
        endSegment()
        onInterruption = null
        player.release()
    }

    /** Heard to its end: pause there, then tell the owner, once. */
    private fun segmentFinished() {
        val done = finish ?: return
        endSegment()
        done()
    }

    private fun endSegment() {
        finish = null
        segmentEnd?.cancel()
        segmentEnd = null
        player.playWhenReady = false
    }

    private suspend fun awaitReady() = suspendCancellableCoroutine { continuation ->
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY && continuation.isActive) {
                    player.removeListener(this)
                    continuation.resume(Unit)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                player.removeListener(this)
                if (continuation.isActive) continuation.resumeWithException(ClipPlaybackException("Can't play", error))
            }
        }
        if (player.playbackState == Player.STATE_READY) return@suspendCancellableCoroutine continuation.resume(Unit)
        player.addListener(listener)
        continuation.invokeOnCancellation { Handler(Looper.getMainLooper()).post { player.removeListener(listener) } }
    }

    /** The loudest sample, 0..1; `null` when the clip can't be read. */
    private fun peak(file: File): Float? {
        var loudest = 0f
        val rate = ClipDecoder.decode(file) { _, samples, count ->
            for (i in 0 until count) loudest = maxOf(loudest, kotlin.math.abs(samples[i]))
            true
        }
        return rate?.let { loudest }
    }

    /** ExoPlayer's renderers with the enhancement in the audio sink. */
    private class EnhancedRenderers(context: Context, private val enhancement: EnhancementProcessor) :
        DefaultRenderersFactory(context) {
        override fun buildAudioSink(
            context: Context,
            enableFloatOutput: Boolean,
            enableAudioOutputPlaybackParameters: Boolean
        ): AudioSink = DefaultAudioSink.Builder(context)
            .setAudioProcessors(arrayOf(enhancement))
            .setEnableAudioOutputPlaybackParameters(enableAudioOutputPlaybackParameters)
            .build()
    }
}
