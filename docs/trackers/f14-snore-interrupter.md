# F14 — Snore Interrupter

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-05 |
| **Completed** | 2026-12-05 |
| **Feature Doc** | [f14-snore-interrupter.md](../features/f14-snore-interrupter.md) |

## Summary

The Snore Interrupter, as on iOS: when snoring is sustained, a sound plays to nudge the sleeper; the microphone pauses while it plays, and the time it played is a melody gap in the night. Modes as on iOS: off, until snoring stops, or 5/15/30/60 seconds. Eleven built-in sounds (iOS's files) with a preview, and up to ten seconds of one's own recording. A brand capability: SleepGuard has it; Lite has no setting, sounds or player, and doesn't ship the files. The detection rules (melody requested, minimum play, the breathing delay after it, the gap) were ported in F9; this feature plays the melody and reports it back.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F14-T1 | The interrupter in the night | Feature | Done | F13-T2 | :core:domain, :adapter:audio, :adapter:persistence, :adapter:melodies, :feature:recording, :app | 2026-12-05 | 2026-12-05 |
| F14-T2 | Recording one's own sound | Feature | Done | F14-T1 | :core:domain, :adapter:melodies, :adapter:persistence, :feature:recording, :app | 2026-12-05 | 2026-12-05 |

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
| Status | Done |
| Started | 2026-12-05 |
| Completed | 2026-12-05 |
| Prompt Used | Owner: "go on" after the F14-T2 handover |

**Acceptance Criteria:**
- [x] SleepCore's `CustomMelodies` rules ported with their tests; recordings stored app-private, named, listed and deletable
- [x] The picker's Record sheet (up to 10 s, stops by itself, name, save), as on iOS; a recorded sound plays in the night
- [x] Every brand variant assembles; `./gradlew check` green
- [x] Emulator: a recorded sound is chosen and plays (recorded, played back, kept, chosen, stored, deleted; in a night only through tests, see notes)

**Notes (T2):**
- Domain: `CustomMelodies` (limit 10 s, ids from 100, `custom_<id>.m4a`, "My Sound N" number) with SleepCore's expected values; `MelodyTake` (a take not yet kept, played back as a melody); ports `MelodyRecorder` (a cold flow of the take's length, ending at the limit or when cancelled) and `CustomMelodyStore` (observe, keep, delete) with fakes and a contract (SleepGuardShared's `MelodyFilesTests`), run by the fake and the file adapter. `InterrupterSounds` bundles the player factory, the recorder factory and the store for the brand capability; the night resolves the stored id against the recordings (unreadable: the default melody).
- `:adapter:melodies`: `AudioRecordMelodyRecorder` (44.1 kHz mono from the microphone) encodes AAC into MPEG-4 with `MediaCodec` and `MediaMuxer` (`AacTakeWriter`); `MediaRecorder` was avoided because its API 30 constructor is deprecated and warnings are errors. `FileCustomMelodyStore` keeps the files and `melodies.json` (iOS's keys) in `filesDir/melodies`; an unreadable list is empty, as on iOS. The player plays recordings from that folder.
- Screens: the picker's "Record yours" row, recordings before the built-ins with Delete (deleting the chosen one chooses the default); the Record page (`RecordMelodyViewModel`, own route, asks for the microphone) with the time, Record/Stop, Play, SAVE and Re-record, and a message when recording or saving fails. The sheet and the bedside clock name a recording by its name.
- Backup: `melodies/` is excluded from cloud backup and device transfer with the clips (one's own voice stays on the phone). The rules live in `:adapter:persistence`, the app's one set; a test on each side checks the folder name.
- Verified on the emulator (API 36), sleepguard: Record page; a 2.4 s take recorded (valid AAC in MPEG-4, 44.1 kHz mono, checked with `afinfo`), played back, kept as "My Sound 1" (`custom_100.m4a`, `melodies.json` with `nextID` 101); chosen and previewed; the sheet named it; SAVE stored melody id 100; Delete removed the file and the entry and chose Attention Chime. The emulator microphone runs with `-no-audio`, so the take was silence: not heard by ear.
- Not verified: a recording played by detected snoring in a night (same gap as T1); covered by `NightRecorderTest`.
- Deviations from iOS: the Record page replaces the picker inside the sheet (iOS stacks a second sheet); its name is "My Sound N" with no rename, as on iOS.
- Owner accepted the handover (2026-12-05): recordings excluded from backup, MediaCodec/MediaMuxer in place of `MediaRecorder`, the Record page inside the sheet.

**Notes:**
- iOS sources: SleepGuardShared `SleepCore/Interrupter/`, `SleepMelodies/`, `SleepAudioKit/Melodies/MelodyPlayback.swift`, `SleepGuardContentKit/Interrupter/`; SleepGuard `Services/SnoreInterrupterPlayer.swift`, `Services/CustomMelodyStorage.swift`, `Features/SleepSession/Views/`.
- Owner (2026-12-05): SleepGuard only; full iOS parity; copy iOS's eleven sound files (the owner confirms their licences, as for iOS); two tasks.
