---
name: verify
description: Use before marking any SleepGuardAndroid task done, before a handover, or when asked to check that the project builds. Builds every brand variant and runs every check, then reports failures grouped by rule. Never reports success on a red build.
---

# Verify

Proves the working tree meets the bar a task must clear before its handover.

## Steps

1. **Boundaries and configuration:** `./gradlew help`. A forbidden module dependency fails here, naming the rule (`ModuleRules.kt`).
2. **Every brand variant:** `./gradlew assemble`. This builds `sleepguard` and `lite`, debug and release. Until `:app` exists (F7) there is no variant to build: say so.
3. **Every check:** `./gradlew check`. This runs formatting (Spotless/ktlint), detekt, `checkSourceRules`, the JVM and Robolectric tests, Lint, and `build-logic`'s own tests.
4. **Formatting fix, only if step 3 failed on formatting:** run `./gradlew spotlessApply`, show the diff, and run step 3 again.

Run Gradle through the `gradle-run` skill's guidance: one invocation at a time, read the first failure before re-running, no `--continue` loops.

## Report

| Item | Report |
|---|---|
| Each step | Passed or failed |
| Tests | Counts per module, from `**/build/test-results/**/*.xml` (`build-logic/convention` included) |
| Failures | Grouped by rule, quoting the message and the file and line |
| Not verified | Anything not verified (device-only behaviour, an emulator that isn't installed) |

## Rules

- A step that didn't run is reported as not run, never as passed.
- A cached result is not proof after a toolchain or generated-code change: re-run that step with `--rerun-tasks`.
- Never weaken a check (suppress a rule, lower a threshold, skip a test) to get green. If a rule is wrong, say so and propose an ADR.
- A task that changes only documents: say so and verify the documents against their sources instead.
