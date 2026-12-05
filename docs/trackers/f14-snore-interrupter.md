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
| F14-T1 | The interrupter in the night | Feature | Done | F13-T2 | :core:domain, :adapter:audio, :adapter:persistence, :adapter:melodies, :feature:recording, :app | 2026-12-05 | 2026-12-05 |
| F14-T2 | Recording one's own sound | Feature | In Progress | F14-T1 | :core:domain, :adapter:audio, :feature:recording, :app | 2026-12-05 | — |

## Task Details

### F14-T1 — The interrupter in the night

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/android-platform-integration.md` (audio), `brands.md` (capabilities), `concurrency.md` (detection stream) |
| Status | Done |
| Started | 2026-12-05 |
| Completed | 2026-12-05 |
| Prompt Used | Owner: "go on" after the F14-T1 handover |

**Acceptance Criteria:**
- [x] `:core:domain`: SleepCore's `SnoreInterrupterMode` and `Melody` (built-ins, default, resolve) ported with their tests; `SleepPreferences.interrupterMode` and `melodyID` stored under iOS's keys
- [x] A melody player port and its fake; the recording session plays on `MelodyRequested`, stops on `MelodyStopRequested` or after the mode's play time, pauses capture while it plays and reports start and stop to detection in order (the one ordered stream)
- [x] `:adapter:melodies` (new): the player over the built-in files (iOS's eleven, copied), played from the recording service; preview for the picker. `:adapter:audio` pauses the microphone
- [x] Brand capability: SleepGuard has the interrupter; Lite doesn't (no setting, files or player; checked by the build)
- [x] The prestart's Snore Interrupter row and settings sheet (mode, sound picker with preview, Save/Cancel), and the bedside clock's indicator, as on iOS
- [x] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator: with the interrupter on, injected snoring plays the sound, the microphone pauses, and the night shows the melody gap (not verified: no snore recording; see notes)

**Notes (T1):**
- Verified on the emulator (API 36), sleepguard: the prestart row (mode), the sheet (modes, sound, "Sound enabled", SAVE/Cancel); the picker previewed Cute Cat Meow (Media3 delivered its audio, then released the player) and kept it chosen; SAVE stored `snoreInterrupterMode = fifteenSeconds` and the melody id in DataStore; a night showed "Snore Interrupter is enabled · Mute for session", and Mute hid it. Lite: no row; its release APK has no `melodies/` assets (SleepGuard's has 11).
- Not verified: the melody playing in a night. It needs detected snoring, and there is no real snore recording to stand in for the microphone (F9's open point; YAMNet ignores synthetic snores). The night's path (play, microphone paused, clip closed, gap, stop by length, Stop, Mute, night end, a melody that can't play) is covered by `RecordingSessionMelodyTest`, `NightRecorderTest` and `BedsideClockViewModelTest`.
- As on iOS: samples are ignored while the melody plays (the microphone is paused), so detection's "stop the melody" rule never fires; a timed mode stops at its length, and Always plays until Stop, Mute or the night ends. Each sustained snoring sample asks again, so a melody that can't play retries.
- Deviations from iOS: no "keep the phone unlocked" note (Android plays from the foreground service with the screen off); the mode is a list, not a wheel; media volume and usage (iOS plays at full volume, the preview at 0.8); no haptic nudge; the bedside clock shows the playing card in place of the banner (iOS overlays it).
- Structure: `NightRun` (one night) and `NightSessions` (tonight's session from the stored settings) moved out of `NightRecorder`; `RecordingSettings` and `InterrupterSetup` out of `RecordingSession`, which hands out its `SnoreInterrupter` for Stop and Mute. Kept within detekt's function count and the 200-line limit without changing either.
- Owner accepted the handover (2026-12-05) with these deviations; the snore-triggered night stays unverified until a snore recording is available.
- Sound files: iOS's eleven MP3s in `adapter/melodies/src/main/assets/melodies/`; their names suggest Pixabay (Pixabay Content License). Owner confirms the licences, as for iOS.

### F14-T2 — Recording one's own sound

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/android-platform-integration.md`, `data-layer.md` (files) |
| Status | In Progress |
| Started | 2026-12-05 |
| Completed | — |

**Acceptance Criteria:**
- [ ] SleepCore's `CustomMelodies` rules ported with their tests; recordings stored app-private, named, listed and deletable
- [ ] The picker's Record sheet (up to 10 s, stops by itself, name, save), as on iOS; a recorded sound plays in the night
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator: a recorded sound is chosen and plays

**Notes:**
- iOS sources: SleepGuardShared `SleepCore/Interrupter/`, `SleepMelodies/`, `SleepAudioKit/Melodies/MelodyPlayback.swift`, `SleepGuardContentKit/Interrupter/`; SleepGuard `Services/SnoreInterrupterPlayer.swift`, `Services/CustomMelodyStorage.swift`, `Features/SleepSession/Views/`.
- Owner (2026-12-05): SleepGuard only; full iOS parity; copy iOS's eleven sound files (the owner confirms their licences, as for iOS); two tasks.
