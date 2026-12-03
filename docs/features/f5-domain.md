# F5 — Domain

The night and everything computed from it, in pure Kotlin on the JVM, ported from SleepCore so both platforms show and score a night the same way.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/model/Night.kt`, `NightEvent.kt` | The night and its events, field for field with SleepCore; `NightId`, `NightEventId` |
| `core/domain/…/model/NightEpisode.kt` | Snoring events read as one episode; sorts its events |
| `core/domain/…/model/Values.kt`, `SleepStage.kt`, `NightSummary.kt` | Bursts, categories, intensities, recording gaps, stage segments and percentages, the list row |
| `core/domain/…/rules/SnoringEpisodes.kt` | Grouping (5 min), the 3 s display minimum, what a row plays |
| `core/domain/…/rules/NightMetrics.kt` | Snoring time (gaps included when uncovered), gap totals, sleep talking, event count, stages, score inputs, summary |
| `core/domain/…/rules/SleepInputs.kt`, `SleepScoreConfig.kt`, `SleepScore.kt` | The score formula (version 2) and its coefficients |
| `core/domain/…/rules/ConfigFingerprint.kt` | The score cache version, identical to SleepCore's for the same config |
| `core/domain/…/rules/SaveRules.kt` | The 30-minute minimum |
| `core/domain/…/port/` | `NightRepository`, `ClipFileStore` |
| `core/domain/…/usecase/` | `CommitNightUseCase`, `DeleteNightsUseCase`, `LoadNightDetailUseCase` |
| `core/domain/…/common/SuspendRunCatching.kt` | `runCatching` that never swallows cancellation |
| `core/testing/` | `Sample` fixtures (SleepCore's defaults), fakes, `NightRepositoryContract`, `MainDispatcherRule` |

## Edge cases

- **Parity is pinned:** SleepCore's tests are ported with the same inputs and numbers. The golden night scores 81, and the default config's cache version is `2-2cd7ee4b3152b44`, on both platforms.
- **Time:** instants are `java.time.Instant`, spans `kotlin.time.Duration` (nanoseconds); Swift uses `TimeInterval` (double seconds). Whole and short decimal second values compare identically; a result truncated exactly at a boundary from an inexact Swift double could in principle differ.
- **The cache version** matches SleepCore only while the config's values print the same in both languages (whole numbers and short decimals).
- **Not here yet:** the event-list rows and filters (F7), the stage breakdown (stages feature), the gap helpers recording uses.

## Tasks completed

- F5-T1 — Domain (2026-12-03)
