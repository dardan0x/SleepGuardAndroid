# F14 — Snore Interrupter

The Snore Interrupter in the brands that have it (SleepGuard; not Lite), as on iOS. When snoring is sustained, a sound plays to nudge the sleeper; the microphone pauses while it plays, and the time it played is a melody gap in the night. Modes as on iOS: off, Always (until Stop, Mute or the night's end), or 5/15/30/60 seconds. Eleven built-in sounds (iOS's files) with a preview, and one's own recordings of up to ten seconds. The detection rules (melody requested, minimum play, the breathing delay, the gap) were ported in F9; this feature plays the melody and reports it back.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/interrupter/SnoreInterrupterMode.kt`, `Melody.kt` | SleepCore's modes (stored values, play lengths) and melodies (built-ins, default, resolve) |
| `core/domain/…/interrupter/CustomMelodies.kt`, `MelodyTake.kt`, `InterrupterSounds.kt` | Rules for recordings (limit, ids, file names, "My Sound N"); a take not yet kept; the brand capability (player, recorder, recordings) |
| `core/domain/…/port/MelodyPlayer.kt`, `MelodyRecorder.kt`, `CustomMelodyStore.kt`, `AudioCapture.kt` | Playing, recording a take, keeping recordings; pausing the microphone |
| `core/domain/…/recording/SnoreInterrupter.kt` | Plays on detection's request with capture paused; every stop is reported to detection as a melody gap |
| `core/domain/…/recording/RecordingSession.kt`, `NightRecorder.kt`, `NightRun.kt`, `NightSessions.kt`, `RecordingSettings.kt` | The night: tonight's interrupter from the stored settings and recordings; Stop and Mute |
| `core/domain/…/settings/SleepPreferences.kt`, `adapter/persistence/…/PreferencesCodec.kt` | `interrupterMode`, `melodyId` under iOS's keys |
| `core/testing/` | `FakeMelodyPlayer`, `FakeMelodyRecorder`, `FakeCustomMelodyStore`, `CustomMelodyStoreContract` |
| `adapter/audio/` | The microphone drops buffers while paused |
| `adapter/melodies/` | `MelodyAdapters` (the module's surface); `Media3MelodyPlayer` (built-ins from assets, recordings from files); `AudioRecordMelodyRecorder` and `AacTakeWriter` (AAC in MPEG-4); `FileCustomMelodyStore` and `MelodyIndex` (`filesDir/melodies`, `melodies.json`); the eleven sounds |
| `adapter/persistence/src/main/res/xml/` | `melodies/` excluded from backup and device transfer |
| `feature/recording/` | Prestart row, settings sheet, sound picker with preview, Record page (`RecordMelody*`), bedside banner and playing card |
| `app/…/BrandConfiguration.kt`, `app/src/sleepguard/…/Brand.kt` | `interrupter` capability, or `null` |

## Routes

| Intent | Navigation |
|--------|-----------|
| Snore Interrupter row (prestart) | The settings sheet |
| Sound row | The picker, inside the sheet |
| Record yours | The Record page, inside the sheet; asks for the microphone; closes after SAVE |

## State

- `PrestartUiState.interrupter` (`InterrupterUiState`: mode, melody, recordings) and `InterrupterDraft` (the sheet's choices, choosing a sound, previewing, recording a sound).
- `RecordMelodyUiState`: phase (idle, recording, recorded), length, playing, the next name's number, a problem (not recorded, not saved), saved.
- `BedsideUiState.interrupter` (`InterrupterStatus`: playing melody, muted).

## Ports and use cases

- `MelodyPlayer` and `MelodyRecorder` are stateless towards the app (fakes, no contract); `CustomMelodyStore` is stateful and has a contract run by the fake and the file store.
- No use case: the night coordinates through `SnoreInterrupter`; the screens read the ports.

## Brand differences

- SleepGuard links `:adapter:melodies`; Lite doesn't (no row, sounds, player or files; checked by the build and a test).

## Edge cases

- A melody that can't play: capture resumes; the next sustained snoring asks again.
- A chosen recording deleted or its list unreadable: the default melody (Attention Chime).
- Recording stops by itself at ten seconds; leaving the page discards an unsaved take.
- Microphone denied on the Record page: it says so and offers no recording.

## Differences from iOS

- No "keep the phone unlocked" note (Android plays from the foreground service).
- The mode is a list, not a wheel; media volume and usage; no haptic nudge.
- The bedside clock shows the playing card in place of the banner.
- The Record page replaces the picker inside the sheet (iOS stacks a second sheet).

## Not yet

- A melody played by detected snoring in a real night (no snore recording for the emulator; covered by tests).
- Hearing a recorded take (the emulator's microphone is silent).
- The eleven sounds' licences (Pixabay, as on iOS): the owner confirms them.

## Tasks completed

- F14-T1 — The interrupter in the night (2026-12-05)
- F14-T2 — Recording one's own sound (2026-12-05)
