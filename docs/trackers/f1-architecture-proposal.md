# F1 — Research and architecture proposal

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-02 |
| **Completed** | 2026-12-02 |
| **Feature Doc** | [f1-architecture-proposal.md](../features/f1-architecture-proposal.md) |

## Summary

One reviewed proposal for the whole Android architecture (`ARCHITECTURE_PLAN.md`, kept local): what the iOS app teaches, what changes on Android and why, the verified stack, the module structure, DI, navigation, concurrency, testing, the platform constraints that affect parity, the reference projects, Claude Code tooling, and an honest critique of every major decision. Nothing after it starts until the owner approves it.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F1-T1 | Research and architecture proposal | Docs | Done | F0-T1 | docs | 2026-12-02 | 2026-12-02 |

## Task Details

### F1-T1 — Research and architecture proposal

| Field | Value |
|-------|-------|
| Arch Ref | `docs/RESEARCH.md` |
| Status | Done |
| Started | 2026-12-02 |
| Completed | 2026-12-02 |

**Acceptance Criteria:**
- [x] `docs/RESEARCH.md`: every version checked against its repository on a stated date; every reference project inspected in its source (commit date, what was read); every Claude Code skill/plugin/MCP verified to exist
- [x] `docs/ARCHITECTURE_PLAN.md` covers: the iOS analysis (keep / translate / reconsider), the stack, the architecture (hexagonal, clean, MVVM, MVI, UDF evaluated), modules with dependency rules, DI (Hilt, Koin, Dagger, Metro, manual compared), navigation (Navigation 3 vs a coordinator), concurrency, error handling, testing, static analysis, platform integration and parity risks, security and privacy, brands
- [x] Each major decision answers the self-critique questions (why, alternatives, cost, growth, testing, modularity, disadvantages)
- [x] Open decisions for the owner are listed, each with a recommendation
- [x] The proposed F2–F7 scope matches the plan (trackers corrected if not)
- [x] The drafted code is checked against the plan; differences listed for F4–F6
- [x] **The owner approves the proposal**: pull request #1 merged 2026-12-02. The answers to its open decisions (§ R) are collected at the start of F2-T1

**Prompt Used:**
"Research, Architect and Initialize SleepGuardAndroid" (sections 1–17: research, architecture, docs, CLAUDE.md, minimal app), narrowed by the owner to "F0 + F1, then stop": the research and the proposal, nothing built.

**Notes:**
- Decisions for the owner: `ARCHITECTURE_PLAN.md` § R (11 items, each with a recommendation).
- Re-running the draft from clean (`--rerun-tasks`) showed `:adapter:persistence` fails Room's KSP step (Room 3 `@Relation` API); earlier "compiles" was cached. Recorded in F6 and corrected in both documents. Unverified claims were softened rather than kept (a test-case count, Room 2's status, Metro's 1.0 date, detekt's Kotlin version, the bundled driver's size).
- The research itself was done in the 2026-12-02 sitting, before the switch to this process: the iOS app's architecture notes, ADRs, ports, use cases and SleepCore's rules read; versions read from Google Maven, Maven Central, the Gradle Plugin Portal and services.gradle.org; Now in Android, Bitwarden, Element X, Thunderbird, Pokedex Compose, architecture-samples, Somn, Plees Tracker and Fossify Voice Recorder cloned and inspected; android/skills, chrisbanes/skills and claude-plugins-official cloned.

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
