---
date: 2026-12-03
feature: F4
branch: feature/f4/t1-build-foundation
title: Build foundation
---

### Completed
- **F3 merged** (pull request #3); `feature/f4-build-foundation` created and pushed.
- **F4-T1:**
  - the build setup brought back from the draft and reviewed (wrapper, catalog, `build-logic`, detekt config, root files), without modules;
  - the 200-line file limit added to `checkSourceRules`, and unit tests for the module and source rules (15 tests);
  - every rule proved by a deliberate violation;
  - CI added.

### Technical Details
- **Proofs** ran on a scratch copy of the build with six throwaway modules (`:core:domain`, `:core:testing`, `:core:designsystem`, `:adapter:probe`, `:feature:probe`), so the repository never held them:
  - P1: `:adapter:probe` → `:feature:probe` fails at configuration with the rule in the message.
  - P2–P3: explicit API holds in an Android library, a feature and a JVM library, so the draft's open question is settled: AGP's built-in Kotlin exposes a `KotlinProjectExtension`.
  - P4: warnings are errors in Android and JVM compiles. An unused local variable is no longer a compiler warning in Kotlin 2.5; a deprecated call is.
  - P5–P6: `GlobalScope` and a 201-line file fail `checkSourceRules`.
  - P7–P9: detekt, Lint (`DefaultLocale`, a warning by default) and Spotless each fail `check`.
- **compileSdk 37.2:** 36.1 failed `checkDebugAarMetadata` for 13 Compose and androidx.core artifacts. AGP installed platform 37.2 itself, under the accepted SDK license.
- **detekt 2.0** rejects 1.x setting names; the config now holds only real deviations.
- **Wrapper jar:** the drafted jar matched no Gradle 9.9.3 checksum; regenerated with 9.9.3.
- **F3 fix:** the `build/` ignore rule had hidden two reference pages of the vendored `agp-9-upgrade` skill.

### Files Changed
| File | What Changed |
|------|--------------|
| `gradlew*`, `gradle/`, `gradle.properties`, `.editorconfig` | New: wrapper, catalog (compileSdk 37.2), build settings, style |
| `settings.gradle.kts`, `build.gradle.kts` | New: no modules yet; root `check` runs Spotless and `build-logic` tests |
| `build-logic/` | New: convention plugins, module rules, source rules with the file-length limit, unit tests |
| `config/detekt/detekt.yml` | New: detekt 2.0 deviations |
| `.github/workflows/ci.yml` | New: CI |
| `AGENTS.md`, `CLAUDE.md`, `.claude/skills/verify`, `new-feature-module` | compileSdk, the 200-line rule, verification without `:app` |
| `.gitignore`, `.claude/skills/agp-9-upgrade/references/android/build/` | Re-included the vendored pages |
| `docs/RESEARCH.md` | compileSdk row corrected |
| `docs/features/f4-build-foundation.md` | Feature doc |
| `docs/trackers/f4-…`, `f5-…`, `FeatureTracker.md`, `Roadmap.md` | F4 Done, F5 unblocked, resume point |

### Architecture Decisions
- No new ADR. ADR 0011 (local) now records compileSdk 37.2, with targetSdk unchanged.

### Build Status
- `./gradlew help`: passed.
- `./gradlew check --rerun-tasks`: passed; `build-logic` 15/15 tests.
- A second `check`: configuration cache reused.
- Not run: `assemble` (no `:app` yet), CI (first runs on this push), anything on a device.

### Suggested Branch
`feature/f4/t1-build-foundation` → merged into `feature/f4-build-foundation`

### Suggested Commit
`F4-T1 — Build foundation`

### Next Session
- The owner merges `feature/f4-build-foundation` → `main`, after CI passes on GitHub.
- **F5-T1:** Domain. Bring `core/` back from the draft folder, include `:core:domain` and `:core:testing`, and get the drafted code through F4's checks.

### Open Questions
- None blocking. compileSdk 37.2 can be reverted if the owner prefers older Compose and androidx.core releases.
