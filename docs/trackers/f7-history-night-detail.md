# F7 — History → Night detail

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-03 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

The reference slice, as F3 was on iOS: the History list of nights, updating live, with delete; tapping a night opens its detail (score, duration, snoring time, episodes) with loading, error and retry. It exercises every architectural piece once: two feature modules with ViewModels and stateless screens, the composition root, Navigation 3 owned by the app, a deep link, two brands, and tests at every level.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F7-T1 | History → Night detail | Feature | In Progress | F6-T1 | :feature:history, :feature:nightdetail, :core:designsystem, :app | — | — |

## Task Details

### F7-T1 — History → Night detail

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/presentation-layer.md`, `navigation.md`, `dependency-injection.md`, `brands.md`, `feature-template.md` |
| Status | Backlog |
| Started | — |
| Completed | — |

**Acceptance Criteria:**
- [ ] `:core:designsystem`: the theme from a brand's palette, the few components the slice needs, accessibility labels
- [ ] `:feature:history`: ViewModel (loading, empty, loaded; delete with confirmation; failure as state), stateless screen, route composable; intents out as lambdas
- [ ] `:feature:nightdetail`: ViewModel (loading, loaded, error, retry) over `LoadNightDetailUseCase`
- [ ] `:app`: Application, the composition root (constructor injection, no container outside it), one Activity, Navigation 3 back stack owned by the app, a testable navigator, deep link `<scheme>://night/<id>` with History beneath
- [ ] Brands as product flavors (`sleepguard`, `lite`): identity in the flavor entry, runtime differences in the brand folder
- [ ] Tests: ViewModels with fakes (states, intents, cancellation), Compose UI tests on Robolectric (states, clicks, semantics), navigator and deep-link tests, a test that builds the composition root and every ViewModel factory
- [ ] Debug builds seed sample nights; release builds don't
- [ ] Every brand variant assembles; `./gradlew check` green
- [ ] Run on a device or emulator and look at both brands (or record that it couldn't be done)

**Prompt Used:**
_(filled after task completion)_

**Notes:**
- **From F6:** `:app` builds one `PersistenceAdapters(context, Dispatchers.IO)` for the process. Check the merged app manifest carries the adapter's `dataExtractionRules` and `fullBackupContent`, and that Lint is clean on it.
- **From F5:** port SleepCore's `EventFilter` and `EventListRow` (`NightEventList.swift`) with `NightEventListTests` into `:core:domain` before building the night detail's event list.
_(decisions, issues, deviations)_

---

## Update Rules (for the AI)

After completing a task in this feature:
1. Check off acceptance criteria boxes
2. Fill Started/Completed dates in task table and detail section
3. Set task Status to **Done**
4. Fill "Prompt Used" with the prompt summary
5. Add any notes about decisions or deviations
6. If ALL tasks are Done → set feature Status to **Done**, fill Completed date
7. Also update the index file (docs/FeatureTracker.md)
