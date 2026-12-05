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
| F15-T1 | Night report and sharing | Feature | In Progress | F14 | :core:domain, :adapter:*, :feature:nightdetail, :app | 2026-12-05 | — |
| F15-T2 | Profile and its prompt | Feature | Backlog | F15-T1 | :core:domain, :adapter:persistence, :feature:*, :app | — | — |
| F15-T3 | Morning briefing | Feature | Backlog | F15-T2 | :core:domain, :adapter:persistence, :feature:*, :app | — | — |
| F15-T4 | Learn tab | Feature | Backlog | F15-T1 | :feature:*, :app | — | — |

## Task Details

### F15-T1 — Night report and sharing

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/android-platform-integration.md` (sharing), `security-and-privacy.md` (FileProvider) |
| Status | In Progress |
| Started | 2026-12-05 |

**Acceptance Criteria:**
- [ ] SleepCore's `NightReport` (rating, stats, stages, sleep talking, rows, pages) ported with its tests
- [ ] The night's PDF report drawn as on iOS (SleepGuard's pages and sections) and shared through the share sheet, with progress while it is made
- [ ] An event's clip shared from the night detail through `FileProvider`, started by the user
- [ ] Both brands; every brand variant assembles; `./gradlew check` green
- [ ] Emulator: a report opens in a PDF viewer; a clip reaches the share sheet

### F15-T2 — Profile and its prompt

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/data-layer.md`, `presentation-layer.md` |
| Status | Backlog |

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
