# F8 — Statistics

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-03 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

The Statistics tab, as on iOS: a dashboard (this week, the latest day's score, the latest night's stats, the last seven nights), and from it Trends (week or month), the Calendar (a month of nights by loudness) and Last 7 Nights (average, trend against the week before, every day). Any night opens its detail. The app gains a bottom bar, Statistics then History, each tab with its own back stack.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F8-T1 | Statistics | Feature | In Progress | F7-T1 | :core:domain, :core:designsystem, :feature:statistics, :app | 2026-12-03 | — |

## Task Details

### F8-T1 — Statistics

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/navigation.md` (tabs), `presentation-layer.md`, `feature-template.md`, `domain-layer.md` |
| Status | In Progress |
| Started | 2026-12-03 |
| Completed | — |

**Acceptance Criteria:**
- [ ] `:core:domain`: SleepCore's statistics rules ported (`NightDashboard` with its week strip, `NightDay`, `NightDayStats`, `NightPeriod`, `ScoreTrend`, `CalendarMonth`) with `NightStatisticsTests`; pure, `now`, zone and first weekday passed in
- [ ] `:core:designsystem`: the charts and tiles the screens need (week strip, score bars, snoring bars and legend, month grid, stat tiles), drawn in Compose, each with an accessibility label and value
- [ ] `:feature:statistics`: dashboard (loading, empty, loaded), Trends (week or month), Calendar (month, selected day, Today), Last 7 Nights; ViewModels observe the nights live and take a `Clock`; intents out as lambdas
- [ ] `:app`: bottom bar with Statistics (start) and History, one back stack per tab; a night opens on the tab it was tapped in; Back on History's root goes to Statistics, Back on Statistics' root leaves the app
- [ ] Deep links: `night/<id>` still opens over History; `last7nights` opens Last 7 Nights over the dashboard
- [ ] Tests: the ported rules, ViewModels with fakes and a fixed clock, Compose tests per screen (states, clicks, semantics), navigator tests for tabs and Back, the Activity test updated
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Run on a device or emulator and look at both brands (or record that it couldn't be done)

**Prompt Used:**
_(filled after task completion)_

**Notes:**
- **Left for later features, as on iOS:** the empty dashboard's Start Recording button (F9), the profile prompt (F11), the latest night's sleep stages card and its sheet (F13). The empty state shows its message without the button.
- **Brands:** both have the same two tabs, so `BrandConfiguration` gains no `tabs` field yet; it arrives when brands differ (Settings, Learn).
- **Not in F8:** History's grouping by day (SleepCore's `NightMonth`), noted in F7.
