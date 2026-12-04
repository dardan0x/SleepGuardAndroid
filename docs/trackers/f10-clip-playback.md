# F10 — Clip playback

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-04 |
| **Completed** | 2026-12-04 |
| **Feature Doc** | [f10-clip-playback.md](../features/f10-clip-playback.md) |

## Summary

A night's event clips, heard as on iOS: tapping an event row opens a player sheet that plays the row's events (a snoring episode's, in order, from its longest; anything else alone) as one timeline. Play/pause, back and forward 15 s, the episode's events to pick from, seeking by tapping the waveform, the clip's waveform, and "enhanced audio" (a band-pass that keeps snoring and a boost to −3 dBFS, applied at playback only; the saved file never changes).

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F10-T1 | Clip playback | Feature | Done | F9-T2 | :core:domain, :core:testing, :adapter:audio, :feature:nightdetail, :app | 2026-12-04 | 2026-12-04 |

## Task Details

### F10-T1 — Clip playback

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/domain-layer.md` (ports), `android-platform-integration.md` (audio focus), `navigation.md` (sheets) |
| Status | Done |
| Started | 2026-12-04 |
| Completed | 2026-12-04 |

**Acceptance Criteria:**
- [x] `:core:domain`: SleepCore's `ClipPlaylist`, `PlaybackEnhancement`/`PlaybackGain` and `WaveformAccumulator` ported with their tests; ports `ClipPlayer` (load, play from an offset for a duration with a finish callback, pause, position, enhanced on/off, interruptions, release) and `ClipWaveformSource`; fakes in `:core:testing`
- [x] `:adapter:audio`: a Media3 ExoPlayer clip player (an `AudioProcessor` for the band-pass and the boost; audio focus, so a call or another app pauses it) and the waveform reader (decodes the clip with `MediaExtractor`/`MediaCodec` into the accumulator); tests for what runs on the JVM (the filter's response, the boost)
- [x] `:feature:nightdetail`: tapping an event row plays it; a `PlayerViewModel` (the iOS one's behaviour: start at the chosen event, auto-advance, stop at the start after the last, seek across and within clips, pause on interruption, a stale waveform dropped) tested with fakes; the player sheet (title by event kind, close, play/pause, back/forward 15 s, the waveform, enhanced toggle, the events to pick from) with Compose tests
- [x] `:app`: the player as a sheet over the night detail (a Navigation 3 scene), wired with a new player per sheet and released when it closes
- [x] Every brand variant assembles; `./gradlew check` green
- [x] Emulator, both brands (partly: no clip recorded from sound, see the notes): a night's clips played, paused, sought, skipped, the next clip after the first, enhanced on and off, the sheet closed and the player freed

**Prompt Used:**
"continue" (F9 merged, pull request #10): plan F10.

**Notes:**
- **Media3 for the player** (`Roadmap.md`): its audio sink takes an `AudioProcessor`, which is where the enhancement goes, so no hand-written decode-and-`AudioTrack` loop. The iOS engine plays "from an offset for a duration"; on Android that is a seek and a player message at the segment's end.
- **Not in F10:** sharing a clip (F15), the night timeline and its banners (later; not playback). No "Show all" events sheet: the Android detail already lists every row.
- **Built (2026-12-04):** the playlist, gain and waveform rules ported with SleepCore's tests; `ClipPlayer` and `ClipWaveformSource` ports. `Media3ClipPlayer` (ExoPlayer 1.11.1) with `EnhancementProcessor` (two biquads, high-pass 80 Hz and low-pass 1.5 kHz, and the boost) in its audio sink; a segment ends with a player message at its end. `ClipDecoder` (MediaExtractor + MediaCodec) reads AAC and WAV for the waveform and the clip's peak. `ClipPlayback` holds the iOS `PlayerViewModel`'s rules; `PlayerViewModel` loads the night by `PlayerKey(nightId, eventId)`, so the sheet survives process death. The sheet is `BottomSheetSceneStrategy` (Navigation 3's recipe) in `:app`.
- **Differences from iOS:** the player header names the event's kind (iOS says "Snoring Event" for every kind). A short audio-focus loss (a notification, a call ringing) ducks or holds playback and ExoPlayer resumes it; a lasting loss or headphones unplugged pause it and report an interruption. The app leaving the screen pauses playback.
- **Manual checks (emulator, API 36, 2026-12-04):** clips placed in the app's clips folder with a recovered night (an AAC clip and a quiet WAV, one episode), since snoring by sound isn't recorded on the emulator yet. SleepGuard: tapping the row opened the sheet on the longer event; it played, then stopped at the start; Play went from the first clip into the second; pause kept the place; tapping a quarter of the waveform moved to 0:03; forward 15 s parked at the end; enhanced off; Close removed the sheet and the app's players were released (`dumpsys audio`). Lite: the sheet in Lite's colours, the no-audio card for a sample night. **Not checked:** what it sounds like (nobody listened; the filter and boost are checked by unit tests), and a call or another app taking audio focus.
- **Clips today:** sleep-talking events have no clip on iOS (only snoring records one); so a night from the speech stand-in has nothing to play. The emulator check needs a snoring event: a real snore recording through the stand-in, or a clip written into a test night by the debug seed.
