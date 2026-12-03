# F8 — Statistics

The Statistics tab: a dashboard of the latest nights, and from it Trends, the Calendar and Last 7 Nights. Any night opens its detail. The app gains a bottom bar, Statistics then Sessions, each tab with its own back stack.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/rules/NightDay.kt` | `NightDay` (a day's nights added up) and `NightDayStats` (the last 7 recorded days), ported from SleepCore |
| `core/domain/…/rules/NightDashboard.kt` | The dashboard: latest night, the day's score, recent nights, "last night", the week strip |
| `core/domain/…/rules/NightPeriod.kt`, `ScoreTrend.kt`, `CalendarMonth.kt` | Trends' period, the week-over-week trend, a calendar month and its 6-week grid |
| `core/designsystem/` | `CenteredStatTile` (the Calendar's counts), `BarChart`, `WeekStrip`, `Legend`, `PillPicker`, `MonthHeader`/`MonthGrid`, `ScoreRow`, `BackBar`, `NightStatsGrid` (moved from the night detail); `StatCard` gains a value colour; a small `ScoreGauge` drops its caption |
| `feature/statistics/` | Four ViewModels (`Statistics`, `Trends`, `Calendar`, `LastSevenNights`), their states, `CalendarDay` (the grid's cells, tested), screens, routes, previews, strings |
| `app/…/navigation/Tab.kt`, `AppTabBar.kt` | The tabs and the bottom bar |
| `app/…/navigation/AppNavigator.kt`, `AppNavDisplay.kt`, `AppRoute.kt`, `Keys.kt` | A back stack per tab; the new keys; the `last7nights` link |
| `app/…/AppGraph.kt` | The four ViewModel factories and the `Clock` they read |

## Routes

| Intent | Navigation |
|--------|-----------|
| Calendar (dashboard title row) | Push the Calendar on Statistics |
| View month | Push Trends |
| See all | Push Last 7 Nights |
| A night (Calendar's selected night, a day in Last 7 Nights) | Push its detail on the selected tab |
| Back | Pop; at Sessions' root, select Statistics; at Statistics' root, leave the app |
| A tab | Show it as it was left; the selected tab again returns it to its root |
| `<scheme>://last7nights` | Statistics tab: the dashboard, then Last 7 Nights |
| `<scheme>://night/<id>` | Sessions tab: History, then the night |

## State

- Each ViewModel observes the repository's summaries (`WhileSubscribed`, 5 s) and builds its state with the ported rules, on its `Clock`'s time and zone.
- Trends holds the range; the Calendar holds the month and the selected day. Both live as long as their back-stack entry.
- Tabs: one `rememberNavBackStack` per tab and the selected tab in `rememberSaveable`. Every tab's entries stay decorated, so a hidden tab keeps its saved state and ViewModels.

## Ports and use cases

None added: every screen reads `NightRepository.observeSummaries()` directly (a plain read).

## Brand differences

None: both brands have the same two tabs. Tabs move into `BrandConfiguration` when brands differ.

## Edge cases

- No nights: the dashboard's empty state; Trends and Last 7 Nights show zeros (as on iOS).
- A night after midnight belongs to the day it started; "last night" is judged by start.
- Several recordings on one day: the dashboard shows "2 RECORDINGS" and the day's average score.
- The calendar shows neighbouring months' days, with their nights; a night without events has no dot.
- The same night opened from both tabs: two entries, each with its own ViewModel.

## Not yet

- Run on the Android 16 emulator only (both brands); not on a phone, and release builds not run.

- Start Recording on the empty dashboard (F9), the profile prompt (F11), the sleep-stages card (F13).

## Tasks completed

- F8-T1 — Statistics (2026-12-03)
- F8-T2 — Fixes from the first device run (2026-12-03)
