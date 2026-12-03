# F7 — History → Night detail

The reference slice: the list of nights, live, with delete; tapping a night opens its detail. It uses every architectural piece once: the domain, the design system, two feature modules, the composition root, Navigation 3 owned by the app, a deep link, two brands, and tests at every level.

## Files

| File | Purpose |
|------|---------|
| `core/domain/…/rules/NightEventList.kt` | `EventFilter` and `EventListRow`, ported from SleepCore with its tests |
| `core/designsystem/` | `Palette` (SleepGuard's colours), `SleepGuardTheme`, spacing and radii; `ScoreBadge`, `ScoreGauge`, `StatCard`, `MessageState`, duration text |
| `feature/history/` | `HistoryViewModel` (live list, delete with confirmation, failure as an alert), `HistoryItem` (month headers, tested), route, screen, card, dialogs, previews |
| `feature/nightdetail/` | `NightDetailViewModel` (load once, retry, filter), route, screen, header, event rows and filter chips, previews |
| `app/…/AppGraph.kt`, `Infrastructure.kt`, `SleepGuardApplication.kt` | The composition root: ports from adapters (fakes in tests), use cases, ViewModels, the app scope |
| `app/…/navigation/` | Keys, `AppNavigator`, `AppRoute` (deep links), `AppNavDisplay` (entries) |
| `app/…/MainActivity.kt` | The one Activity: back stack, a link at start or while running |
| `app/src/<brand>/` | `Brand.kt` (its `BrandConfiguration`) and its name, colours and icon colour |
| `app/src/debug/…/SampleNights.kt` | Fills an empty history in debug builds; the release version does nothing |

## Routes

| Link | Back stack |
|------|-----------|
| `sleepguard://night/<id>` (Lite: `sleepguardlite://…`) | History, then the night |
| anything else | History |

## State

- **History:** loading, empty, or the nights newest first; an alert (confirm delete, delete failed) beside the content.
- **Night detail:** loading, loaded (summary, duration, disturbances, filters, rows), not found, or error with Try Again.

## Edge cases

- A deleted night disappears from History at once (the list observes the repository). A failed delete keeps the night and says so.
- A link to a night that doesn't exist opens its detail as "not found", with History beneath.
- Back on History leaves the app (tested on the real Activity).
- Months and dates follow the configuration's locale and the device's time zone; a night belongs to the month it started in.

## Not yet

- Not run on a device or emulator; the release build's R8 output has not run.
- Compared with iOS: no day grouping in History, no timeline, banners, "Show all" or playback in the detail, no swipe to delete.

## Tasks completed

- F7-T1 — History → Night detail (2026-12-03)
