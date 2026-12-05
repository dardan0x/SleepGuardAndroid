# F14 — Snore Interrupter

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-05 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

The Snore Interrupter, as on iOS: when snoring is sustained, a sound plays to nudge the sleeper; the microphone pauses while it plays, and the time it played is a melody gap in the night. Modes as on iOS: off, until snoring stops, or 5/15/30/60 seconds. Eleven built-in sounds (iOS's files) with a preview, and up to ten seconds of one's own recording. A brand capability: SleepGuard has it; Lite has no setting, sounds or player, and doesn't ship the files. The detection rules (melody requested, minimum play, the breathing delay after it, the gap) were ported in F9; this feature plays the melody and reports it back.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F14-T1 | The interrupter in the night | Feature | In Progress | F13-T2 | :core:domain, :adapter:audio, :adapter:persistence, :feature:recording, :app | 2026-12-05 | — |
| F14-T2 | Recording one's own sound | Feature | Backlog | F14-T1 | :core:domain, :adapter:audio, :feature:recording, :app | — | — |

## Task Details

### F14-T1 — The interrupter in the night

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/android-platform-integration.md` (audio), `brands.md` (capabilities), `concurrency.md` (detection stream) |
| Status | In Progress |
| Started | 2026-12-05 |
| Completed | — |

**Acceptance Criteria:**
- [ ] `:core:domain`: SleepCore's `SnoreInterrupterMode` and `Melody` (built-ins, default, resolve) ported with their tests; `SleepPreferences.interrupterMode` and `melodyID` stored under iOS's keys
- [ ] A melody player port and its fake; the recording session plays on `MelodyRequested`, stops on `MelodyStopRequested` or after the mode's play time, pauses capture while it plays and reports start and stop to detection in order (the one ordered stream)
- [ ] `:adapter:audio`: the player over the built-in files (iOS's eleven, copied), audible with the screen off during a night; preview for the picker
- [ ] Brand capability: SleepGuard has the interrupter; Lite doesn't (no setting, files or player; checked by the build)
- [ ] The prestart's Snore Interrupter row and settings sheet (mode, sound picker with preview, Save/Cancel), and the bedside clock's indicator, as on iOS
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator: with the interrupter on, injected snoring plays the sound, the microphone pauses, and the night shows the melody gap

### F14-T2 — Recording one's own sound

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/android-platform-integration.md`, `data-layer.md` (files) |
| Status | Backlog |
| Started | — |
| Completed | — |

**Acceptance Criteria:**
- [ ] SleepCore's `CustomMelodies` rules ported with their tests; recordings stored app-private, named, listed and deletable
- [ ] The picker's Record sheet (up to 10 s, stops by itself, name, save), as on iOS; a recorded sound plays in the night
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator: a recorded sound is chosen and plays

**Notes:**
- iOS sources: SleepGuardShared `SleepCore/Interrupter/`, `SleepMelodies/`, `SleepAudioKit/Melodies/MelodyPlayback.swift`, `SleepGuardContentKit/Interrupter/`; SleepGuard `Services/SnoreInterrupterPlayer.swift`, `Services/CustomMelodyStorage.swift`, `Features/SleepSession/Views/`.
- Owner (2026-12-05): SleepGuard only; full iOS parity; copy iOS's eleven sound files (the owner confirms their licences, as for iOS); two tasks.
