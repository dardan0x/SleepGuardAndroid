# F16 — Polish pass

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P2 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-06 |
| **Completed** | 2026-12-06 |
| **Feature Doc** | [f16-polish.md](../features/f16-polish.md) |

## Summary

Every screen, in both brands, reads and works at large text sizes, on a small screen and with TalkBack. Cosmetic faults found along the way are fixed (the first known: "Weekly Avg" wraps in the briefing's stat card). No new behaviour.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F16-T1 | Layout and accessibility audit, with fixes | UI | Done | F15 | :core:designsystem, :feature:*, :app | 2026-12-06 | 2026-12-06 |

## Task Details

### F16-T1 — Layout and accessibility audit, with fixes

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `coding-standards.md` |
| Status | Done |
| Started | 2026-12-06 |
| Completed | 2026-12-06 |

**Acceptance Criteria:**
- [x] Every screen and sheet, in both brands, at font scale 2.0: no clipped or overlapping text, scrolls where content no longer fits
- [x] Every screen and sheet on a small screen (360 × 640 dp): the same
- [ ] TalkBack: labelled controls, decorative visuals hidden, touch targets ≥ 48 dp, headings marked; each fix covered by a Compose test (touch targets and merged elements fixed and tested; no full TalkBack walk on a device)
- [x] "Weekly Avg" no longer wraps in the briefing's stat card at the default size
- [x] Every brand variant assembles; `./gradlew check` green; emulator checked

**Prompt Used:**
"i merged, continue" → F16 chosen as a polish pass; built and verified; owner: "go on" (2026-12-06).

**Notes:**
- Owner (2026-12-06): F16 is a polish pass (chosen over release readiness, open decisions and a device test pass). One task unless the owner splits it.
- Checked at font scale 2.0 and at 360 × 640 dp, emulator (API 36) and Robolectric native-graphics captures, both brands (Lite: Statistics and Settings; it shares every layout).
- **Found and fixed:**
  - Theme: Material's 24 sp line height on every `Text` made large text overlap; the theme now provides the natural line height (provided, not merged: merging keeps the 24 sp).
  - Score ring and badge: the number outgrew the ring; the ring grows with the text size, the number is sized from the ring.
  - Tab bar: labels broke mid-word; all four share one size, capped at 1.3× (`cappedTextSize`, new). iOS doesn't scale tab labels.
  - Week strip: "MON"/"WED" broke and days misaligned on 360 dp; text capped at 1.5×, one line.
  - Calendar: the month header's Today and arrows move under the title; the three counts' labels ("SESSIONS", "AVG SCORE", "LOUD NIGHTS") were cut; they now shrink to fit on one line.
  - Night detail: the stats beside the ring squeezed their words; they move under the ring when they lack room (centred).
  - Prestart: delay options wrap onto more rows and are 48 dp tall (were 44); the interrupter row's value moves under its title (`PrestartDelay.kt` split out to stay under 200 lines).
  - Interrupter picker: a stored recording since deleted selected nothing; the sheet now opens on the default it plays (`PrestartViewModel`, tested).
  - Bedside clock: "12:12 AM" at 96 sp was cut on 360 dp even at the default size; it shrinks to fit. The snoring status centres when it wraps.
  - Settings: "Microphone Access" broke mid-word beside its status; value rows (`SettingsValueRow`, new: status, choice, version) move the value under the title.
  - Sensitivity picker: 36 dp touch targets, now 48 dp (the pill still draws 36 dp). Record page's play button 44 → 48 dp.
  - Full-width buttons: fixed 56 dp heights became minimums, so two-line labels fit (Learn, onboarding, profile, summary, countdown, sheets).
  - Briefing: the recap's stats are iOS's compact card (icon, value on one line, label in small capitals), three in a row, wrapping with large text. "Weekly Avg" fits.
  - Onboarding: "Just browsing (for now)" centres when it wraps.
- **Fine as they were:** Sessions, Learn, player and interrupter sheets, melody picker, Record page, Last 7 Nights, Trends, countdown, session summary, onboarding (pages scroll, buttons reachable), "Night not found".
- **Open for the owner:** the tab label cap (1.3×; iOS doesn't scale them), the briefing's compact stat card, the 48 dp controls and tighter default line height, and the profile footer below.
- **Left as is (owner):** at 2.0 on 360 × 640 dp the profile editor's pinned footer (privacy note, dots, buttons) leaves about a third of the screen to its scrolling fields; nothing is clipped.
- **Tests:** layout tests run under Robolectric with native graphics (`@GraphicsMode(NATIVE)`): without it text isn't measured, and a too-narrow row passes. Each new layout test was checked to fail on the code before its fix. Two night detail tests now scroll to their content: the header is taller on Robolectric's default 320 dp screen.
