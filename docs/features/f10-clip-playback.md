# F10 — Clip playback

A night's event clips, heard as on iOS: tapping an event row opens a player sheet over the night detail. A snoring row plays its episode's events in order, starting at the longest; any other row plays alone. Play/pause, back and forward 15 s, the clip's waveform to tap and seek, the events to pick from, and "enhanced audio": a band-pass (80 Hz–1.5 kHz) and a boost to −3 dBFS, applied at playback only.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/playback/` | SleepCore's `ClipPlaylist`, `PlaybackEnhancement`/`PlaybackGain`, `WaveformAccumulator`, ported with their tests |
| `core/domain/…/port/ClipPlayer.kt`, `ClipWaveformSource.kt` | The new ports, and `ClipPlaybackException` |
| `core/testing/` | `FakeClipPlayer`, `FakeClipWaveformSource` |
| `adapter/audio/…/Media3ClipPlayer.kt` | ExoPlayer (Media3 1.11.1): load, play a segment, pause, audio focus and noisy headphones as interruptions |
| `adapter/audio/…/EnhancementProcessor.kt`, `Biquad.kt` | The band-pass and boost in the player's audio sink; off is bit-exact |
| `adapter/audio/…/ClipDecoder.kt`, `DecoderWaveformSource.kt` | `MediaExtractor` + `MediaCodec` decode for the waveform and the clip's peak |
| `adapter/audio/…/AudioAdapters.kt` | `newClipPlayer()` and `waveforms` |
| `feature/nightdetail/…/PlayerViewModel.kt`, `ClipPlayback.kt`, `PlayerUiState.kt` | The player's state and the iOS player's rules |
| `feature/nightdetail/…/PlayerRoute.kt`, `PlayerScreen.kt`, `PlayerCard.kt`, `ClipWaveform.kt`, `PlayerParts.kt` | The sheet's UI |
| `feature/nightdetail/…/EventRows.kt`, `NightDetailScreen.kt`, `NightDetailRoute.kt` | Event rows are tappable |
| `app/…/navigation/BottomSheetSceneStrategy.kt` | Navigation 3 bottom-sheet scene |
| `app/…/navigation/Keys.kt`, `AppNavDisplay.kt`, `AppGraph.kt`, `Infrastructure.kt` | `PlayerKey`, the entry and wiring |

## Routes

| Intent | Navigation |
|--------|-----------|
| Tap an event row (night detail) | Push `PlayerKey(nightId, eventId)`, shown as a sheet over the night |
| Close, swipe down, Back | Pop the sheet; the player is released |

## State

- `PlayerViewModel(nightId, eventId, …)`: `Loading`, `NotFound`, `Loaded(kind, clips, playback)`. It loads the night by id, so the sheet survives process death. A new `ClipPlayer` per sheet, released in `onCleared`.
- `ClipPlayback`: the playlist, a 100 ms position tick, auto-advance, stop at the start after the last clip; the waveform is read beside playback and a stale one dropped.
- The app leaving the screen (`ON_STOP`) pauses.

## Ports and use cases

- `ClipPlayer`: `load(fileName)` returns the length; `play(offset, length, onFinish)`, `pause`, `position`, `isEnhanced`, `onInterruption`, `release`. Throws `ClipPlaybackException`.
- `ClipWaveformSource`: `waveform(fileName, length)`, 300 points.
- No use case: the ViewModel reads the night through the existing repository port.

## Brand differences

None in behaviour. Colours come from the brand's palette.

## Edge cases

- An event without a clip, or a missing file: "Audio Unavailable" card.
- A short audio-focus loss ducks or holds playback and resumes; a lasting loss or unplugged headphones pause and report an interruption.
- Forward 15 s past the end parks at the end, paused.

## Differences from iOS

- The header names the event's kind (iOS: "Snoring Event" for all).
- No "Show all" events sheet: the Android night detail lists every event already.

## Not yet

- Heard by ear: the filter and boost are checked by unit tests only.
- A clip recorded from real snoring (needs a snore recording through the stand-in).
- Sharing a clip (F15).

## Tasks completed

- F10-T1 — Clip playback (2026-12-04)
