---
date: 2026-12-04
feature: F13
branch: feature/f13/t2-health-stages
title: Sleep stages in, and the stages card
---

### Completed
- **F13-T2:** a wearable's sleep stages read from Health Connect when a night opens, saved and rescored; the night detail's stages card and sheet. F13 done.

### Technical Details
- `SleepStageBreakdown` (ported, tests unchanged): `of(segments)`, `duration`, `percent`, `status(stage, config)`, `penalty(config)`, `LIGHT_RANGE`, `CHART_ORDER`.
- `HealthStore.stages(start, end)`: empty without access or Health Connect; `IOException` when it can't be reached.
- `HealthConnectStore`: read permission checked first; sessions read from a day before the night (Health Connect matches a session by its start); this app's own sessions skipped; `HealthStages.segments` maps light, deep, REM, awake and awake in bed, cut to the night, sorted.
- `AddHealthStagesUseCase(nights, preferences, health)`: Enhanced Sleep Tracking on, night without stages, stages found → saved with its summary and score version; returns whether it added.
- `NightDetailViewModel(id, load, addHealthStages, scoreConfig)`: shows the night, then adds stages and shows it again; a failure keeps the night as shown.
- `sleepStagesCard(...)`, `barScale`, `hourMarkers(start, duration, zone)`: pure, tested. `SleepStagesSection` (card), `SleepStagesSheet` (Material 3 bottom sheet).

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/rules/SleepStageBreakdown.kt`, `usecase/AddHealthStagesUseCase.kt` + tests | New |
| `core/domain/…/port/HealthStore.kt`, `core/testing/…/FakeHealthStore.kt` | Reading stages |
| `adapter/health/…/HealthStages.kt` + test, `HealthConnectStore.kt`, `SleepAccess.kt` | The read |
| `core/designsystem/…/Palette.kt` | Stage colours |
| `feature/nightdetail/**` | Card, sheet, builder, ViewModel, strings, icons, tests |
| `app/…/AppGraph.kt` | Wiring |
| `docs/features/f13-health-connect.md`, `Roadmap.md`, trackers | F13 done |

### Architecture Decisions
- No ADR: no boundary or rule changed.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`. Tests: domain 275, testing 20, persistence 41, audio 19, health 6, onboarding 23, settings 30, recording 27, history 14, night detail 37, statistics 18, app 25 per brand, build-logic 15.
- Emulator (API 36): a scratch test app wrote watch-like staged sessions; the card showed them; a restless night rescored 64 → 49, also in the history list.
- Not verified: Android 11-13, a real wearable.

### Suggested Branch
`feature/f13/t2-health-stages`

### Suggested Commit
`F13-T2 — Sleep stages in, and the stages card`

### Next Session
- Owner merges F13's pull request; then plan F14.

### Open Questions
- The stages card on the Statistics tab (iOS has it).
- Legend items wrap at phone width.
