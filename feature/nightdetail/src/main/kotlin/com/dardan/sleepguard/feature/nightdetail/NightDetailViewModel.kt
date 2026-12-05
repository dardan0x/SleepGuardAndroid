package com.dardan.sleepguard.feature.nightdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.NightNotFoundException
import com.dardan.sleepguard.core.domain.port.NightReportWriter
import com.dardan.sleepguard.core.domain.report.NightReport
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.EventListRow
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.usecase.AddHealthStagesUseCase
import com.dardan.sleepguard.core.domain.usecase.LoadNightDetailUseCase
import com.dardan.sleepguard.core.domain.usecase.NightDetail
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * One night, loaded once when the screen opens; `retry` loads it again after a failure. Once
 * shown, a night without stages asks the health store for a wearable's, and is shown again,
 * rescored, when some were added. The night's PDF report and its events' clips go to the share
 * sheet through [NightDetailUiState.Loaded.share].
 */
public class NightDetailViewModel(
    private val nightId: NightId,
    private val loadNightDetail: LoadNightDetailUseCase,
    private val addHealthStages: AddHealthStagesUseCase,
    private val reports: NightReportWriter,
    private val clips: ClipFileStore,
    /** The score's, so the stage targets and penalty shown are the ones applied. */
    private val scoreConfig: SleepScoreConfig = SleepScoreConfig.Default
) : ViewModel() {
    private val state = MutableStateFlow<NightDetailUiState>(NightDetailUiState.Loading)
    public val uiState: StateFlow<NightDetailUiState> = state.asStateFlow()

    private var detail: NightDetail? = null
    private var loading: Job? = null
    private var reporting: Job? = null
    private var clipFiles: Map<NightEventId, String> = emptyMap()

    init {
        load()
    }

    public fun retry() {
        load()
    }

    public fun onFilterSelected(filter: EventFilter) {
        detail?.let { state.value = loaded(it, filter) }
    }

    public fun onExportReport() {
        val night = detail?.night ?: return
        if (reporting?.isActive == true) return
        updateLoaded { it.copy(isMakingReport = true) }
        reporting = viewModelScope.launch {
            val written = suspendRunCatching { reports.write(NightReport.of(night, scoreConfig)) }
            updateLoaded { loaded ->
                written.fold(
                    onSuccess = { loaded.copy(isMakingReport = false, share = ShareRequest.Report(it)) },
                    onFailure = { loaded.copy(isMakingReport = false, alert = NightDetailAlert.REPORT_FAILED) }
                )
            }
        }
    }

    /** Shares the clip of the row [row] names, when it has one. */
    public fun onShareClip(row: NightEventId) {
        val fileName = clipFiles[row] ?: return
        updateLoaded { it.copy(share = ShareRequest.Clip(fileName)) }
    }

    /** The route handed [NightDetailUiState.Loaded.share] to the share sheet. */
    public fun onShared() {
        updateLoaded { it.copy(share = null) }
    }

    public fun onAlertDismissed() {
        updateLoaded { it.copy(alert = null) }
    }

    private fun updateLoaded(change: (NightDetailUiState.Loaded) -> NightDetailUiState.Loaded) {
        state.update { if (it is NightDetailUiState.Loaded) change(it) else it }
    }

    private fun show(loadedDetail: NightDetail, filter: EventFilter) {
        detail = loadedDetail
        state.value = loaded(loadedDetail, filter)
    }

    private fun load() {
        loading?.cancel()
        state.value = NightDetailUiState.Loading
        loading = viewModelScope.launch {
            val loadedDetail = suspendRunCatching { loadNightDetail(nightId) }.getOrElse { failure ->
                state.value = if (failure is NightNotFoundException) {
                    NightDetailUiState.NotFound
                } else {
                    NightDetailUiState.Error
                }
                return@launch
            }
            clipFiles = keptClips(loadedDetail.night)
            show(loadedDetail, EventFilter.ALL)
            // A failure here leaves the night on screen as loaded, without stages, as on iOS; the
            // next time it opens it asks again. Nothing the user can act on, so no error state.
            if (suspendRunCatching { addHealthStages(loadedDetail.night) }.getOrDefault(false)) {
                suspendRunCatching { loadNightDetail(nightId) }.onSuccess { show(it, currentFilter()) }
            }
        }
    }

    /**
     * Each event's clip that is still on disk: storage limits sweep old clips and keep the rows.
     * When the folder can't be listed, no row offers Share; the night still shows.
     */
    private suspend fun keptClips(night: Night): Map<NightEventId, String> {
        val kept = suspendRunCatching { clips.files().keys }.getOrDefault(emptySet())
        return night.events.mapNotNull { event -> event.clipFileName?.takeIf { it in kept }?.let { event.id to it } }
            .toMap()
    }

    private fun currentFilter(): EventFilter = (state.value as? NightDetailUiState.Loaded)?.filter ?: EventFilter.ALL

    private fun loaded(detail: NightDetail, filter: EventFilter): NightDetailUiState.Loaded {
        val current = state.value as? NightDetailUiState.Loaded
        return NightDetailUiState.Loaded(
            summary = detail.summary,
            duration = detail.night.duration,
            disturbances = detail.night.events.count { it.category != SoundCategory.SNORING },
            filters = EventFilter.options(detail.night.events),
            filter = filter,
            rows = EventListRow.rows(detail.night, filter),
            stages = sleepStagesCard(detail.night.sleepStages, detail.night.start, detail.night.duration, scoreConfig),
            clips = clipFiles,
            isMakingReport = current?.isMakingReport ?: false,
            share = current?.share,
            alert = current?.alert
        )
    }
}
