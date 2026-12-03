# F9 — Recording and detection

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-03 |
| **Completed** | 2026-12-03 |
| **Feature Doc** | [f9-recording-detection.md](../features/f9-recording-detection.md) |

## Summary

A night, start to finish, as on iOS: Start (microphone and notification permission, an optional start delay), a bedside clock while the night records in a foreground service, Stop, then a summary to save or discard. Underneath: capture with `AudioRecord`, YAMNet on LiteRT for snore and speech confidences, SleepCore's detection ported exactly (decimation to 20 Hz, the classifier presets, the state machine, the engine's one ordered stream), clips per event, checkpoints so a killed night is offered again at the next launch.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F9-T1 | Recording and detection | Feature | Done | F4-T2 | :core:domain, :adapter:audio, :adapter:persistence, :feature:recording, :app | 2026-12-03 | 2026-12-03 |
| F9-T2 | Emulator audio: a WAV file as the microphone (debug), light system-bar icons | Fix | Done | F9-T1 | :adapter:audio, :app | 2026-12-03 | 2026-12-04 |

## Task Details

### F9-T1 — Recording and detection

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/concurrency.md` (detection pipeline), `android-platform-integration.md` (foreground service, interruptions, classifier), `domain-layer.md`, `data-layer.md`, `navigation.md` |
| Status | Done |
| Started | 2026-12-03 |
| Completed | 2026-12-03 |

**Acceptance Criteria:**
- [x] `:core:domain`: SleepCore's detection ported with its tests and the four replay fixtures and their goldens (`AudioLevels`, `CaptureEvent`/`CaptureSample`, `SampleDecimator`, `SnoreClassifier` and `SpeechClassifier` presets, `LiveSampleClassifier`, `DetectionState`, `DetectionStateMachine`, `DetectionEngine`, `RecordingDelay`); `RecordingGap` helpers if missing
- [x] `:core:domain`: ports `AudioCapture` and `RecordingCheckpointStore`; `RecordingDraft`, `LiveSnapshot`, `RecordingSession` (one ordered channel into the engine; outputs performed in order; compression and disk writes beside it; latest-wins checkpoint writer; checkpoint at least every 2 min and on each event); `RecoverInterruptedNightUseCase`, `DiscardRecordingUseCase`; fakes and a checkpoint-store contract in `:core:testing`; `RecordingSessionTest` ported
- [x] `:adapter:audio` (new): `AudioRecord` capture (16 kHz mono), RMS and peak dBFS per buffer, YAMNet on LiteRT for snore and speech confidences (labels mapped as iOS's `SoundClassLabels`, YAMNet's names), clip writing per event, AAC compression beside detection, interruptions from `isClientSilenced`; a public factory, everything else internal; tests for what runs on the JVM (levels, label mapping, window assembly, clip naming)
- [x] `:adapter:persistence`: the checkpoint store (one file, written atomically), passing the contract
- [x] `:feature:recording` (new): prestart (permissions, start delay, charging note), countdown, bedside clock (time, live state, event count, Stop with the early-stop alert), summary (save, discard, too short); ViewModels with fakes and a fixed clock; Compose tests
- [x] `:app`: a foreground service of type `microphone` owning the session (notification, started while visible), the night in the app scope so screens observe it, launch recovery offering the summary, deep links held while a night records, `<scheme>://start`, Start Recording on the empty dashboard; manifest permissions; navigator and Activity tests
- [x] Every brand variant assembles; `./gradlew check` green; module boundaries and source rules hold for the new modules
- [ ] Emulator (partly: the flow on both brands, not detection by sound; see the notes): both brands record a short night through the Mac's microphone (host audio), with the notification, Stop, the summary, Save, and the night in History; a killed night offered at the next launch

**Prompt Used:**
"continue" (F4 JDK 21 merged): plan F9. Owner's decisions: YAMNet on LiteRT as the classifier; no Android phone for now (verification on tests and the emulator).

**Notes:**
- **Decisions (owner, 2026-12-03):** YAMNet on LiteRT (open decision 9 of the plan). No phone now, so calibration and a full night stay open.
- **Calibration:** the detection rules port exactly, but YAMNet's confidences are not Apple's. F9 starts from SleepCore's Medium preset, marked uncalibrated; "same sound → same events" holds per platform only after nights recorded on a phone are replayed. The raw sample log (iOS's `RawLog`, behind "preserve raw audio") is what calibration needs: it comes with Settings (F11) or the first phone nights, whichever is first.
- **Not in F9, as planned:** sensitivity and sleep-talking settings (F11: Medium and on until then), Snore Interrupter (F14), Health Connect (F13), clip playback (F10), battery-optimisation guidance (F12).
- **Built (2026-12-03):** the night's steps live in `NightRecorder` (`:core:domain`), held by `AppGraph` for the process and run by `RecordingService` (ADR 0013, local); the app shows countdown, bedside clock or summary from its state, outside the tabs. Prestart is a screen on the Statistics tab (empty dashboard's Start Recording, `<scheme>://start`).
- **Differences from iOS, for later features:** the start delay isn't remembered between nights (F11, with the other preferences); the summary has no timeline and no melody or low-battery banners (F10, F14, and the battery watch); the bedside clock has no melody controls (F14). Spectral score is 0 as on iOS outside its raw-audio log.
- **Manual checks (emulator, API 36, arm64, 2026-12-03):**
  - SleepGuard: `sleepguard://start` opens the prestart; Start asks for the microphone; the bedside clock records in a foreground service of type `microphone` (0x80) with its notification; LiteRT loads YAMNet (XNNPACK on the CPU). Stop at 5 min asks first, and Stop Anyway discards the night (service stopped, checkpoint cleared). A 30-minute night stopped, summarised, saved, and listed in Sessions.
  - Lite: the same start, in Lite's colours; the process killed mid-night; with an event added to its checkpoint by hand, the next launch offered the night on the summary, Save put it in Sessions ("40 mins • 1 event"), and a later launch offered nothing.
  - **Not checked:** detection by sound. The emulator's microphone delivers digital silence from this Mac (−200 dBFS) even with host audio allowed, most likely because macOS hasn't given it microphone access; so no event came from real audio, and the recovered night's event was edited into the checkpoint. Detection is checked by the ported tests and the four replays.
  - Seen: the bedside clock's status-bar icons are dark on the dark background (edge-to-edge without light icons); left for a follow-up.
- **Model file:** the YAMNet `.tflite` (about 4 MB, Apache 2.0) is committed under `:adapter:audio`'s assets with its source and licence noted; nothing is downloaded at build time.
