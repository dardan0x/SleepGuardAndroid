---
date: 2026-12-03
feature: F6
branch: feature/f6/t1-persistence-adapter
title: Persistence adapter
---

### Completed
- **F5 merged** (pull request #5); `feature/f6-persistence` created and pushed.
- **F6-T1:** the drafted `:adapter:persistence` brought back, fixed for Room 3, adapted to F5's domain, tested against the repository contract, with backup rules.

### Technical Details
- **Room 3:** `@Relation` takes `parentColumns`/`entityColumns` arrays (read from the 3.0.3 jar). With that fixed, Room's KSP step passes.
- **Following F5's domain:** stage segments replace the stored percentages; events store their `NightEventId`, confidence and the four spectral fields; bursts, gaps and stage segments are encoded by codecs in `ValueCodecs.kt`.
- **Score version:** `NightRepository.save(night, summary, scoreVersion)`, as on iOS. `CommitNightUseCase` passes `SleepScore.cacheVersion(config)`; the fake records it.
- **Robolectric:** 4.18.1 refuses SDK 36 and 37 on Java 17 ("requires Java 21"). The convention plugin sets `testOptions.targetSdk` to `robolectricSdk` (35), so library tests run Android 15.
- **Backup rules** live in the adapter, which owns the folder they name. A test checks they exclude `PersistenceAdapters.CLIPS_FOLDER`.
- **CI** fails when the exported Room schema isn't committed.

### Files Changed
| File | What Changed |
|------|--------------|
| `adapter/persistence/` | New: Room adapter, clip store, backup rules, schema, 21 tests |
| `core/domain/…/port/NightRepository.kt`, `usecase/CommitNightUseCase.kt` | `save` takes the score version; the use case passes it |
| `core/testing/…/FakeNightRepository.kt`, `NightRepositoryContract.kt` | The fake records score versions; the contract passes one |
| `build-logic/…/ProjectConfiguration.kt`, `gradle/libs.versions.toml` | Robolectric's SDK (`robolectricSdk = 35`) |
| `settings.gradle.kts` | Includes `:adapter:persistence` |
| `.github/workflows/ci.yml` | Room schema check |
| `AGENTS.md`, `CLAUDE.md`, `docs/RESEARCH.md` | Robolectric's SDK and why |
| `docs/features/f6-persistence.md` | Feature doc |
| `docs/trackers/f6-…`, `f7-…`, `FeatureTracker.md`, `Roadmap.md` | F6 Done; what F7 inherits; resume point |

### Architecture Decisions
- No new ADR. A port's signature grew by one argument, following the iOS port; ADR 0006 (Room 3) holds. The local data-layer and testing notes record the score version and Robolectric's SDK.

### Build Status
- `./gradlew check --rerun-tasks`: passed. `:adapter:persistence` 21 tests (7 of them the contract against Room), `:core:domain` 88, `:core:testing` 7, `build-logic` 15; no failures. Spotless, detekt, `checkSourceRules` and Lint ran on the new module.
- Removing `@Transaction` from the save makes the failed-save test fail (restored afterwards).
- Not run: the merged app manifest (no `:app` yet), Robolectric on SDK 36, CI on GitHub (not visible from here).

### Suggested Branch
`feature/f6/t1-persistence-adapter` → merged into `feature/f6-persistence`

### Suggested Commit
`F6-T1 — Persistence adapter`

### Next Session
- The owner merges `feature/f6-persistence` → `main`, after CI passes on GitHub.
- **F7-T1:** History → Night detail. Read F5's and F6's notes in the F7 tracker first.

### Open Questions
- Move the build to JDK 21, so Robolectric runs the target SDK (36)? Today tests run SDK 35.
