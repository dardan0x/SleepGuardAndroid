package com.dardan.sleepguard.feature.recording

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.interrupter.CustomMelodies
import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import kotlin.time.Duration
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Recording one's own Snore Interrupter sound (SleepGuard's `CustomMelodyRecorder`): record up
 * to SleepCore's limit, stop, play it back, then keep it ("My Sound N") or record again. One per
 * prestart; [onClosed] deletes a take not kept. A take left when the screen goes away is replaced
 * by the next one.
 */
public class RecordMelodyViewModel(private val sounds: InterrupterSounds) : ViewModel() {
    private val recorder = sounds.newRecorder()
    private val playback = MelodyPreview(sounds.newPlayer, viewModelScope)
    private val state = MutableStateFlow(RecordMelodyUiState())
    public val uiState: StateFlow<RecordMelodyUiState> = state.asStateFlow()

    private var recording: Job? = null
    private var take: MelodyTake? = null

    init {
        viewModelScope.launch {
            // Unreadable, the name counts from 1.
            suspendRunCatching {
                sounds.recordings.observe().collect { kept ->
                    state.update { it.copy(nameNumber = CustomMelodies.nameNumber(kept)) }
                }
            }
        }
    }

    /** Whether the system lets the app use the microphone. */
    public fun onMicrophoneChecked(granted: Boolean) {
        state.update { it.copy(canRecord = granted) }
    }

    /** Record, or Stop while recording. */
    public fun onRecordToggle() {
        if (state.value.phase == RecordPhase.RECORDING) stop() else record()
    }

    private fun record() {
        if (!state.value.canRecord) return
        playback.stop()
        take = null
        state.update { it.copy(phase = RecordPhase.RECORDING, length = Duration.ZERO, problem = null) }
        recording = viewModelScope.launch {
            suspendRunCatching { recorder.record().collect { length -> state.update { it.copy(length = length) } } }
                // The limit stopped it.
                .onSuccess { recorded() }
                .onFailure { state.update { it.copy(phase = RecordPhase.IDLE, problem = RecordProblem.NOT_RECORDED) } }
        }
    }

    private fun stop() {
        val running = recording ?: return
        viewModelScope.launch {
            running.cancelAndJoin()
            // Unless the page closed or recorded again meanwhile.
            if (recording === running) recorded()
        }
    }

    private suspend fun recorded() {
        take = recorder.take()
        state.update { it.copy(phase = if (take == null) RecordPhase.IDLE else RecordPhase.RECORDED) }
    }

    /** Plays the take, or stops it playing. */
    public fun onPlayToggle() {
        val current = take ?: return
        if (state.value.isPlaying) {
            playback.stop()
            return
        }
        state.update { it.copy(isPlaying = true) }
        playback.play(current.sound) { state.update { it.copy(isPlaying = false) } }
    }

    /** Keeps the take under [name] (the screen's "My Sound N"). */
    public fun onSave(name: String) {
        val current = take ?: return
        playback.stop()
        viewModelScope.launch {
            suspendRunCatching { sounds.recordings.keep(current, name) }
                .onSuccess {
                    take = null
                    state.update { it.copy(saved = true) }
                }
                .onFailure { state.update { it.copy(problem = RecordProblem.NOT_SAVED) } }
        }
    }

    /** Deletes the take, back to Record. */
    public fun onReRecord() {
        reset()
    }

    /** The page closed (Back, or after Save): ready for the next time it opens. */
    public fun onClosed() {
        reset()
    }

    private fun reset() {
        val running = recording
        recording = null
        playback.stop()
        take = null
        state.update { RecordMelodyUiState(canRecord = it.canRecord, nameNumber = it.nameNumber) }
        viewModelScope.launch {
            // Once the recording has ended, so its take is the one deleted.
            running?.cancelAndJoin()
            // One that can't be deleted is replaced by the next take.
            suspendRunCatching { recorder.discard() }
        }
    }
}
