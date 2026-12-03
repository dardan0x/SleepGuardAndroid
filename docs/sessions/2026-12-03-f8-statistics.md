---
date: 2026-12-03
feature: F8
branch: feature/f8/t1-statistics
title: Statistics
---

### Completed
- **F7 merged** (pull request #7); F8 planned as one task; `feature/f8-statistics` created and pushed.
- **F8-T1:** SleepCore's statistics rules ported; the charts in the design system; `:feature:statistics` with four screens; tabs in `:app`.

### Technical Details
- **Rules:** `NightDay`, `NightDayStats`, `NightDashboard`, `NightPeriod`, `ScoreTrend`, `CalendarMonth`. Days are `LocalDate`s, months `YearMonth`s; zone and first weekday come in as arguments. `best` takes the last of tied days, as Swift's `max` does.
- **Tabs:** Navigation 3's multiple-back-stacks recipe. `rememberDecoratedNavEntries` per tab keeps hidden tabs' state and ViewModels; `NavDisplay(entries = …)` shows the selected one; a `BackHandler` enabled only at another tab's root selects the start tab.
- **ViewModels take a `java.time.Clock`**; tests use a fixed one.
- **Dates** use `DateFormat.getBestDateTimePattern` in the configuration's locale; the calendar's weeks start on the locale's first day.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/rules/` + `NightStatisticsTest` | New: the statistics rules, ported |
| `core/designsystem/` | New charts and rows; shared stats grid and Back bar |
| `feature/statistics/` | New: four screens with ViewModels, previews, strings, tests |
| `feature/nightdetail/` | Uses the shared grid and Back bar |
| `app/` | Tabs, bottom bar, per-tab back stacks, `last7nights`, graph factories, tests |
| `AGENTS.md`, `CLAUDE.md` | Navigation rules: a back stack per tab |
| `docs/features/f8-statistics.md`, trackers, roadmap | F8 Done |

### Architecture Decisions
- No ADR: tabs follow the plan (one stack per tab). Tabs stay a fixed enum until brands differ; recorded in the tracker and the navigation note (local).

### Build Status
- `./gradlew assemble check --rerun-tasks`: 749 tasks run; one detekt finding (magic numbers in `TrendsRange`), fixed; then the statistics module's checks rerun from clean and `assemble check` green.
- Tests: domain 127, testing 7, adapter 21, history 14, night detail 8, statistics 18, app 12 per brand, build-logic 15; no failures.
- Mutation: without the root-Back handler, `MainActivityTest` fails.
- Not run: the app on a device or emulator; release builds at runtime.

### Suggested Branch
`feature/f8/t1-statistics` → merged into `feature/f8-statistics`

### Suggested Commit
`F8-T1 — Statistics`

### Next Session
- The owner merges `feature/f8-statistics` → `main`, after CI passes on GitHub.
- Plan F9 (Recording and detection), or the M3 feature the owner picks.

### Open Questions
- Install an emulator image so the app can be run and looked at?
- Move the build to JDK 21?
- Tabs into `BrandConfiguration` when brands differ (proposed).
