# F5 — Domain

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

The night and everything computed from it, in pure Kotlin on the JVM: entities, the rules (episodes, snoring time, score) ported from SleepCore so both platforms score a night the same way, the ports the app needs, the use cases that apply a policy or coordinate ports, and a fake plus a contract for every stateful port.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F5-T1 | Domain | Domain | In Progress | F4-T1 | :core:domain, :core:testing | 2026-12-03 | — |

## Task Details

### F5-T1 — Domain

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/domain-layer.md`, `testing-strategy.md` |
| Status | In Progress |
| Started | 2026-12-03 |
| Completed | — |

**Acceptance Criteria:**
- [ ] `:core:domain` is a JVM module with no Android or framework dependency (coroutines only)
- [ ] `Night`, `NightEvent`, `NightSummary`, `NightEpisode`, `RecordingGap`, `StageStats` and the value types match SleepCore's fields and invariants
- [ ] Rules ported: snoring episodes, snoring duration (gaps), event count, score inputs, the score formula and config, save rules; SleepCore's formula cases and the golden night (score 81) pass unchanged
- [ ] Ports `NightRepository`, `ClipFileStore`; use cases only where a policy or two ports are involved (load detail, delete nights, commit night)
- [ ] `:core:testing`: a fake per port, `NightRepositoryContract`, fixtures mirroring SleepCore's, `MainDispatcherRule`
- [ ] Tests run on the JVM in seconds; none sleeps or reads the clock

**Prompt Used:**
_(filled after task completion)_

**Notes:**
- **From F4:** add `:core:domain` and `:core:testing` to `settings.gradle.kts`. The drafted code has not yet met F4's checks (Spotless, detekt 2.0, explicit API, warnings as errors, the 200-line limit, source rules).
- **Drafted 2026-12-02, uncommitted, in `../SleepGuardAndroid-draft/` (moved out of the repo; copy back at the start of this task):** everything above exists; `./gradlew :core:domain:test :core:testing:test` ran 28 tests, all passing, the golden night included. To review against the approved plan before committing.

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
