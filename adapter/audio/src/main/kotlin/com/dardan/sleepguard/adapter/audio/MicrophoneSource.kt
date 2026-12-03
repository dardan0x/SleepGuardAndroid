package com.dardan.sleepguard.adapter.audio

import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioRecordingConfiguration
import com.dardan.sleepguard.core.domain.recording.AudioCaptureException

/**
 * The microphone. A call silences it rather than stopping it (Android's concurrent-capture
 * policy); the system reports that through [AudioManager.AudioRecordingCallback].
 */
internal class MicrophoneSource(private val record: AudioRecord, private val audioManager: AudioManager) : PcmSource {
    private var callback: AudioManager.AudioRecordingCallback? = null

    override fun start(onSilenced: (Boolean) -> Unit) {
        record.startRecording()
        if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
            record.release()
            throw AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
        }
        val watching = object : AudioManager.AudioRecordingCallback() {
            override fun onRecordingConfigChanged(configs: List<AudioRecordingConfiguration>) {
                configs.firstOrNull { it.clientAudioSessionId == record.audioSessionId }
                    ?.let { onSilenced(it.isClientSilenced) }
            }
        }
        audioManager.registerAudioRecordingCallback(watching, null)
        callback = watching
    }

    override fun read(into: ShortArray, count: Int): Int = record.read(into, 0, count)

    override fun stop() {
        callback?.let(audioManager::unregisterAudioRecordingCallback)
        callback = null
        record.stop()
    }

    override fun release() {
        record.release()
    }
}
