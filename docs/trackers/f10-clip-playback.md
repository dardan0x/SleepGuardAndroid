# F10 — Clip playback

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-04 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

A night's event clips, heard as on iOS: Play on an event row (and on the events list behind "Show all") opens a player sheet that plays the night's events one after another as one timeline, from the chosen event. Play/pause, previous and next, seeking across the night or within a clip, the clip's waveform, and "enhanced audio" (a band-pass that keeps snoring and a boost to −3 dBFS, applied at playback only; the saved file never changes).

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F10-T1 | Clip playback | Feature | In Progress | F9-T2 | :core:domain, :adapter:audio, :core:designsystem, :feature:nightdetail, :app | 2026-12-04 | — |

## Task Details

### F10-T1 — Clip playback

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/domain-layer.md` (ports), `android-platform-integration.md` (audio focus), `navigation.md` (sheets) |
| Status | In Progress |
| Started | 2026-12-04 |
| Completed | — |

**Acceptance Criteria:**
- [ ] `:core:domain`: SleepCore's `ClipPlaylist`, `PlaybackEnhancement`/`PlaybackGain` and `WaveformAccumulator` ported with their tests; ports `ClipPlayer` (load, play from an offset for a duration with a finish callback, pause, position, enhanced on/off, interruptions, release) and `ClipWaveformSource`; fakes in `:core:testing`
- [ ] `:adapter:audio`: a Media3 ExoPlayer clip player (an `AudioProcessor` for the band-pass and the boost; audio focus, so a call or another app pauses it) and the waveform reader (decodes the clip with `MediaExtractor`/`MediaCodec` into the accumulator); tests for what runs on the JVM (the filter's response, the boost)
- [ ] `:feature:nightdetail`: Play on each event row with a clip; "Show all" opens the events list (every row under the filter) with Play; a `PlayerViewModel` (the iOS one's behaviour: start at the chosen event, auto-advance, stop at the start after the last, seek across and within clips, pause on interruption, a stale waveform dropped) tested with fakes; the player sheet (title by event kind, close, play/pause, previous/next, timeline, waveform, enhanced toggle) with Compose tests
- [ ] `:app`: the player and the events list as sheets over the night detail, wired with a new player per sheet and released when it closes
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Emulator, both brands: a night recorded from the stand-in WAV (sleep talking), then its clip played, paused, sought, next/previous, enhanced on and off

**Prompt Used:**
"continue" (F9 merged, pull request #10): plan F10.

**Notes:**
- **Media3 for the player** (`Roadmap.md`): its audio sink takes an `AudioProcessor`, which is where the enhancement goes, so no hand-written decode-and-`AudioTrack` loop. The iOS engine plays "from an offset for a duration"; on Android that is a seek and a stop at the duration's end, watched by the position tick.
- **Not in F10:** sharing a clip (F15), the night timeline and its banners (later; not playback).
- **Clips today:** sleep-talking events have no clip on iOS (only snoring records one); so a night from the speech stand-in has nothing to play. The emulator check needs a snoring event: a real snore recording through the stand-in, or a clip written into a test night by the debug seed.
