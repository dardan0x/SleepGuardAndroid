package com.dardan.sleepguard.feature.recording

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.rules.SaveRules
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.interruptionDuration
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.domain.usecase.CommitNightUseCase
import com.dardan.sleepguard.core.domain.usecase.DiscardRecordingUseCase
import kotlin.time.Duration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The night just recorded (or recovered): its summary, then Save or Discard. A night
 * shorter than the [SaveRules] minimum can't be saved, as on iOS. Either way the
 * recorder is told the night is done, and the app leaves the summary.
 */
public class SessionSummaryViewModel(
    night: Night,
    private val recorder: NightRecorder,
    private val commitNight: CommitNightUseCase,
    private val discardRecording: DiscardRecordingUseCase,
    private val saveRules: SaveRules = SaveRules.Standard,
    scoreConfig: SleepScoreConfig = SleepScoreConfig.Default
) : ViewModel() {
    private val state = MutableStateFlow(
        SessionSummaryUiState(night, night.summary(scoreConfig), night.interruptionDuration)
    )
    public val uiState: StateFlow<SessionSummaryUiState> = state.asStateFlow()

    public val minimumMinutes: Int get() = saveRules.minimumDuration.inWholeMinutes.toInt()

    public fun onSave() {
        val current = state.value
        if (current.busy) return
        if (!saveRules.isLongEnough(current.night.duration)) {
            state.update { it.copy(alert = SummaryAlert.TOO_SHORT) }
            return
        }
        state.update { it.copy(busy = true) }
        viewModelScope.launch {
            val saved = suspendRunCatching { commitNight(current.night) }.getOrNull()
            when (saved) {
                // Health Connect not taking the night doesn't stop it being saved, as on iOS: no alert.
                CommitNightUseCase.Result.SAVED, CommitNightUseCase.Result.SAVED_NOT_IN_HEALTH -> recorder.finish()

                CommitNightUseCase.Result.TOO_SHORT -> state.update {
                    it.copy(busy = false, alert = SummaryAlert.TOO_SHORT)
                }

                null -> state.update { it.copy(busy = false, alert = SummaryAlert.SAVE_FAILED) }
            }
        }
    }

    /** Throws the night away, clips included. */
    public fun onDiscard() {
        if (state.value.busy) return
        state.update { it.copy(busy = true) }
        viewModelScope.launch {
            // Not shown when it fails: the checkpoint is cleared last, so a night not fully
            // discarded is offered again at the next launch, where discarding finishes the job.
            suspendRunCatching { discardRecording(state.value.night) }
            recorder.finish()
        }
    }

    public fun onAlertDismissed() {
        state.update { it.copy(alert = null) }
    }
}

public data class SessionSummaryUiState(
    val night: Night,
    val summary: NightSummary,
    /** Time a call or another app took the microphone; the score leaves it out. */
    val interruptions: Duration,
    /** Saving or discarding: the buttons wait. */
    val busy: Boolean = false,
    val alert: SummaryAlert? = null
)

public enum class SummaryAlert { TOO_SHORT, SAVE_FAILED }
