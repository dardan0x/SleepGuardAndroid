# F9 — Recording and detection

A night, start to finish: Start (microphone and notification permission, an optional start delay), a bedside clock while the night records in a foreground service, Stop, then a summary to save or discard. Underneath: capture with `AudioRecord`, YAMNet on LiteRT for snore and speech confidences, SleepCore's detection ported rule for rule, clips per event, and checkpoints so a killed night is offered again at the next launch.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/detection/` | SleepCore's live detection, ported with its tests and four replays with golden transcripts: `AudioLevels`, `SampleDecimator`, `SnoreClassifier`/`SpeechClassifier` presets, `LiveSampleClassifier`, `DetectionStateMachine` (with `OpenSnoreEvent`, `SpeechEvents`, `DetectionTiming`), `DetectionEngine` |
| `core/domain/…/recording/` | `CaptureEvent`/`CaptureSample`, `RecordingDraft`, `RecordingSession` (with `EventClips` and `CheckpointWriter`), `NightRecorder`, `RecordingDelay` |
| `core/domain/…/port/AudioCapture.kt`, `RecordingCheckpointStore.kt` | The new ports |
| `core/domain/…/usecase/` | `RecoverInterruptedNightUseCase`, `DiscardRecordingUseCase`; `CommitNightUseCase` clears the checkpoint after saving |
| `core/testing/` | `FakeAudioCapture`, `FakeRecordingCheckpointStore`, `RecordingCheckpointStoreContract` |
| `adapter/audio/` | New: `AudioRecord` capture at 16 kHz, YAMNet on LiteRT, WAV clips, AAC compression, interruptions; `AudioAdapters` is its public surface; the model and `MODEL.md` |
| `adapter/persistence/…/files/` | `FileCheckpointStore` (one atomic file in the no-backup folder) and `CheckpointCodec` |
| `feature/recording/` | New: prestart, countdown, bedside clock and summary, with ViewModels, strings and tests |
| `feature/statistics/` | Start Recording on the empty dashboard |
| `app/…/recording/` | `RecordingService` (foreground, type `microphone`) and its notification |
| `app/…/navigation/` | `PrestartKey`, the `start` link, `RecordingFlow` (the night's screens) |
| `app/…/MainActivity.kt`, `SleepGuardApplication.kt`, `AppGraph.kt`, `Infrastructure.kt` | The night replaces the tabs while under way and holds links; recovery at launch; wiring |

## Routes

| Intent | Navigation |
|--------|-----------|
| Start Recording (empty dashboard) | Push the prestart on Statistics |
| `<scheme>://start` | Statistics tab: the dashboard, then the prestart. A link never starts a night |
| Start (permissions granted, charging or "Start Anyway") | Pop the prestart; begin the night; start the service |
| Cancel (prestart) | Pop |
| Open Settings (microphone alert) | The app's system settings page |
| The night waiting / recording / finished | Countdown / bedside clock / summary, in place of the tabs, chosen from `NightRecorder.state` |
| Save or Discard (summary), Stop Anyway, a start failure acknowledged | The night ends; the tabs come back, and a held link opens |

## State

- `NightRecorder` (process-wide, in `AppGraph`): `Idle`, `Waiting(target)`, `Recording(start, phase, snapshot)` with phases starting, listening, failed, stopping; `Finished(night)`. Intents arrive as commands on one channel; `run(scope)` performs them in order in the service's scope.
- `RecordingSession`: confined to one serial dispatcher; one channel into the engine; outputs performed in order; checkpoints latest-wins, at the first sample, every 2 minutes and on each saved event.
- Screens: `PrestartViewModel` (delay, permission request, alert, start), `CountdownViewModel` and `BedsideClockViewModel` (the recorder's state and a 1 s tick), `SessionSummaryViewModel` (save, discard, alerts).

## Ports and use cases

- `AudioCapture`: start (a hot flow of samples and interruptions), clips (start, close, compress, discard), stop. Throws `AudioCaptureException`.
- `RecordingCheckpointStore`: save (throws; the previous checkpoint stays), load (`null` if none or unreadable), clear. Contract shared by the fake and the file store.
- `RecoverInterruptedNightUseCase`: a checkpoint with events is offered; without events it is cleared.
- `DiscardRecordingUseCase`: clips first, then the checkpoint.

## Brand differences

None in behaviour: both brands record the same way. Colours come from the brand's palette; the microphone alert names the app.

## Edge cases

- Stop before 30 minutes asks first; Stop Anyway discards the night and its clips.
- The microphone doesn't start (held by another app, no permission, the system refuses the service): an alert, then the tabs.
- A call silences capture: an interruption gap the score leaves out, shown on the summary.
- The process dies: the service isn't restarted; the next launch offers the night if it has events.
- A checkpoint write fails: the night goes on; the previous checkpoint stays.
- A link while a night is under way waits until it ends.

## Not yet

- Snoring detected by sound: sleep talking was, on the emulator from a WAV file (`docs/emulator-audio.md`); snoring needs a real recording. Calibration of YAMNet's thresholds and battery cost need a phone.
- The start delay isn't remembered (F11); no timeline, melody or low-battery banners on the summary (F10, F14); no Snore Interrupter (F14).

## Tasks completed

- F9-T1 — Recording and detection (2026-12-03)
- F9-T2 — Emulator audio and system-bar icons (2026-12-04)
