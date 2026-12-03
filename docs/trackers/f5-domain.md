# F5 — Domain

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-03 |
| **Completed** | 2026-12-03 |
| **Feature Doc** | [f5-domain.md](../features/f5-domain.md) |

## Summary

The night and everything computed from it, in pure Kotlin on the JVM: entities, the rules (episodes, snoring time, score) ported from SleepCore so both platforms score a night the same way, the ports the app needs, the use cases that apply a policy or coordinate ports, and a fake plus a contract for every stateful port.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F5-T1 | Domain | Domain | Done | F4-T1 | :core:domain, :core:testing | 2026-12-03 | 2026-12-03 |

## Task Details

### F5-T1 — Domain

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/domain-layer.md`, `testing-strategy.md` |
| Status | Done |
| Started | 2026-12-03 |
| Completed | 2026-12-03 |

**Acceptance Criteria:**
- [x] `:core:domain` is a JVM module with no Android or framework dependency (coroutines only)
- [x] `Night`, `NightEvent`, `NightSummary`, `NightEpisode`, `RecordingGap`, `StageStats` and the value types match SleepCore's fields and invariants
- [x] Rules ported: snoring episodes, snoring duration (gaps), event count, score inputs, the score formula and config, save rules; SleepCore's formula cases and the golden night (score 81) pass unchanged
- [x] Ports `NightRepository`, `ClipFileStore`; use cases only where a policy or two ports are involved (load detail, delete nights, commit night)
- [x] `:core:testing`: a fake per port, `NightRepositoryContract`, fixtures mirroring SleepCore's, `MainDispatcherRule`
- [x] Tests run on the JVM in seconds; none sleeps or reads the clock

**Prompt Used:**
"continue": bring the drafted domain back, review it against SleepCore, get it through F4's checks, port SleepCore's tests unchanged.

**Notes:**
- **Ported from SleepCore** (SleepGuardShared at `c20f796`): `Night/` (`Night`, `NightEvent`, `NightEpisode`, `SnoringEpisodes`, `Night+Metrics`, `NightSummary`, `SaveRules`), `Score/` (`SleepScore`, `SleepScoreConfig`, `SleepScoreCacheVersion`), `Values/` (`RecordingGap`, `SleepStage`, `SnoreBurst`, `SnoreIntensity`, `SoundCategory`). Tests: `EntityTests`, `ValueEquatableTests`, `SnoringEpisodesTests`, `NightMetricsTests`, `SleepScoreFormulaTests`, `ScoreGoldenTests`, the score cases of `CaptureInterruptionTests`, and `snoringLevelFollowsTheShareOfTheNight`.
- **Review changed the draft:** `Night` stores stage segments (not precomputed `StageStats`); `NightEvent` gained confidence and the spectral fields; `NightEpisode` sorts its events and gained duration, measured duration, peak, average and representative event; `playbackEvents` and four metrics added; event ids are `NightEventId`; fixtures renamed `Sample`, with SleepCore's start and defaults.
- **Cache version** reproduces SleepCore's pin (`2-2cd7ee4b3152b44`). It matches only while the config's values print the same in Kotlin and Swift (whole numbers and short decimals do).
- **Not ported, by design:** `EventFilter` / `EventListRow` (F7, night detail), `SleepStageBreakdown` (stages feature), `[RecordingGap].adding` / `markingLastSnoringResumed` and their test (recording), statistics, briefing, detection, playback.
- **From F4:** add `:core:domain` and `:core:testing` to `settings.gradle.kts`. The drafted code has not yet met F4's checks (Spotless, detekt 2.0, explicit API, warnings as errors, the 200-line limit, source rules).
- **Drafted 2026-12-02, uncommitted, in `../SleepGuardAndroid-draft/` (moved out of the repo; copy back at the start of this task):** everything above exists; `./gradlew :core:domain:test :core:testing:test` ran 28 tests, all passing, the golden night included. To review against the approved plan before committing.

---

## Update Rules (for the AI)

After completing a task in this feature:
1. Check off acceptance criteria boxes
2. Fill Started/Completed dates in task table and detail section
3. Set task Status to **Done**
4. Fill "Prompt Used" with the prompt summary
5. Add any notes about decisions or deviations
6. If ALL tasks are Done → set feature Status to **Done**, fill Completed date
7. Also update the index file (docs/FeatureTracker.md)
