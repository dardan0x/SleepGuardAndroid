package com.dardan.sleepguard

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.ConfigOverrides
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.heldWhile
import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPages
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.storage.StorageSweeper
import com.dardan.sleepguard.core.domain.usecase.AddHealthStagesUseCase
import com.dardan.sleepguard.core.domain.usecase.CommitNightUseCase
import com.dardan.sleepguard.core.domain.usecase.DeleteNightsUseCase
import com.dardan.sleepguard.core.domain.usecase.DiscardRecordingUseCase
import com.dardan.sleepguard.core.domain.usecase.LoadNightDetailUseCase
import com.dardan.sleepguard.core.domain.usecase.RecoverInterruptedNightUseCase
import com.dardan.sleepguard.core.domain.usecase.SweepStorageUseCase
import com.dardan.sleepguard.feature.briefing.BriefingViewModel
import com.dardan.sleepguard.feature.history.HistoryViewModel
import com.dardan.sleepguard.feature.nightdetail.NightDetailViewModel
import com.dardan.sleepguard.feature.nightdetail.PlayerViewModel
import com.dardan.sleepguard.feature.onboarding.OnboardingViewModel
import com.dardan.sleepguard.feature.profile.ProfileEditorViewModel
import com.dardan.sleepguard.feature.recording.BedsideClockViewModel
import com.dardan.sleepguard.feature.recording.CountdownViewModel
import com.dardan.sleepguard.feature.recording.PrestartViewModel
import com.dardan.sleepguard.feature.recording.RecordMelodyViewModel
import com.dardan.sleepguard.feature.recording.SessionSummaryViewModel
import com.dardan.sleepguard.feature.settings.SettingsViewModel
import com.dardan.sleepguard.feature.statistics.CalendarViewModel
import com.dardan.sleepguard.feature.statistics.LastSevenNightsViewModel
import com.dardan.sleepguard.feature.statistics.StatisticsViewModel
import com.dardan.sleepguard.feature.statistics.TrendsViewModel
import com.dardan.sleepguard.feature.update.UpdateGateViewModel
import com.dardan.sleepguard.platform.NightPermissions
import java.time.Clock
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * The composition root: the one place that builds use cases and ViewModels
 * (dependency-injection.md). Wiring only: no logic, no navigation, no brand `if`s.
 */
class AppGraph(
    val infrastructure: Infrastructure,
    val brand: BrandConfiguration,
    /** The time and zone screens read; fixed in tests. */
    private val clock: Clock = Clock.systemDefaultZone()
) {
    /** Work that outlives every screen. A failure in one job doesn't cancel the others. */
    val applicationScope: CoroutineScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    // Process scope: built once, on first use.
    val commitNight: CommitNightUseCase by lazy {
        CommitNightUseCase(
            infrastructure.nights,
            infrastructure.checkpoints,
            infrastructure.preferences,
            infrastructure.health
        )
    }
    private val deleteNights by lazy { DeleteNightsUseCase(infrastructure.nights, infrastructure.clips) }
    private val discardRecording by lazy { DiscardRecordingUseCase(infrastructure.checkpoints, infrastructure.clips) }
    val recoverInterruptedNight: RecoverInterruptedNightUseCase by lazy {
        RecoverInterruptedNightUseCase(infrastructure.checkpoints)
    }

    /** The night, for the whole process: the recording service runs it, the screens observe it. */
    val nightRecorder: NightRecorder by lazy {
        NightRecorder(
            newCapture = infrastructure.newCapture,
            checkpoints = infrastructure.checkpoints,
            discardRecording = discardRecording,
            dispatcher = Dispatchers.Default,
            clock = clock,
            preferences = infrastructure.preferences,
            sounds = infrastructure.sounds
        )
    }

    /**
     * Remote config as the app uses it: held from a night's start to its end (iOS's `holdRemoteUpdates`),
     * then Debug Config's overrides, which apply even during a night, as on iOS.
     */
    val config: Flow<AppConfig> by lazy {
        val remote = infrastructure.config.observe().heldWhile(
            nightRecorder.state.map {
                it != NightRecorder.State.Idle
            }
        )
        val overrides = infrastructure.configOverrides?.observe() ?: flowOf(ConfigOverrides.NONE)
        combine(remote, overrides) { config, overridden -> overridden.applyTo(config) }.distinctUntilChanged()
    }

    /** Keeps the clips within the storage limits; `Application` runs it on [applicationScope]. */
    val storageSweeper: StorageSweeper by lazy {
        val sweep = SweepStorageUseCase(
            nights = infrastructure.nights,
            clips = infrastructure.clips,
            checkpoints = infrastructure.checkpoints,
            preferences = infrastructure.preferences,
            recorder = nightRecorder.state,
            clock = clock
        )
        StorageSweeper(sweep, infrastructure.preferences, infrastructure.nights, nightRecorder.state)
    }
    private val loadNightDetail by lazy { LoadNightDetailUseCase(infrastructure.nights) }
    private val addHealthStages by lazy {
        AddHealthStagesUseCase(infrastructure.nights, infrastructure.preferences, infrastructure.health)
    }

    // Screen scope: one ViewModel per back-stack entry, kept for the entry's life.
    fun historyViewModel(): HistoryViewModel = HistoryViewModel(infrastructure.nights, deleteNights)

    fun nightDetailViewModel(id: NightId): NightDetailViewModel =
        NightDetailViewModel(id, loadNightDetail, addHealthStages, infrastructure.reports, infrastructure.clips)

    /** A new player for each sheet; the ViewModel frees it. */
    fun playerViewModel(night: NightId, event: NightEventId): PlayerViewModel =
        PlayerViewModel(night, event, infrastructure.nights, infrastructure.newClipPlayer(), infrastructure.waveforms)

    fun statisticsViewModel(): StatisticsViewModel = StatisticsViewModel(
        infrastructure.nights,
        clock,
        infrastructure.profiles,
        infrastructure.preferences,
        Random.Default
    )

    fun trendsViewModel(): TrendsViewModel = TrendsViewModel(infrastructure.nights, clock)

    fun calendarViewModel(): CalendarViewModel = CalendarViewModel(infrastructure.nights, clock)

    fun lastSevenNightsViewModel(): LastSevenNightsViewModel =
        LastSevenNightsViewModel(infrastructure.nights, clock.zone)

    fun settingsViewModel(): SettingsViewModel = SettingsViewModel(
        infrastructure.preferences,
        infrastructure.nights,
        deleteNights,
        infrastructure.health,
        config
    )

    fun profileEditorViewModel(): ProfileEditorViewModel =
        ProfileEditorViewModel(infrastructure.profiles, infrastructure.preferences)

    fun briefingViewModel(): BriefingViewModel = BriefingViewModel(
        infrastructure.nights,
        infrastructure.profiles,
        infrastructure.lifestyleLogs,
        infrastructure.preferences,
        config,
        clock
    )

    /**
     * Health where the brand has Health Connect; Notifications where it is a permission and
     * [config] has notifications ([FeatureFlag.NOTIFICATIONS]).
     */
    fun onboardingViewModel(config: AppConfig): OnboardingViewModel = OnboardingViewModel(
        OnboardingPages(
            hasHealth = infrastructure.health != null,
            hasNotifications = OnboardingPage.NOTIFICATIONS in NightPermissions.onboarding &&
                config.isEnabled(FeatureFlag.NOTIFICATIONS),
            hasBattery = true
        ),
        infrastructure.preferences,
        infrastructure.health
    )

    /** The update gate, against this build's version. */
    fun updateGateViewModel(): UpdateGateViewModel =
        UpdateGateViewModel(config, infrastructure.preferences, BuildConfig.VERSION_NAME)

    fun prestartViewModel(): PrestartViewModel =
        PrestartViewModel(infrastructure.isCharging, infrastructure.preferences, infrastructure.sounds)

    /** The prestart's Record page, where the brand has the Snore Interrupter's [sounds]. */
    fun recordMelodyViewModel(sounds: InterrupterSounds): RecordMelodyViewModel = RecordMelodyViewModel(sounds)

    fun countdownViewModel(): CountdownViewModel = CountdownViewModel(nightRecorder, clock)

    fun bedsideClockViewModel(): BedsideClockViewModel = BedsideClockViewModel(nightRecorder, clock)

    fun sessionSummaryViewModel(night: Night): SessionSummaryViewModel =
        SessionSummaryViewModel(night, nightRecorder, commitNight, discardRecording)
}
