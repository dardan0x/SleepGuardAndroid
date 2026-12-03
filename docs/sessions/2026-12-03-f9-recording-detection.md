---
date: 2026-12-03
feature: F9
branch: feature/f9/t1-recording-detection
title: Recording and detection
---

### Completed
- **F9-T1:** SleepCore's detection ported with its tests and replays; the recording session, the night's steps (`NightRecorder`), checkpoints and recovery in the domain; `:adapter:audio` with YAMNet on LiteRT; the checkpoint file store; `:feature:recording`; the foreground service and the night's screens in `:app`.

### Technical Details
- **Detection** is one ordered channel into `DetectionEngine`; outputs come back as batches the session performs in order. Replays render golden transcripts with half-even rounding so they match the iOS ones.
- **Session confinement:** `dispatcher.limitedParallelism(1)` stands in for the iOS actor; clip compression and checkpoint writes run beside detection.
- **YAMNet:** float32 input of 15 600 samples, `[1, 521]` scores, checked at load. A window every 0.5 s; inference skipped if the last one hasn't finished. Class indices checked against the label list inside the model file.
- **Interruptions:** `AudioRecordingCallback` and `isClientSilenced`; a dead `AudioRecord` becomes an interruption for the rest of the night.
- **Spectral score is 0**, as on iOS outside its raw-audio log.
- **Tests in virtual time:** a `Clock` reading the test scheduler; the service runs in `backgroundScope`, which `advanceUntilIdle` skips, so tests use `runCurrent`.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/detection/`, `recording/`, ports, use cases + tests | New: detection, session, recorder, recovery and discard |
| `core/testing/` | Capture and checkpoint fakes; checkpoint contract |
| `adapter/audio/` | New module, with the model |
| `adapter/persistence/` | Checkpoint store and codec; `clipsDirectory` exposed |
| `feature/recording/` | New module |
| `feature/statistics/` | Start Recording on the empty dashboard |
| `app/` | Service, notification, manifest, the night's screens, `start` link, recovery, tests |
| `gradle/libs.versions.toml`, `settings.gradle.kts` | LiteRT 2.4.1; the two modules |
| `docs/features/f9-recording-detection.md`, trackers, roadmap | F9 Done |

### Architecture Decisions
- **YAMNet on LiteRT** (owner's decision): ADR 0012 (local).
- **The night lives in the process** (`NightRecorder` in the domain, run by the service; the screens chosen from its state): ADR 0013 (local). Not a feature-module class because the night outlives every screen and features may not hold channels.

### Build Status
- `./gradlew assemble check`: BUILD SUCCESSFUL, every variant (SleepGuard and Lite, debug and release).
- Tests: domain 221, testing 10, persistence 27, audio 12, recording 20, statistics 18, history 14, night detail 8, app 16 per brand; no failures.
- Emulator (API 36, arm64): both brands start a night from the `start` link with the foreground service and notification. SleepGuard: early stop discarded; a 30-minute night saved and in Sessions. Lite: process killed, recovered from the checkpoint at the next launch, saved, in Sessions.
- **Not verified:** detection by sound. The emulator's microphone gave digital silence (−200 dBFS) with host audio allowed, so Lite's recovered event was edited into the checkpoint by hand.

### Suggested Branch
`feature/f9/t1-recording-detection` → merged into `feature/f9-recording-detection`

### Suggested Commit
`F9-T1 — Recording and detection`

### Next Session
- The owner merges `feature/f9-recording-detection` → `main`, after CI passes on GitHub.
- Plan F10 (clip playback).

### Open Questions
- Give the emulator microphone access in macOS, to check detection by sound?
- Fix the bedside clock's dark status-bar icons now or with a later feature?
- A phone for calibration and a full night, when available.
