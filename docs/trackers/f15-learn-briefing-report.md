# F15 — Learn, morning briefing, report and sharing

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-05 |
| **Completed** | 2026-12-06 |
| **Feature Doc** | [f15-learn-briefing-report.md](../features/f15-learn-briefing-report.md) |

## Summary

The rest of iOS's SleepGuard, in both brands. A night's PDF report and its clips are shared from the night detail through the system share sheet. A profile (name, sleep goal and the rest of iOS's fields) is edited in a sheet, and Statistics asks for it with iOS's prompt card. The morning briefing opens once per new night: a greeting, the night against the week, an insight, and the survey that keeps a lifestyle log. The Learn tab opens the brand's Learn page in a Custom Tab.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F15-T1 | Night report and sharing | Feature | Done | F14 | :core:domain, :adapter:*, :feature:nightdetail, :app | 2026-12-05 | 2026-12-05 |
| F15-T2 | Profile and its prompt | Feature | Done | F15-T1 | :core:domain, :adapter:persistence, :feature:*, :app | 2026-12-05 | 2026-12-05 |
| F15-T3 | Morning briefing | Feature | Done | F15-T2 | :core:domain, :adapter:persistence, :feature:*, :app | 2026-12-05 | 2026-12-06 |
| F15-T4 | Learn tab | Feature | Done | F15-T1 | :feature:*, :app | 2026-12-06 | 2026-12-06 |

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
| Status | Done |
| Started | 2026-12-05 |
| Completed | 2026-12-05 |
| Prompt Used | "go on" after the F15-T2 handover |

**Acceptance Criteria:**
- [x] The profile as on iOS (fields, completion) stored on the device; SleepCore's `ProfilePrompt` ported with its tests
- [x] The profile editor sheet, from Settings and from the prompt card on Statistics (dismissals as on iOS)
- [x] Both brands; every brand variant assembles; `./gradlew check` green; emulator checked

**Notes (T2):**
- Domain: `profile/SleepProfile` (fields, `completion`, `age`, `hobbies`) and `ProfilePrompt`, with SleepCore's `SleepProfileTests` and `profilePromptRule`; `SleepPreferences.hasCompletedProfile` and `profilePromptDismissCount` (iOS keys). Port `ProfileStore` with `FakeProfileStore` and `ProfileStoreContract`.
- `:adapter:persistence`: `DataStoreProfileStore` in its own DataStore file (`profile`), keys and values as iOS's JSON (the bedtime as minutes after midnight); excluded from cloud backup and device transfer, as the editor promises it stays on the phone (`BackupRulesTest` checks the path).
- `:feature:profile` (new): iOS's four pages (You, Your Goals, Typical Habits, Personal Touch), Close and Skip, Continue/Save Profile and Back, privacy note and page dots; each change is stored as made; Save Profile sets `hasCompletedProfile`; a failed write is an alert. Shown as a sheet (`ProfileKey`, the app's bottom-sheet scene) from Settings' new PROFILE row and from Statistics' card.
- Statistics: the "Make this yours" card above the dashboard when `ProfilePrompt` says so (full nights by `SaveRules`); its chance drawn once per ViewModel; Close counts the dismissal (a count that can't be stored brings the card back).
- Verified on the emulator (API 36): SleepGuard: Settings → Profile; every page filled (keyboard and number pad, chips, the time picker, the slider), saved, kept after a restart. Lite: the card appeared (on the second launch, the draw), Set Up Profile opened the editor, Close dismissed it and stored the count.
- Not verified: TalkBack on the real screen (labels checked in tests and the UI tree).
- Open (owner): the profile is excluded from backup, so it doesn't move to a new phone; confirm or back it up.
- Deviations from iOS: the bedtime is a time-picker dialog, not an inline wheel; pages change with the buttons, not by swiping; the card is closed with its X, not by swiping it up; no haptics.

### F15-T3 — Morning briefing

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/domain-layer.md`, `presentation-layer.md` |
| Status | Done |
| Started | 2026-12-05 |
| Completed | 2026-12-06 |
| Prompt Used | "go on" after the F15-T3 handover |

**Acceptance Criteria:**
- [x] SleepCore's `Briefing`, `BriefingEngine`, `BriefingSchedule` and `LifestyleLog` ported with their tests
- [x] The briefing sheet opens once per new night, as on iOS (greeting, headline, stats, insight, trend quote, profile nudge, survey); the survey's answers kept as lifestyle logs
- [x] Both brands; every brand variant assembles; `./gradlew check` green; emulator checked

**Notes:**
- Ported tests: `BriefingEngineTest` (iOS's 18 plus 2: the mode for a day matches Foundation's era-day count, checked with Swift; under a minute of snoring is quiet) and `BriefingRulesTest` (3), with iOS's expected values.
- `:feature:briefing` (new): `BriefingViewModel` prepares once per launch (the Activity keeps it), as iOS's `BriefingController`; `BriefingRoute` is a sheet over the tabs, never over onboarding or a night under way. Settings gains the "Daily Sleep Briefing" switch.
- Survey answers: `LifestyleLogStore` (port, fake, contract), `FileLifestyleLogStore` (JSON in `noBackupFilesDir`: never backed up, like the profile). Preferences gain `briefingEnabled` and `lastBriefingShown` (iOS's keys).
- Deviations: if the nights or answers can't be read, the briefing doesn't open (it is unrequested); an answer that can't be saved shows an alert (iOS drops it silently).
- Lint: five score strings carry `tools:ignore="PluralsCandidate"` (the number is a score), as `statistics_score_out_of_100` does; the two "points" strings are plurals.
- Emulator (API 36), both brands: the sheet opened with iOS's text and the brand palette; an answer was stored for its night and closed the sheet; a relaunch didn't open it again; Settings' switch toggles. Cosmetic: "Weekly Avg" wraps in its stat card at this width.
- Not verified: a real morning after a real night on a device; other screen sizes.
- Open (owner): lifestyle logs are never backed up (with the profile question); the five `tools:ignore` score strings, or reword them; preparing once per launch, as iOS.

### F15-T4 — Learn tab

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/brands.md`, `navigation.md` |
| Status | Done |
| Started | 2026-12-06 |
| Completed | 2026-12-06 |
| Prompt Used | "go on" after the F15-T4 handover |

**Acceptance Criteria:**
- [x] A Learn tab in both brands; its page opens in a Custom Tab from the brand's Learn URL (`BrandConfiguration`); no URL shows iOS's empty state
- [x] No `INTERNET` permission in the app
- [x] Every brand variant assembles; `./gradlew check` green; emulator checked

**Notes (T4):**
- Owner (2026-12-06): build with no URL yet; both brands' `learnUrl` is `null`, so the tab shows "No content available." Adding a URL is one line in the brand's `Brand.kt`.
- `:feature:learn` (new): `LearnScreen` only, with no ViewModel (it shows one brand value and holds no state; deviation from "every screen has a ViewModel", for the owner). With a URL: a short intro and Open Learn (Android text, not on iOS, which embeds the page).
- `:app`: `Tab.LEARN` third (iOS's default `order` 2), `LearnKey`, `BrandConfiguration.learnUrl`; `platform/openLearnPage` opens a Custom Tab (`androidx.browser` 1.10.0, new dependency: minCompileSdk 36, no permissions in its manifest) with the brand's background as its bar; a phone with no browser gets a toast.
- iOS hides the Learn tab when Remote Config has no Learn entry; here it always shows (owner's choice of the empty state).
- `assemble check` green (776 tests). Emulator (API 36), both brands: Learn third in the bar, the empty state in each palette; the installed app has no `INTERNET` permission (`dumpsys package`).
- Not verified on a device: Open Learn and the Custom Tab (no brand has a URL); covered by `LearnPageTest` under Robolectric.

**Notes:**
- iOS sources: SleepGuardShared `SleepCore/Report/`, `SleepCore/Briefing/`, `SleepGuardContentKit/Report/`, `Briefing/`, `Learn/`; SleepGuard `Features/Sources/Recordings/Helpers/SessionShareCoordinator.swift`, `Features/Sources/Personalization/`, `Features/Sources/Learn/`.
- Owner (2026-12-05): four tasks; both brands for all four; Learn in a Custom Tab from a brand URL (no Remote Config, no `INTERNET`).
- Open: each brand's Learn URL (iOS ships Learn hidden with none; Remote Config sets it). Needed by T4.
- iOS also shares the whole night's recording; Android keeps clips only (F9), so there is no whole-night file to share.
