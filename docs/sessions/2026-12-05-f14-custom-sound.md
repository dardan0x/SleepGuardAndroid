---
date: 2026-12-05
feature: F14
branch: feature/f14/t2-custom-sound
title: Recording one's own sound
---

### Completed
- **F14-T2:** one's own sounds for the Snore Interrupter: record up to ten seconds, play back, keep as "My Sound N", choose it in the picker, delete it; the night plays it. F14 done.

### Technical Details
- `:core:domain`: SleepCore's `CustomMelodies` (limit 10 s, ids from 100, `custom_<id>.m4a`, name number) ported with its tests; `MelodyTake`; ports `MelodyRecorder` (a cold flow of the take's length) and `CustomMelodyStore` (observe, keep, delete); `InterrupterSounds` as the brand capability. `NightSessions` resolves the chosen id against the recordings, falling back to the default.
- `:core:testing`: `FakeMelodyRecorder`, `FakeCustomMelodyStore`, `CustomMelodyStoreContract` (iOS's storage tests).
- `:adapter:melodies`: `AudioRecordMelodyRecorder` (44.1 kHz mono) with `AacTakeWriter` (MediaCodec AAC-LC, MediaMuxer MPEG-4); `FileCustomMelodyStore` and `MelodyIndex` (`filesDir/melodies`, `melodies.json` with iOS's keys, AtomicFile); the player plays recordings; the module declares `RECORD_AUDIO`.
- `:adapter:persistence`: backup and data-extraction rules exclude `melodies/`.
- `:feature:recording`: the picker's Record row and recordings with Delete; the Record page (`RecordMelodyViewModel`, `Route`, `Screen`, `UiState`); `MelodyPreview` shared by the picker and the page; `SheetButtons` split out.
- `:app`: `BrandConfiguration.interrupter` returns `InterrupterSounds`; `AppGraph.recordMelodyViewModel`.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/interrupter/CustomMelodies.kt`, `MelodyTake.kt`, `InterrupterSounds.kt` + tests | Recordings' rules, ported |
| `core/domain/…/port/MelodyRecorder.kt`, `CustomMelodyStore.kt` | New ports |
| `core/domain/…/recording/SnoreInterrupter.kt`, `NightSessions.kt`, `NightRecorder.kt` + tests | The night plays one's recording |
| `core/testing/**` | Fakes and the store contract |
| `adapter/melodies/**` | Recorder, encoder, store, player, manifest, tests |
| `adapter/persistence/src/main/res/xml/*`, `BackupRulesTest.kt` | `melodies/` excluded from backup |
| `feature/recording/**` | Picker, Record page, preview, strings, icons, tests |
| `app/**` | Capability and wiring, tests |
| `docs/**` | Trackers, feature doc, roadmap |

### Architecture Decisions
- **MediaCodec and MediaMuxer, not MediaRecorder:** `MediaRecorder(Context)` would do, but its older constructor is deprecated on API 30 and warnings are errors; no suppression.
- **Recordings stay on the phone:** excluded from backup and device transfer, like clips (one's own voice). A new phone starts without them and plays the default.
- **No ADR:** no boundary or rule changed; the capability grew within `:adapter:melodies`.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`, every brand variant; 646 tests, 0 failures.
- Emulator (API 36), SleepGuard: recorded a 2.4 s take (valid AAC, mono, 44.1 kHz), played it back, kept it as "My Sound 1", chose and previewed it, saved melody id 100, deleted it (back to Attention Chime).
- Not verified: hearing the take (silent emulator microphone); a recording played by detected snoring in a night (no snore recording; covered by tests). Lite not rerun on the emulator (build and capability tests pass).

### Suggested Branch
`feature/f14/t2-custom-sound`

### Suggested Commit
`F14-T2 — Recording one's own sound`

### Next Session
- Owner merges F14's pull request into `main`; then plan F15 (Learn, morning briefing, report and sharing).

### Open Questions
- A real snore recording, to verify the melody in a night on the emulator.
- The eleven sounds' licences (Pixabay).
