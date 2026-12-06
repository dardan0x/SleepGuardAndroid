# F15 — Learn, morning briefing, report and sharing

The rest of iOS's SleepGuard, in both brands. A night's PDF report and its clips are shared from the night detail through the system share sheet. A profile (name, sleep goal and the rest of iOS's fields) is edited in a sheet, from Settings and from Statistics' "Make this yours" card. The morning briefing opens over the tabs once per new night: a greeting, the night against the week, an insight, a closing line, and the survey that keeps a lifestyle log. The Learn tab opens the brand's Learn page in a Custom Tab; no brand has a page yet, so it shows iOS's empty state.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/report/` | SleepCore's `NightReport` (the report's values and pages) |
| `core/domain/…/profile/SleepProfile.kt`, `ProfilePrompt.kt` | The profile (fields, completion, age) and when Statistics asks for it |
| `core/domain/…/briefing/` | `Briefing`, `BriefingEngine`, `BriefingContent`, `BriefingSchedule`, `LifestyleLog` |
| `core/domain/…/port/NightReportWriter.kt`, `ProfileStore.kt`, `LifestyleLogStore.kt` | Writing a report; keeping the profile; keeping survey answers |
| `core/domain/…/settings/SleepPreferences.kt`, `adapter/persistence/…/PreferencesCodec.kt` | `hasCompletedProfile`, `profilePromptDismissCount`, `briefingEnabled`, `lastBriefingShown` under iOS's keys |
| `core/testing/` | Fakes for the three ports; `ProfileStoreContract`, `LifestyleLogStoreContract` |
| `adapter/report/` | `PdfDocument` report in iOS's layout (US Letter, `cache/reports`) |
| `adapter/persistence/…/DataStoreProfileStore.kt`, `files/FileLifestyleLogStore.kt` | The profile (its own DataStore file) and survey answers (JSON in `noBackupFilesDir`); neither is backed up |
| `feature/nightdetail/` | Export PDF report; Share on rows whose clip is on disk |
| `feature/profile/` | The four-page profile editor |
| `feature/statistics/` | The "Make this yours" card |
| `feature/briefing/` | The briefing sheet |
| `feature/learn/` | The Learn tab |
| `feature/settings/` | PROFILE section: Profile, Daily Sleep Briefing |
| `app/…/platform/FileSharing.kt`, `LearnPage.kt` | The share sheet through a non-exported `FileProvider`; the Custom Tab |
| `app/…/BrandConfiguration.kt` | `learnUrl` (`null` in both brands) |

## Routes

| Intent | Navigation |
|--------|-----------|
| Export PDF report, Share (night detail) | The system share sheet (app) |
| Profile (Settings), Set Up Profile (card) | `ProfileKey`, a bottom sheet |
| A new night since the last briefing | The briefing sheet over the tabs, once per launch (never over onboarding or a night under way) |
| Learn tab | `LearnKey`, the third tab; Open Learn opens a Custom Tab |

## State

- `NightDetailUiState`: the report being written, a share request, the report's failure.
- `ProfileEditorUiState`: loading or editing (page, fields as typed), the save-failed alert.
- `StatisticsUiState`: whether the profile card shows.
- `BriefingUiState`: hidden, or showing (the briefing, an answer that couldn't be saved).
- Learn has no ViewModel: it shows the brand's `learnUrl` and holds no state.

## Ports and use cases

- `NightReportWriter` is stateless (a fake, no contract); `ProfileStore` and `LifestyleLogStore` are stateful, with contracts run by the fakes and the adapters.
- No new use case: the ViewModels read the ports.

## Brand differences

- None in behaviour: both brands have all four parts, in their own palette. Each brand's Learn URL is a value in its `Brand.kt`.

## Edge cases

- A clip swept since the night detail opened: nothing to share.
- The report's sleep-talking card moves to page 2 when page 1 overflows.
- A profile prompt dismissal that can't be stored brings the card back.
- Nights or answers that can't be read: no briefing. An answer that can't be saved: an alert.
- Learn with no URL: "No content available."; a phone with no browser: a message.

## Differences from iOS

- iOS also shares the whole night's recording; Android keeps clips only (F9).
- The profile's bedtime is a time-picker dialog; pages change with buttons; the card closes with its X; no haptics.
- The briefing fails closed and reports an unsaved answer (iOS drops it silently).
- Learn opens in a Custom Tab (iOS embeds a web view), from a brand value (iOS uses Remote Config). The tab shows without a page (iOS hides it).
- No `INTERNET` permission.

## Not yet

- Each brand's Learn URL (owner).
- Whether the profile and survey answers should be backed up (owner).
- Whether iOS gets the report's page-2 fix for the sleep-talking card (owner).
- A real morning's briefing on a device; Open Learn on a device.

## Tasks completed

- F15-T1 — Night report and sharing (2026-12-05)
- F15-T2 — Profile and its prompt (2026-12-05)
- F15-T3 — Morning briefing (2026-12-06)
- F15-T4 — Learn tab (2026-12-06)
