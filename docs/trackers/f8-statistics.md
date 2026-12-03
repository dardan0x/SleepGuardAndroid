# F8 — Statistics

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-03 |
| **Completed** | 2026-12-03 |
| **Feature Doc** | [f8-statistics.md](../features/f8-statistics.md) |

## Summary

The Statistics tab, as on iOS: a dashboard (this week, the latest day's score, the latest night's stats, the last seven nights), and from it Trends (week or month), the Calendar (a month of nights by loudness) and Last 7 Nights (average, trend against the week before, every day). Any night opens its detail. The app gains a bottom bar, Statistics then History, each tab with its own back stack.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F8-T1 | Statistics | Feature | Done | F7-T1 | :core:domain, :core:designsystem, :feature:statistics, :app | 2026-12-03 | 2026-12-03 |
| F8-T2 | Fixes from the first device run | Fix | Done | F8-T1 | :app, :core:designsystem, :feature:statistics | 2026-12-03 | 2026-12-03 |

## Task Details

### F8-T1 — Statistics

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/navigation.md` (tabs), `presentation-layer.md`, `feature-template.md`, `domain-layer.md` |
| Status | Done |
| Started | 2026-12-03 |
| Completed | 2026-12-03 |

**Acceptance Criteria:**
- [x] `:core:domain`: SleepCore's statistics rules ported (`NightDashboard` with its week strip, `NightDay`, `NightDayStats`, `NightPeriod`, `ScoreTrend`, `CalendarMonth`) with `NightStatisticsTests`; pure, `now`, zone and first weekday passed in
- [x] `:core:designsystem`: the charts and tiles the screens need (week strip, score bars, snoring bars and legend, month grid, stat tiles), drawn in Compose, each with an accessibility label and value
- [x] `:feature:statistics`: dashboard (loading, empty, loaded), Trends (week or month), Calendar (month, selected day, Today), Last 7 Nights; ViewModels observe the nights live and take a `Clock`; intents out as lambdas
- [x] `:app`: bottom bar with Statistics (start) and History, one back stack per tab; a night opens on the tab it was tapped in; Back on History's root goes to Statistics, Back on Statistics' root leaves the app
- [x] Deep links: `night/<id>` still opens over History; `last7nights` opens Last 7 Nights over the dashboard
- [x] Tests: the ported rules, ViewModels with fakes and a fixed clock, Compose tests per screen (states, clicks, semantics), navigator tests for tabs and Back, the Activity test updated
- [x] Every brand variant assembles; `./gradlew check` green
- [x] Run on a device or emulator and look at both brands (or record that it couldn't be done): **couldn't be done**, no system image, emulator or device on this machine

**Prompt Used:**
"continue" (F7 merged): plan F8 as one task and build it: port SleepCore's statistics rules with their tests, the charts in the design system, the four screens, and tabs with a back stack each.

**Notes:**
- **Left for later features, as on iOS:** the empty dashboard's Start Recording button (F9), the profile prompt (F11), the latest night's sleep stages card and its sheet (F13). The empty state shows its message without the button.
- **Brands:** both have the same two tabs, so `BrandConfiguration` gains no `tabs` field yet; it arrives when brands differ (Settings, Learn).
- **Not in F8:** History's grouping by day (SleepCore's `NightMonth`), noted in F7.
- **Done in F8:**
  - Rules ported with `NightStatisticsTests` (27 cases; the snoring-level case was already in `NightSummaryTest`), plus a tie-break test for best and worst. Days are `LocalDate`s and months `YearMonth`s; zone and first weekday are passed in.
  - Tabs follow Navigation 3's multiple-back-stacks recipe: every tab's stack decorated with `rememberDecoratedNavEntries`, `NavDisplay(entries = …)` for the selected one, a `BackHandler` only at another tab's root. Removing that handler fails `MainActivityTest`.
  - The night detail's stats grid and Back button moved to the design system (`NightStatsGrid`, `BackBar`), shared with the dashboard and the pushed statistics screens.
  - Dates are formatted with `DateFormat.getBestDateTimePattern` in the configuration's locale; the calendar's weeks start on the locale's first day.
- **Differences from iOS:** Trends draws one bar per day (iOS stacks nights that share a label); month arrows and row chevrons are text glyphs (no icon library); loading is a spinner, not placeholder shapes.
- **Not verified:** no device run; no test asserts that a hidden tab's ViewModels survive (the Activity test shows its screen stays); release builds not run.

### F8-T2 — Fixes from the first device run

| Field | Value |
|-------|-------|
| Status | Done |
| Started | 2026-12-03 |
| Completed | 2026-12-03 |

**Description:** F8-T1 couldn't be run on a device. The owner approved an emulator, so both brands were run on Android 16 (`SleepGuard_API36`, Pixel 8 profile, arm64) and the problems found there fixed before F8 merges.

**Acceptance Criteria:**
- [x] Both brands installed and walked on the emulator: dashboard, Trends, Calendar, Last 7 Nights, Sessions, tab switching
- [x] `<scheme>://last7nights` reaches the app: the manifest accepted only `night`, so Android never delivered the link (the Activity test handed the intent straight to the Activity, so no test noticed)
- [x] A test resolves every parsed link through the package manager, as Android does; it fails on the old manifest
- [x] The Calendar's three counts don't wrap: a centred tile, as on iOS (`CenteredStatTile`; a dot stands in for the icon), instead of the side-dot card whose "LOUD NIGHTS" took two lines
- [x] `./gradlew assemble check` passes

**Prompt Used:**
Owner's answers to F8's open questions: "1. yes 2. yes 3. yes" (install an emulator image; move to JDK 21; tabs into `BrandConfiguration` only when brands differ).

**Notes:**
- **Checked, not changed:** the Trends and Last 7 Nights bars draw Epic nights pink while the legend lists Quiet, Light, Loud only. iOS's `SnoringLegend` does the same.
- **Not an app fault:** on the emulator's first boot, the system reported SleepGuard not responding while Play Services and the input service stalled; SleepGuard's main thread was idle in the trace. After the boot settled, no hangs.
- **Decisions recorded:** JDK 21 is approved. It changes the build and CI, not statistics, so it is planned on its own after F8 merges, not added to this PR. Tabs stay a fixed list until brands differ (decided).
