---
date: 2026-12-05
feature: F15
branch: feature/f15/t1-report-sharing
title: Night report and sharing
---

### Completed
- **F14 merged** (#15). **F15 planned** (owner): four tasks (report and sharing, profile, morning briefing, Learn), both brands, Learn in a Custom Tab from a brand URL. Feature branch `feature/f15-learn-briefing-report` pushed.
- **F15-T1:** the night's PDF report, exported from the night detail and shared through the share sheet; an event's clip shared from its row.

### Technical Details
- `:core:domain`: `report/NightReport` (rating, stats, stages, sleep talking, rows, pages), ported with SleepCore's tests. Port `NightReportWriter` (writes the PDF, returns its file name, throws `IOException`); `FakeNightReportWriter` in `:core:testing`.
- `:adapter:report` (new): `ReportAdapters(context, ioDispatcher).writer` → `PdfNightReportWriter` (`PdfDocument` + `Canvas`, US Letter, iOS's colours and text in its own resources) into `cacheDir/reports`, emptied before each report. `ReportLayout.pages` plans the pages; `ReportPainter`, `ReportSections`, `PageCanvas` draw them. Robolectric can't open a `PdfDocument`: tests draw every page onto a bitmap.
- `:feature:nightdetail`: Export PDF report in `BackBar`'s new actions slot (spinner while made, alert on failure; a second tap is ignored); Share on rows whose clip is still on disk. `ShareRequest` is state the route hands to `:app`, then clears.
- `:app`: `FileSharing` (`ACTION_SEND` through a chooser; PDF, `audio/mp4` or `audio/wav`); a non-exported `FileProvider` (`${applicationId}.files`) naming only `cache/reports/` and `files/clips/`, read access granted per share.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/report/*`, `port/NightReportWriter.kt` + tests | Report, ported; writer port |
| `core/testing/…/FakeNightReportWriter.kt` | Fake |
| `adapter/report/**`, `settings.gradle.kts` | New module: the PDF |
| `core/designsystem/…/BackBar.kt` | Actions slot |
| `feature/nightdetail/**` | Export, Share, alert; tests |
| `app/**` | `FileSharing`, `FileProvider`, wiring; tests |

### Architecture Decisions
- **No ADR:** the new adapter module fits the `:adapter:*` row; sharing through `FileProvider` was already the rule.
- **Deviations from iOS** (accepted): the sleep-talking card opens page 2 when page 1 would overflow (iOS's does); "1 event" in the singular; no whole-night recording; a row without a clip has no Share.

### Build Status
- **BUILD SUCCESSFUL**: `./gradlew assemble check`, every brand variant; 673 tests, 0 failures.
- Emulator (API 36): SleepGuard: a 2-page report rendered and reached the share sheet, a clip shared from its row; Lite: its report reached the share sheet.
- Not verified: a real receiving app; clips made by real snoring (placed for the check).

### Suggested Branch
`feature/f15/t1-report-sharing`

### Suggested Commit
`F15-T1 — Night report and sharing`

### Next Session
- F15-T2: the profile (SleepCore's `ProfilePrompt`, storage, the editor sheet, Statistics' prompt card).

### Open Questions
- Should iOS get the same page-2 fix for the sleep-talking card?
- Each brand's Learn URL (T4).
- A real snore recording; the sounds' licences (from F14).
