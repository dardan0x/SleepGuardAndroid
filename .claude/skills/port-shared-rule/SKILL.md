---
name: port-shared-rule
description: Use when SleepGuardAndroid needs a night rule that the iOS app already has (episodes, snoring time, score inputs or formula, save rules, detection state machine). Ports the Swift rule and its tests to :core:domain so both platforms compute the same results.
---

# Port a shared rule

The iOS app keeps its night rules in the Swift module SleepCore. On this machine it is checked out at `../SleepGuardShared/Sources/SleepCore`, with tests in `../SleepGuardShared/Tests/SleepCoreTests`. That checkout is read-only: never modify it.

## Steps

1. **Read** the Swift rule, everything it calls, and its tests. List the constants and edge cases.
2. **Write** the Kotlin rule in `core/domain/src/main/kotlin/com/dardan/sleepguard/core/domain/rules/`.
   - Pure: no clock, no I/O.
   - The same constants, with names close enough to compare side by side.
   - Swift types map to: `Date` → `java.time.Instant`, `TimeInterval` → `kotlin.time.Duration`, `UUID` ids → value classes (`NightId`, `NightEventId`), value structs → `data class` (a plain class with `equals` when the Swift initializer normalizes its input, as `NightEpisode` sorts its events).
3. **Port the tests** case for case, with the same inputs and the same expected numbers. Name the Swift test in the Kotlin test's KDoc:
   ```kotlin
   /** The cases are SleepCore's `SleepScoreFormulaTests` on iOS, unchanged. */
   ```
   Fixtures come from `Sample` in `:core:testing`, which has SleepCore's `Sample` start and defaults; add any the Swift tests use.
4. **Run** `./gradlew :core:domain:test`.

## Rules

- A failing ported test means the port is wrong. Never change an expected value to make it pass.
- If the Swift rule depends on something Android lacks (Apple's classifier confidence scale, for example), stop and write down the difference for the owner. Don't invent a substitute.
- Record in the task's tracker notes which Swift files were ported and from which commit of the iOS repository.
