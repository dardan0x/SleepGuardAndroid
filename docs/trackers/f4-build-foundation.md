# F4 — Build foundation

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

A Gradle build that every later task stands on: pinned toolchain, one version catalog, convention plugins per kind of module that also enforce which module may depend on which, formatting, static analysis, Lint, and CI. A forbidden dependency fails the build with the rule in the message.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F4-T1 | Build foundation | Build | In Progress | F3-T1 | build-logic, root | 2026-12-03 | — |

## Task Details

### F4-T1 — Build foundation

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/modularization.md`, `coding-standards.md`, ADR on toolchain and versions |
| Status | In Progress |
| Started | 2026-12-03 |
| Completed | — |

**Acceptance Criteria:**
- [ ] Gradle wrapper pinned with its SHA-256; JDK 17 minimum; `gradle/libs.versions.toml` holds every version, each verified on a stated date
- [ ] Convention plugins: JVM library, Android library, Compose, feature, application; Kotlin warnings are errors; explicit API mode in libraries, **proved in an Android library too** (the draft enables it only `if (this is KotlinProjectExtension)`, unverified under AGP's built-in Kotlin)
- [ ] Module boundaries enforced while Gradle configures (`ModuleRules.kt`); proved by adding a forbidden dependency and seeing the build fail, then removing it
- [ ] Source rules (`checkSourceRules`) wired into `check`; proved by a deliberate violation
- [ ] A file-length rule (200 lines for production Kotlin files) in `checkSourceRules`: detekt has no per-file length rule (`docs/architecture/coding-standards.md`)
- [ ] Spotless (ktlint), detekt, Android Lint run in `./gradlew check`, all green
- [ ] CI workflow: `check` on every push and pull request (`assemble` of every brand variant joins it when `:app` arrives in F7)
- [ ] Configuration cache on and reused

**Prompt Used:**
_(filled after task completion)_

**Notes:**
- **Scope (2026-12-03):** no modules in this task. They come back with their code (F5 `:core`, F6 `:adapter:persistence`, F7 `:app` and features). The boundary, source-rule, file-length, explicit-API and Lint proofs use throwaway modules that are removed afterwards; the rule logic itself gets unit tests in `build-logic`.
- **Drafted 2026-12-02, uncommitted, in `../SleepGuardAndroid-draft/` (moved out of the repo; copy back at the start of this task):** wrapper (Gradle 9.9.3, checksum), version catalog, `build-logic` with the five plugins, `ModuleRules.kt`, `SourceRules.kt`, detekt config, `settings.gradle.kts` with the eight planned modules, module build files. `./gradlew help` configures every module. Not yet run: `check`, detekt, Spotless, Lint, the forbidden-dependency proof, CI.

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
