# F17 — Remote config

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | In Progress |
| **Priority** | P1 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-06 |
| **Completed** | — |
| **Feature Doc** | — |

## Summary

Firebase Remote Config, with iOS's keys and schema (`feature_flags`, `tabs`, `feature_learn`, `minimum_version`, `recommended_version`), in both brands, each with its own Firebase app. Values resolve as on iOS: a debug override (debug builds only), else the last good fetch, else the brand's built-in default. The app works offline and before the first fetch. The first feature that needs the network: an ADR covers `INTERNET`, Firebase's installation ID, and the reversal of "static per-brand configuration" and "Firebase out of scope".

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F17-T1 | Remote config and the Learn tab | Data + UI | Backlog | F16 | :core:domain, :core:testing, :adapter:remoteconfig, :app, :feature:learn | — | — |
| F17-T2 | Tabs and feature flags | UI | Backlog | F17-T1 | :app, :feature:* | — | — |
| F17-T3 | Update gate | UI | Backlog | F17-T1 | :core:domain, :app, new feature | — | — |
| F17-T4 | Debug Config screen (debug builds) | UI | Backlog | F17-T1 | :app, new feature | — | — |

## Task Details

### F17-T1 — Remote config and the Learn tab

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/data-layer.md`, `brands.md`, `security-and-privacy.md` |
| Status | Backlog |

**Acceptance Criteria:**
- [ ] ADR: `INTERNET`, Firebase (installation ID, what is sent), remote config over static per-brand values; roadmap's out-of-scope line and CLAUDE.md's "Nothing leaves the device" updated
- [ ] A remote config port in the domain (iOS's values: flags, tabs, Learn, update gate), its fake and a contract
- [ ] `:adapter:remoteconfig` behind it: Firebase Remote Config, fetched at launch and when the app comes to the front (1 h in release, every time in debug), last good fetch kept, built-in defaults
- [ ] iOS's decoding rules ported with their cases: unknown keys ignored, missing keys default, `feature_learn` as an object or a plain boolean, bad JSON falls back
- [ ] The Learn tab follows `feature_learn` (visibility, URL, order); the brand's value is the default
- [ ] Both brands; works offline and with no Firebase file (each brand's `google-services.json` comes later from the owner)
- [ ] Every brand variant assembles; `./gradlew check` green; emulator checked

### F17-T2 — Tabs and feature flags

**Acceptance Criteria:**
- [ ] `tabs` hides and orders tabs; a set that hides every tab falls back to all, in their order (iOS)
- [ ] `feature_flags` hides what iOS hides today: `sleepBriefing` (the briefing) and `notifications` (Android's notification ask); every other flag is read and changes nothing yet (owner, 2026-12-06)
- [ ] Changes apply when the app next comes to the front; a night under way is never interrupted

### F17-T3 — Update gate

**Acceptance Criteria:**
- [ ] SleepCore's version comparison ported with its tests
- [ ] Below `minimum_version`: a blocking update screen; below `recommended_version`: a dismissible prompt, once per recommended version
- [ ] Never over a night under way

### F17-T4 — Debug Config screen

**Acceptance Criteria:**
- [ ] Debug builds only: Settings → Debug Config flips flags, tabs and Learn locally; overrides kept until "Reset All Overrides", ahead of remote values
- [ ] Release builds don't contain it (checked)

## Notes
- Owner (2026-12-06): Firebase as iOS (same project and keys); all four parameter groups; both brands; flags gate what iOS gates today; a debug screen; build before the `google-services.json` files exist.
- iOS references: `SleepGuard/RemoteConfig/RemoteConfigLoader.swift`, `Packages/Config/Sources/AppConfig.swift`, `docs/remote-config-schema.md`.
