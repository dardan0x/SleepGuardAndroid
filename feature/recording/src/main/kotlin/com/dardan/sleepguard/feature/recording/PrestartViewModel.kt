package com.dardan.sleepguard.feature.recording

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.recording.RecordingDelay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Before a night: the start delay, then Start, which asks for the microphone (and the
 * notification) and checks the charger first, as the iOS prestart does. The app
 * starts the night when [PrestartUiState.startWithDelay] is set. The delay offered first is
 * the last one chosen, as on iOS. Where the brand has the Snore Interrupter, its sheet sets the
 * mode and the melody, previewing each melody chosen; its picker lists one's own recordings,
 * deletes them, and opens the Record page ([RecordMelodyViewModel]).
 */
public class PrestartViewModel(
    /** Plugged in or full: a night on battery may not last. */
    private val isCharging: () -> Boolean,
    // A plain read and write: the port itself.
    private val preferences: PreferencesStore,
    /** The Snore Interrupter's players and recordings; `null` in a brand without it. */
    private val sounds: InterrupterSounds? = null
) : ViewModel() {
    private val state = MutableStateFlow(PrestartUiState(interrupter = sounds?.let { InterrupterUiState() }))
    public val uiState: StateFlow<PrestartUiState> = state.asStateFlow()

    /** A choice made before the stored delay was read wins. */
    private var chosen = false

    private val preview = sounds?.let { MelodyPreview(it.newPlayer, viewModelScope) }

    init {
        viewModelScope.launch {
            val stored = preferences.observe().first()
            state.update { current ->
                current.copy(
                    delayMinutes = if (chosen) current.delayMinutes else stored.recordingDelayMinutes,
                    interrupter = current.interrupter?.copy(mode = stored.interrupterMode, melodyId = stored.melodyId)
                )
            }
        }
        sounds?.let { observeRecordings(it) }
    }

    private fun observeRecordings(sounds: InterrupterSounds) = viewModelScope.launch {
        // Unreadable, the picker offers the built-ins.
        suspendRunCatching {
            sounds.recordings.observe().collect { kept ->
                state.update { it.copy(interrupter = it.interrupter?.copy(recordings = kept)) }
            }
        }
    }

    public fun onDelaySelected(minutes: Int) {
        chosen = true
        val delay = RecordingDelay.valid(minutes)
        state.update { it.copy(delayMinutes = delay) }
        viewModelScope.launch {
            // If it can't be stored, it isn't remembered: tonight's night still starts with it.
            suspendRunCatching { preferences.update { it.copy(recordingDelayMinutes = delay) } }
        }
    }

    /** The screen checked whether the system may stop the app in the background (it can change in its settings). */
    public fun onBatteryChecked(unrestricted: Boolean) {
        state.update { it.copy(batteryRestricted = !unrestricted) }
    }

    /** Start: the permissions first. */
    public fun onStart() {
        state.update { it.copy(requestingPermissions = true) }
    }

    /** The system's answer; only the microphone is required. */
    public fun onPermissionsResult(microphoneGranted: Boolean) {
        state.update {
            val alert = when {
                !microphoneGranted -> PrestartAlert.MICROPHONE
                !isCharging() -> PrestartAlert.CHARGING
                else -> null
            }
            it.copy(
                requestingPermissions = false,
                alert = alert,
                startWithDelay = it.delayMinutes.takeIf {
                    alert ==
                        null
                }
            )
        }
    }

    public fun onStartAnyway() {
        state.update { it.copy(alert = null, startWithDelay = it.delayMinutes) }
    }

    public fun onAlertDismissed() {
        state.update { it.copy(alert = null) }
    }

    public fun onInterrupterOpened() {
        // A stored recording since deleted plays the default; the picker shows that one chosen.
        editInterrupter { InterrupterDraft(mode, Melody.resolve(melodyId, recordings).id) }
    }

    public fun onInterrupterModeSelected(mode: SnoreInterrupterMode) {
        editDraft { copy(mode = mode) }
    }

    public fun onSoundOpened() {
        editDraft { copy(choosingSound = true) }
    }

    /** A melody tapped in the picker: chosen, and previewed from its start (not heard, it stays chosen). */
    public fun onMelodySelected(id: Int) {
        val interrupter = state.value.interrupter ?: return
        editDraft { copy(melodyId = id, previewingId = id) }
        preview?.play(Melody.resolve(id, interrupter.recordings)) {
            editDraft { if (previewingId == id) copy(previewingId = null) else this }
        }
    }

    /** One's own recording deleted; chosen, the choice goes back to the default. */
    public fun onMelodyDeleted(melody: Melody) {
        val recordings = sounds?.recordings ?: return
        preview?.stop()
        editDraft { if (melodyId == melody.id) copy(melodyId = Melody.DEFAULT_ID) else this }
        // Not deleted, it stays listed.
        viewModelScope.launch { suspendRunCatching { recordings.delete(melody) } }
    }

    /** "Record yours": the Record page over the picker. */
    public fun onRecordOpened() {
        preview?.stop()
        editDraft { copy(recordingSound = true) }
    }

    /** The Record page closed (Back, or a sound kept, which the picker now lists). */
    public fun onRecordClosed() {
        editDraft { copy(recordingSound = false) }
    }

    /** Back from the picker to the sheet, keeping the melody chosen. */
    public fun onSoundDone() {
        preview?.stop()
        editDraft { copy(choosingSound = false) }
    }

    public fun onInterrupterSaved() {
        val before = state.value.interrupter ?: return
        val draft = before.editing ?: return
        preview?.stop()
        showInterrupter(draft.mode, draft.melodyId)
        viewModelScope.launch {
            // The night reads the store: a choice that couldn't be stored shows as it was.
            suspendRunCatching {
                preferences.update { it.copy(interrupterMode = draft.mode, melodyId = draft.melodyId) }
            }.onFailure { showInterrupter(before.mode, before.melodyId) }
        }
    }

    public fun onInterrupterCancelled() {
        preview?.stop()
        editInterrupter { null }
    }

    private fun showInterrupter(mode: SnoreInterrupterMode, melodyId: Int) {
        state.update { it.copy(interrupter = it.interrupter?.copy(mode = mode, melodyId = melodyId, editing = null)) }
    }

    private fun editInterrupter(change: InterrupterUiState.() -> InterrupterDraft?) {
        state.update { it.copy(interrupter = it.interrupter?.let { now -> now.copy(editing = now.change()) }) }
    }

    private fun editDraft(change: InterrupterDraft.() -> InterrupterDraft) {
        editInterrupter { editing?.change() }
    }

    /** The app started the night. */
    public fun onNightStarted() {
        state.update { it.copy(startWithDelay = null) }
    }
}
