# F16 — Polish pass

Every screen and sheet, in both brands, at the largest text size (font scale 2.0) and on a small phone (360 × 640 dp): no clipped, overlapping or mid-word-broken text, content scrolls where it no longer fits, and controls are at least 48 dp. No new behaviour, except one picker bug fixed along the way.

## Files

| File | Purpose |
|------|---------|
| `core/designsystem/…/SleepGuardTheme.kt` | Text takes its natural line height (Material's 24 sp made large text overlap) |
| `core/designsystem/…/Score.kt` | The ring grows with the text size; its number is sized from the ring |
| `core/designsystem/…/CappedTextSize.kt` | One label size for a row of fixed slots, growing only up to a cap |
| `core/designsystem/…/WeekStrip.kt`, `CenteredStatTile.kt`, `MonthGrid.kt`, `PillPicker.kt` | Week days capped at 1.5×; tile labels shrink to fit; month controls wrap under the title; 48 dp pill targets |
| `app/…/navigation/AppTabBar.kt` | Tab labels share one size, capped at 1.3× |
| `feature/nightdetail/…/NightDetailHeader.kt` | Stats move under the ring when they lack room |
| `feature/recording/…/PrestartDelay.kt`, `InterrupterRow.kt`, `BedsideClockParts.kt` | Delays wrap at 48 dp; the row's value wraps; the clock shrinks to fit |
| `feature/recording/…/PrestartViewModel.kt` | A deleted stored recording opens the picker on the default it plays |
| `feature/settings/…/SettingsRows.kt` | `SettingsValueRow`: the value moves under its title rather than break it |
| `feature/briefing/…/BriefingStatCard.kt` | iOS's compact stat card: icon, value on one line, label in small capitals |
| Full-width buttons (Learn, onboarding, profile, summary, countdown, sheets) | Minimum, not fixed, 56 dp |

## Tests

- Layout tests at font scale 2.0 on 360 dp, under Robolectric with native graphics (`@GraphicsMode(NATIVE)`; without it text isn't measured realistically): tab bar, week strip, Calendar tiles, night detail header, bedside clock, Settings titles, the briefing's labels.
- Touch targets: sensitivity picker, delay options. The briefing's stat reads as one element; its icon per label.
- Each layout test was checked to fail on the code before its fix.

## Brand differences

- None: both brands share every layout.

## Differences from iOS

- Tab labels grow with the text size up to 1.3× (iOS's don't grow).

## Not yet

- A full TalkBack walk on a device.
- Owner: the profile editor's pinned footer leaves about a third of a 360 × 640 dp screen to its fields at 2.0.

## Tasks completed

- F16-T1 — Layout and accessibility audit, with fixes (2026-12-06)
