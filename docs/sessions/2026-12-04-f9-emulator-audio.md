---
date: 2026-12-04
feature: F9
branch: feature/f9/t2-emulator-audio
title: Emulator audio and system-bar icons
---

### Completed
- **F9-T2:** debug builds can hear a WAV file instead of the microphone, so detection can be tried on an emulator; light system-bar icons on the app's dark screens.

### Technical Details
- `PcmSource` in `:adapter:audio`: `MicrophoneSource` (the `AudioRecord` and call-silencing code, moved out of `Listening`) and `WavFileSource` (16 kHz mono 16-bit, looped, paced in real time; walks the WAV's chunks, since macOS writes a `JUNK` chunk before `fmt `).
- `AudioAdapters(microphoneStandIn: File?)`: the debug app passes `files/microphone-stand-in.wav`, used while it exists; the release app passes `null`.
- `enableEdgeToEdge` with dark `SystemBarStyle`s: the app is dark in every brand.

### Files Changed
| File | What Changed |
|------|--------------|
| `adapter/audio/…/PcmSource.kt`, `MicrophoneSource.kt`, `WavFileSource.kt` + test | New: the sound source |
| `adapter/audio/…/Listening.kt`, `AudioRecordCapture.kt`, `AudioAdapters.kt` | Read from a source |
| `app/src/debug|release/…/MicrophoneStandIn.kt`, `Infrastructure.kt` | The stand-in file, debug only |
| `app/…/MainActivity.kt` | Light system-bar icons |
| `docs/emulator-audio.md` | How to make and use the file, or the Mac's microphone |

### Architecture Decisions
- No ADR: a debug-only test aid behind the adapter's factory; the port is unchanged.

### Build Status
- `./gradlew assemble check`: BUILD SUCCESSFUL, every variant. Audio adapter tests 16.
- Emulator: a speech WAV (macOS `say`, 15 s of silence after) gave sleep-talking events, about 13 s each, one per loop. A synthesized snore was not heard as snoring (YAMNet needs real sound). Light icons seen on the bedside clock.
- **Not verified:** snoring detected by sound.

### Suggested Branch
`feature/f9/t2-emulator-audio` → merged into `feature/f9-recording-detection`

### Suggested Commit
`F9-T2 — Emulator audio and system-bar icons`

### Next Session
- Run a real snore recording through the stand-in.
- The owner merges `feature/f9-recording-detection` → `main`; then plan F10 (clip playback).

### Open Questions
- A snore recording to test with (the owner's own, or a freely licensed one).
