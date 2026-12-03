---
date: 2026-12-03
feature: F7
branch: feature/f7/t1-history-night-detail
title: History → Night detail
---

### Completed
- **F6 merged** (pull request #6); `feature/f7-history-night-detail` created and pushed.
- **F7-T1:** SleepCore's event list ported; `:core:designsystem`, `:feature:history`, `:feature:nightdetail` and `:app` built; the last drafted build files brought back.

### Technical Details
- **Navigation 3:** the back stack is `rememberNavBackStack`, owned by the Activity's composition; `AppNavigator` is a plain class over it; each entry has its own saved state and ViewModel store. A link that arrives while running is state, opened once.
- **Deep links:** `AppRoute.parse` over `java.net.URI`, with a strict id pattern; `UriDeepLinkMatcher` wasn't needed for one pattern.
- **Brands:** two flavors; each folder holds `Brand.kt` and its name and colours. `BrandConfiguration` has only the palette until features add fields.
- **Robolectric for the app:** AGP refuses `testOptions.targetSdk` for an application, so the app pins SDK 35 in `robolectric.properties`.
- **Compose tests:** the `v2` rule; lazy rows are scrolled to before they're asserted.
- **Lint** caught a locale read Compose can't observe; dates, times and months now take the configuration's locale.

### Files Changed
| File | What Changed |
|------|--------------|
| `core/domain/…/rules/NightEventList.kt` + test | New: event list and filter, ported |
| `core/designsystem/` | New: palette, theme, tokens, components |
| `feature/history/`, `feature/nightdetail/` | New: ViewModels, screens, previews, strings, tests |
| `app/` | New: composition root, navigation, Activity, brands, sample nights, tests |
| `settings.gradle.kts` | Includes the four modules |
| `.github/workflows/ci.yml` | `assemble check` |
| `AGENTS.md`, `CLAUDE.md`, `.claude/skills/verify`, `new-feature-module` | Robolectric SDK for the app; item file naming; Compose `v2` rule |
| `docs/features/f7-history-night-detail.md` | Feature doc |
| `docs/trackers/f7-…`, `FeatureTracker.md`, `Roadmap.md` | F7 Done; resume point |

### Architecture Decisions
- No new ADR. Two notes changed locally: deep links parse with `java.net.URI` (navigation), and a list's item file is named after its type (feature template).

### Build Status
- `./gradlew assemble check --rerun-tasks`: passed, 648 tasks executed. Four APKs (two brands, debug and release with R8).
- Tests: domain 99, testing 7, adapter 21, history 14, night detail 8, app 9 per brand, build-logic 15; no failures.
- Merged app manifests carry the adapter's backup rules and each brand's scheme.
- Not run: the app on a device or emulator (none on this machine); release builds at runtime; the app's release unit tests.

### Suggested Branch
`feature/f7/t1-history-night-detail` → merged into `feature/f7-history-night-detail`

### Suggested Commit
`F7-T1 — History → Night detail`

### Next Session
- The owner merges `feature/f7-history-night-detail` → `main`, after CI passes on GitHub.
- Plan F8 (Statistics) as a tracker, or the M3 feature the owner picks.

### Open Questions
- Install an emulator image so the app can be run and looked at?
- Move the build to JDK 21 (Robolectric on the target SDK)?
