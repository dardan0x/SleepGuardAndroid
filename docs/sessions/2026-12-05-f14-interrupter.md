---
date: 2026-12-05
feature: F14
branch: feature/f14/t1-interrupter
title: The Snore Interrupter in the night
---

### Completed
- **F14 planned** (owner): SleepGuard only, full iOS parity, iOS's eleven sound files copied, two tasks. Feature branch `feature/f14-snore-interrupter` pushed.
- **F14-T1:** the Snore Interrupter plays a melody on sustained snoring, with the microphone paused, and reports each stop to detection as a melody gap; its settings in the prestart; its banner, Stop and Mute on the bedside clock.

### Technical Details
- `:core:domain`: `SnoreInterrupterMode` (stored values and play lengths as on iOS) and `Melody` (built-ins, default 6, `resolve`), ported with SleepCore's tests. `SleepPreferences.interrupterMode` and `melodyId`.
- Ports: `MelodyPlayer` (`start(melody, loops)` throwing `MelodyPlaybackException`, `awaitEnd`, `stop`, `release`); `AudioCapture.pause`/`resume`. Fakes in `:core:testing`.
- `SnoreInterrupter` (Mutex-guarded, safe from any thread): `play()` pauses capture and starts the player (resumes capture and returns false if it can't); a job in the night's serial scope waits for the end or the mode's length; every stop resumes capture and sends `MelodyDidStop` into detection's one channel. `status: StateFlow<InterrupterStatus>` for the bedside clock.
- `RecordingSession` performs `MelodyRequested` (→ `MelodyDidStart` feedback when it plays) and `MelodyStopRequested`; samples still in flight while it plays are dropped (as on iOS); `stop()` releases the player first.
- `NightRecorder`: `stopMelody()`, `muteMelody()`, `State.Recording.interrupter`. `NightRun` and `NightSessions` split out of it, `RecordingSettings` out of `RecordingSession`, to stay within detekt's function count and the 200-line limit.
- `:adapter:audio`: `Listening` drops buffers while paused; resume clears the classifier window and confidences.
- `:adapter:melodies` (new): `MelodyAdapters(context, mainDispatcher).newPlayer()`, Media3 over `asset:///melodies/<file>.mp3`, media usage and audio focus.
- `:feature:recording`: prestart row, settings sheet (modes, sound, Save/Cancel), sound picker with preview (one player per preview, released when done); the bedside clock's banner and playing card.
- `:app`: `BrandConfiguration.interrupter` (SleepGuard: `MelodyAdapters`; Lite: `null`); `"sleepguardImplementation"(projects.adapter.melodies)`.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/interrupter/*` + tests | Mode and melody, ported |
| `core/domain/…/port/MelodyPlayer.kt`, `AudioCapture.kt` | Player port; capture pause/resume |
| `core/domain/…/recording/SnoreInterrupter.kt`, `RecordingSession.kt`, `NightRecorder.kt`, `NightRun.kt`, `NightSessions.kt`, `RecorderCommand.kt`, `RecordingSettings.kt` + tests | Playing in the night |
| `core/domain/…/settings/SleepPreferences.kt` | Mode and melody |
| `core/testing/…/FakeMelodyPlayer.kt`, `FakeAudioCapture.kt` | Fakes |
| `adapter/audio/**` | Microphone pause |
| `adapter/persistence/…/PreferencesCodec.kt` + test | iOS's keys |
| `adapter/melodies/**`, `settings.gradle.kts` | New module and the eleven sounds |
| `feature/recording/**` | Prestart row, sheet, picker, bedside banner |
| `app/**` | Capability, wiring, brand tests |

### Architecture Decisions
- **"Always" plays until Stop, Mute or the night ends**, as on iOS: the paused microphone gives detection no samples to stop it.
- **No ADR:** the new adapter module fits the existing `:adapter:*` row; capabilities follow brands.md.
- **Deviations from iOS** (accepted): no "keep unlocked" note, a mode list instead of a wheel, media volume, no haptics, the playing card in place of the banner.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`, every brand variant; 608 tests, 0 failures.
- Emulator (API 36): SleepGuard settings, preview and bedside banner checked; Lite has no row and no sound files.
- Not verified: the melody triggered by snoring in a night (no snore recording).

### Suggested Branch
`feature/f14/t1-interrupter`

### Suggested Commit
`F14-T1 — The interrupter in the night`

### Next Session
- F14-T2: recording one's own sound (SleepCore's `CustomMelodies`, storage, the Record sheet, custom sounds in the picker and the night).

### Open Questions
- A real snore recording, to verify the melody in a night on the emulator.
- The eleven sounds' licences (their names suggest Pixabay).
