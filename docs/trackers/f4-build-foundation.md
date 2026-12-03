# F4 — Build foundation

> Auto-updated by the AI after every task in this feature.

| Field | Value |
|-------|-------|
| **Status** | Done |
| **Priority** | P0 |
| **Version** | V1.0 |
| **Blocked By** | — |
| **Started** | 2026-12-03 |
| **Completed** | 2026-12-03 |
| **Feature Doc** | [f4-build-foundation.md](../features/f4-build-foundation.md) |

## Summary

A Gradle build that every later task stands on: pinned toolchain, one version catalog, convention plugins per kind of module that also enforce which module may depend on which, formatting, static analysis, Lint, and CI. A forbidden dependency fails the build with the rule in the message.

## Tasks

| ID | Task | Type | Status | Depends On | Module | Started | Completed |
|----|------|------|--------|------------|--------|---------|-----------|
| F4-T1 | Build foundation | Build | Done | F3-T1 | build-logic, root | 2026-12-03 | 2026-12-03 |
| F4-T2 | JDK 21 | Build | Done | F8-T2 | build-logic, root, CI | 2026-12-03 | 2026-12-03 |

## Task Details

### F4-T1 — Build foundation

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/modularization.md`, `coding-standards.md`, ADR on toolchain and versions |
| Status | Done |
| Started | 2026-12-03 |
| Completed | 2026-12-03 |

**Acceptance Criteria:**
- [x] Gradle wrapper pinned with its SHA-256; JDK 17 minimum; `gradle/libs.versions.toml` holds every version, each verified on a stated date
- [x] Convention plugins: JVM library, Android library, Compose, feature, application; Kotlin warnings are errors; explicit API mode in libraries, **proved in an Android library too** (the draft enables it only `if (this is KotlinProjectExtension)`, unverified under AGP's built-in Kotlin)
- [x] Module boundaries enforced while Gradle configures (`ModuleRules.kt`); proved by adding a forbidden dependency and seeing the build fail, then removing it
- [x] Source rules (`checkSourceRules`) wired into `check`; proved by a deliberate violation
- [x] A file-length rule (200 lines for production Kotlin files) in `checkSourceRules`: detekt has no per-file length rule (`docs/architecture/coding-standards.md`)
- [x] Spotless (ktlint), detekt, Android Lint run in `./gradlew check`, all green
- [x] CI workflow: `check` on every push and pull request (`assemble` of every brand variant joins it when `:app` arrives in F7)
- [x] Configuration cache on and reused

**Prompt Used:**
"continue": bring the build setup back from the draft, review it, run every check, prove each rule fails when broken, add the file-length rule and CI.

**Notes:**
- **Proofs (2026-12-03),** run on a copy of the build with six throwaway modules, never in the repository: a forbidden dependency fails while Gradle configures; a missing visibility modifier fails in an Android library, a feature and a JVM library; a deprecation warning fails Android and JVM compiles; `GlobalScope` in a feature and a 201-line file fail `checkSourceRules`; a detekt finding, a Lint warning (`DefaultLocale`) and bad formatting each fail `check`.
- **compileSdk 37.2** (was 36.1): Compose BOM 2026.12.00 and androidx.core 1.19 require at least 37.1 in their AAR metadata. targetSdk stays 36. ADR 0011 updated.
- **detekt config** rewritten for detekt 2.0 (`constructorThreshold` became `allowedConstructorParameters`, which allows up to N instead of flagging at N).
- **Wrapper jar** regenerated with Gradle 9.9.3: the drafted jar did not match 9.9.3's published checksum.
- **F3 fix:** `.gitignore`'s `build/` hid the `agp-9-upgrade` skill's `references/android/build/` pages; re-included.
- **Left open:** Spotless 8.9.0 triggers Gradle's `Configuration.setVisible` deprecation inside its ktlint step (removed in Gradle 11). CI first runs on this push.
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

### F4-T2 — JDK 21

| Field | Value |
|-------|-------|
| Arch Ref | `docs/architecture/coding-standards.md` (toolchain table), `testing-strategy.md`, ADR on toolchain and versions |
| Status | Done |
| Started | 2026-12-03 |
| Completed | 2026-12-03 |

**Description:** The build ran on JDK 17, so Robolectric ran Android 15 (its Android 16 needs Java 21) while the app targets Android 16. The owner approved moving to JDK 21 (2026-12-03). Gradle itself also deprecates daemons below Java 21 from 9.6, and Gradle 10 will require it.

**Acceptance Criteria:**
- [x] Gradle runs on JDK 21, required by the build (daemon JVM criteria in `gradle/gradle-daemon-jvm.properties`), so a JDK 17 fails at once with a clear message
- [x] CI sets up Java 21
- [x] Robolectric runs the target SDK (36) in libraries and the app; every test passes there (Android 16 runtime fetched for the first time; two Compose tests now expect the narrow no-break space Android 16 writes before AM and PM)
- [x] Bytecode target stays 17 (nothing gains from 21; Android desugars), stated where the toolchain is described
- [x] Rules and docs that say "JDK 17" updated (`AGENTS.md`/`CLAUDE.md`, catalog comments); `robolectricSdk` and the app's `robolectric.properties` removed: the target SDK is the one setting
- [x] `./gradlew assemble check` passes on JDK 21; running with JDK 17 is refused (proved)
- [x] The app still runs on the emulator, both brands

**Prompt Used:**
Owner's answer to F8's open question "Move the build to JDK 21?": "yes".

**Notes:**
- **Done:** `gradle/gradle-daemon-jvm.properties` (`toolchainVersion=21`, no download URLs: `updateDaemonJvm` generates URLs only with a toolchain resolver plugin, which the build doesn't need); CI `java-version: 21`; libraries' `testOptions.targetSdk` = `androidTargetSdk`.
- **Proved:** with only JDK 17 detectable, `./gradlew help` fails before configuring; with JDK 21 detectable, `assemble check --rerun-tasks` ran all 749 tasks (only the two Compose tests failed, fixed), then `assemble check` green.
- **Local setup (this machine, outside the repo):** `~/.gradle/gradle.properties` names Homebrew's `openjdk@21` (`org.gradle.java.installations.paths`); `AGENTS.md` "Build and report" says how.
- **ADR 0010** amended (local docs): JDK 21, bytecode 17, no auto-download, with the alternatives.
- Numbered F4-T2, not a new feature: it changes F4's toolchain decision, and a new number would shift F9–F15, which commits and session fragments already name.
