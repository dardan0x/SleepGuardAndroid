---
date: 2026-12-04
feature: F10
branch: feature/f10/t1-clip-playback
title: Clip playback
---

### Completed
- **F10-T1:** tapping an event row opens a player sheet that plays the row's events (a snoring episode's, from its longest) with 15 s skips, waveform seek, the events to pick from, and enhanced audio.

### Technical Details
- Media3 1.11.1 ExoPlayer with a custom `DefaultRenderersFactory` whose audio sink carries `EnhancementProcessor` (two RBJ biquads and the boost). A segment ends with a `PlayerMessage` at its end position.
- Audio focus through `setAudioAttributes(…, true)`; an interruption is a play-when-ready change for focus loss or noisy headphones.
- The waveform and the clip's peak come from a `MediaExtractor` + `MediaCodec` decode on the IO dispatcher.
- The sheet is a Navigation 3 `OverlayScene` (`BottomSheetSceneStrategy`), chosen by the entry's metadata; lint requires the scene's `equals`/`hashCode`.
- A row plays `SnoringEpisodes.playbackEvents`: the whole episode only from its representative event, as on iOS.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/playback/`, `port/ClipPlayer.kt`, `port/ClipWaveformSource.kt` + tests | New: playlist, gain, waveform rules; the ports |
| `core/testing/FakeClipPlayer.kt`, `FakeClipWaveformSource.kt` | New fakes |
| `adapter/audio/…/Media3ClipPlayer.kt`, `EnhancementProcessor.kt`, `Biquad.kt`, `ClipDecoder.kt`, `DecoderWaveformSource.kt` + test | New: the player and the decoder |
| `adapter/audio/…/AudioAdapters.kt`, `build.gradle.kts`, `gradle/libs.versions.toml` | Media3; factory surface |
| `feature/nightdetail/…/Player*.kt`, `ClipPlayback.kt`, `ClipWaveform.kt`, drawables, strings + tests | New: the player sheet |
| `feature/nightdetail/…/EventRows.kt`, `NightDetailScreen.kt`, `NightDetailRoute.kt` | Rows open the player |
| `app/…/navigation/BottomSheetSceneStrategy.kt`, `Keys.kt`, `AppNavDisplay.kt`, `AppGraph.kt`, `Infrastructure.kt` + tests | The sheet and wiring |

### Architecture Decisions
- No ADR: two new ports behind the existing audio adapter; the sheet follows Navigation 3's documented recipe.

### Build Status
- `./gradlew assemble check`: BUILD SUCCESSFUL, every variant. Tests: domain 234, audio 19, night detail 23, app 17 per brand; no failures.
- Emulator (API 36), clips placed with a recovered night: both brands' sheet; play, stop at the start, auto-advance, pause, waveform seek, forward 15 s, enhanced off, Close releases the player; Lite's no-audio card.
- **Not verified:** listening to the audio or the enhancement; a call taking audio focus; a clip recorded from real snoring.

### Suggested Branch
`feature/f10/t1-clip-playback` → merged into `feature/f10-clip-playback`

### Suggested Commit
`F10-T1 — Clip playback`

### Next Session
- The owner merges `feature/f10-clip-playback` → `main`; then plan F11 (settings and storage limits).

### Open Questions
- A snore recording to test detection and playback end to end.
