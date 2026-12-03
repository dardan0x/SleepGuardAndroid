package com.dardan.sleepguard

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.usecase.CommitNightUseCase
import com.dardan.sleepguard.core.domain.usecase.DeleteNightsUseCase
import com.dardan.sleepguard.core.domain.usecase.LoadNightDetailUseCase
import com.dardan.sleepguard.feature.history.HistoryViewModel
import com.dardan.sleepguard.feature.nightdetail.NightDetailViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * The composition root: the one place that builds use cases and ViewModels
 * (dependency-injection.md). Wiring only: no logic, no navigation, no brand `if`s.
 */
class AppGraph(val infrastructure: Infrastructure, val brand: BrandConfiguration) {
    /** Work that outlives every screen. A failure in one job doesn't cancel the others. */
    val applicationScope: CoroutineScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    // Process scope: built once, on first use.
    val commitNight: CommitNightUseCase by lazy { CommitNightUseCase(infrastructure.nights) }
    private val deleteNights by lazy { DeleteNightsUseCase(infrastructure.nights, infrastructure.clips) }
    private val loadNightDetail by lazy { LoadNightDetailUseCase(infrastructure.nights) }

    // Screen scope: one ViewModel per back-stack entry, kept for the entry's life.
    fun historyViewModel(): HistoryViewModel = HistoryViewModel(infrastructure.nights, deleteNights)

    fun nightDetailViewModel(id: NightId): NightDetailViewModel = NightDetailViewModel(id, loadNightDetail)
}
