# F15 — Learn, morning briefing, report and sharing

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-05 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

The rest of iOS's SleepGuard, in both brands. A night's PDF report and its clips are shared from the night detail through the system share sheet. A profile (name, sleep goal and the rest of iOS's fields) is edited in a sheet, and Statistics asks for it with iOS's prompt card. The morning briefing opens once per new night: a greeting, the night against the week, an insight, and the survey that keeps a lifestyle log. The Learn tab opens the brand's Learn page in a Custom Tab.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F15-T1 | Night report and sharing | Feature | Done | F14 | :core:domain, :adapter:*, :feature:nightdetail, :app | 2026-12-05 | 2026-12-05 |
| F15-T2 | Profile and its prompt | Feature | In Progress | F15-T1 | :core:domain, :adapter:persistence, :feature:*, :app | 2026-12-05 | — |
| F15-T3 | Morning briefing | Feature | Backlog | F15-T2 | :core:domain, :adapter:persistence, :feature:*, :app | — | — |
| F15-T4 | Learn tab | Feature | Backlog | F15-T1 | :feature:*, :app | — | — |

## Task Details

### F15-T1 — Night report and sharing

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/android-platform-integration.md` (sharing), `security-and-privacy.md` (FileProvider) |
| Status | Done |
| Started | 2026-12-05 |
| Completed | 2026-12-05 |
| Prompt Used | "go on" after the F15-T1 handover |

**Acceptance Criteria:**
- [x] SleepCore's `NightReport` (rating, stats, stages, sleep talking, rows, pages) ported with its tests
- [x] The night's PDF report drawn as on iOS (SleepGuard's pages and sections) and shared through the share sheet, with progress while it is made
- [x] An event's clip shared from the night detail through `FileProvider`, started by the user
- [x] Both brands; every brand variant assembles; `./gradlew check` green
- [x] Emulator: a report reaches the share sheet and its pages render; a clip reaches the share sheet

**Notes (T1):**
- Domain: `report/NightReport` (SleepCore's, with `NightReportTests` ported); port `NightReportWriter` (writes the PDF, returns its file name) and `FakeNightReportWriter`. Stateless towards the app: no contract.
- `:adapter:report` (new, both brands): `ReportAdapters` → `PdfNightReportWriter` draws with `PdfDocument` and `Canvas` (US Letter, iOS's printed colours, sizes and text) into `cacheDir/reports`, which holds only the latest report; the title and file name take the app's label ("SleepGuard Lite" in Lite). `ReportLayout.pages` plans the pages. Robolectric can't open a `PdfDocument`, so tests cover the plan, the text, the naming and folder, and draw every page onto a bitmap; the PDF itself was checked on the emulator.
- Night detail: Export PDF report in the top bar (a spinner while it is made; a "Couldn't Create Report" alert on failure); Share on each row whose clip is still on disk (storage limits sweep clips and keep rows). The request to share is state the route hands to `:app`, then clears. `BackBar` gained an actions slot.
- `:app`: `FileSharing` sends `ACTION_SEND` through a chooser, via a non-exported `FileProvider` (`${applicationId}.files`) that names only `cache/reports/` and `files/clips/`, with read access granted per share; a file gone since the screen offered it shares nothing. Tested under Robolectric (one test for both folders: `FileProvider` caches its roots for the process).
- Verified on the emulator (API 36): SleepGuard: a night with stages and sleep talking: Export made `SleepGuard-2026-12-03.pdf` (2 pages, rendered and read: header, score card, stats, stages; page 2 sleep talking and the events table) and opened the share sheet; snoring rows with clips (placed for the check) showed Share and sent the `.m4a`; rows without a clip had none. Lite: `SleepGuard Lite-2026-12-03.pdf` reached the share sheet.
- Deviations from iOS: when stages and sleep talking leave the first page too tall (iOS's report overflows there), the sleep-talking card opens page 2; "1 event" in the singular; no whole-night recording to share (Android keeps clips only); a row without a clip has no Share (iOS cuts one from the whole-night file).
- Not verified: a real receiving app (Gmail, Drive); clips made by real snoring (placed for the check).
- Open (owner): whether iOS should get the same page-2 fix for the sleep-talking card.

### F15-T2 — Profile and its prompt

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/data-layer.md`, `presentation-layer.md` |
| Status | In Progress |
| Started | 2026-12-05 |

**Acceptance Criteria:**
- [ ] The profile as on iOS (fields, completion) stored on the device; SleepCore's `ProfilePrompt` ported with its tests
- [ ] The profile editor sheet, from Settings and from the prompt card on Statistics (dismissals as on iOS)
- [ ] Both brands; every brand variant assembles; `./gradlew check` green; emulator checked

### F15-T3 — Morning briefing

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/domain-layer.md`, `presentation-layer.md` |
| Status | Backlog |

**Acceptance Criteria:**
- [ ] SleepCore's `Briefing`, `BriefingEngine`, `BriefingSchedule` and `LifestyleLog` ported with their tests
- [ ] The briefing sheet opens once per new night, as on iOS (greeting, headline, stats, insight, trend quote, profile nudge, survey); the survey's answers kept as lifestyle logs
- [ ] Both brands; every brand variant assembles; `./gradlew check` green; emulator checked

### F15-T4 — Learn tab

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/brands.md`, `navigation.md` |
| Status | Backlog |

**Acceptance Criteria:**
- [ ] A Learn tab in both brands; its page opens in a Custom Tab from the brand's Learn URL (`BrandConfiguration`); no URL shows iOS's empty state
- [ ] No `INTERNET` permission in the app
- [ ] Every brand variant assembles; `./gradlew check` green; emulator checked

**Notes:**
- iOS sources: SleepGuardShared `SleepCore/Report/`, `SleepCore/Briefing/`, `SleepGuardContentKit/Report/`, `Briefing/`, `Learn/`; SleepGuard `Features/Sources/Recordings/Helpers/SessionShareCoordinator.swift`, `Features/Sources/Personalization/`, `Features/Sources/Learn/`.
- Owner (2026-12-05): four tasks; both brands for all four; Learn in a Custom Tab from a brand URL (no Remote Config, no `INTERNET`).
- Open: each brand's Learn URL (iOS ships Learn hidden with none; Remote Config sets it). Needed by T4.
- iOS also shares the whole night's recording; Android keeps clips only (F9), so there is no whole-night file to share.
