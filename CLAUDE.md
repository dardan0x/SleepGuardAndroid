# CLAUDE.md

SleepGuardAndroid: SleepGuard as a native Android app. Interim file; F3 replaces it with the full `AGENTS.md` (mirrored here).

## Every session, and whenever the owner says "continue"

1. Read the **Resume point** at the top of `docs/FeatureTracker.md`.
2. Read the latest fragment in `docs/sessions/`.
3. Follow `docs/CODING_WORKFLOW.md`, which holds the whole process: one task at a time, the steps (`building`, `awaiting-approval`, `awaiting-github-merge`), the branch model, what to update and when.

## Never

- Commit a task before the owner says "go on". Open a pull request, merge into `main`, force-push or delete a pushed branch without being asked.
- Add AI attribution to commit messages.
- Modify the iOS app's repositories (read-only references).

## Build and verify (from F4)

```bash
./gradlew assemble   # every brand variant
./gradlew check      # format, detekt, source rules, tests, Lint
```
