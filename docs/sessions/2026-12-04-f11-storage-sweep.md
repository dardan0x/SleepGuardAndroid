---
date: 2026-12-04
feature: F11
branch: feature/f11/t2-storage-sweep
title: Storage sweep
---

### Completed
- **F11-T2:** the clips are kept within the storage limits: the oldest nights lose their audio (rows and events stay), and files no night names are removed. Lowering a limit asks first. F11 done.

### Technical Details
- SleepCore's `StoragePlan`, `NightFiles`, `RawRecording` and `StorageSweep` (SleepGuardShared `c20f796`) ported to `core/domain/storage` with `StoragePlanTests` and `StorageSweepTests` unchanged.
- `ClipFileStore.files()` (names and sizes); `NightRepository.nightFiles()` (one `LEFT JOIN`) and `clearClips(ids)` (one `UPDATE`). No schema change.
- `SweepStorageUseCase`: lists the folder, returns unless the recorder is `Idle`, builds the sweep with the checkpointed night as in progress, clears the chosen nights' clip names, then removes their files and the leftovers.
- `StorageSweeper.run()`: `combine` of the limits, the saved night ids and the recorder's idleness (each `distinctUntilChanged`), filtered to idle, `conflate`d; a failed sweep waits for the next trigger. Started by `SleepGuardApplication` on the app scope.
- Settings: `ConfirmLowerStorageLimit`/`ConfirmLowerDayLimit` alerts with iOS's text; `onAlertConfirmed()` replaces `onDeleteAllConfirmed()` (detekt's function count).

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/storage/` + tests | New: plan, sweep, sweeper |
| `core/domain/…/usecase/SweepStorageUseCase.kt` + test | New use case |
| `core/domain/…/port/ClipFileStore.kt`, `NightRepository.kt` | New functions |
| `core/testing/…` | `ClipFileStoreContract` (new), fakes and `NightRepositoryContract` extended |
| `adapter/persistence/…/FileClipStore.kt`, `room/` + test | Listing and the two queries |
| `feature/settings/**` | Lower-limit confirmation, one confirm intent |
| `app/…/AppGraph.kt`, `SleepGuardApplication.kt`, `AppGraphTest.kt` | Sweeper wired and started |
| `docs/features/f11-settings-storage.md`, `Roadmap.md`, trackers | Feature done |

### Architecture Decisions
- **Sweep triggers are reactive** (limits, saved nights, recorder idle) rather than calls from Settings and the summary: one place, and a night under way defers the sweep by construction.
- **The use case re-checks the recorder after listing the folder**: a night starting later only writes files the listing doesn't have.
- No ADR: new ports' functions behind existing adapters.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`, every brand variant. Tests: domain 259, testing 20, persistence 41, audio 19, settings 18, history 14, night detail 23, recording 20, statistics 18, app 18 per brand, build-logic 15.
- Emulator (API 36, SleepGuard): launch sweep removed a stray file only; 100 MB limit (asked first) took the 7 oldest of 12 nights' 20 MB clips, rows kept.
- Not verified on a device: the sweep after a recorded night is saved; deferral while recording (unit-tested). Lite not run.

### Suggested Branch
`feature/f11/t2-storage-sweep`

### Suggested Commit
`F11-T2 — Storage sweep`

### Next Session
- Owner merges F11's pull request; then plan F12.

### Open Questions
- Should turning a storage limit on ask first (it applies at once on Android)?
- `MainActivityTest`'s timing-dependent night-link test; remembering the recording delay (from F11-T1).
