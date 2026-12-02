# Coding workflow

How work moves from the roadmap to a merged change. `AGENTS.md` (mirrored as `CLAUDE.md`, from F3) holds the rules for the code; this file holds the process.

## Where state lives

| File | Holds | Updated |
|---|---|---|
| `docs/Roadmap.md` | Milestones and features, one line each | When a feature starts or ships |
| `docs/FeatureTracker.md` | Dashboard, active task, up next, blockers, activity log | After every task |
| `docs/trackers/f#-name.md` | One feature: tasks, acceptance criteria, notes | After every task in that feature |
| `docs/sessions/YYYY-MM-DD-slug.md` | What one sitting did, ending with the handover | End of every session |
| `docs/features/f#-name.md` | What shipped: files, routes, state, edge cases | When a feature is done |
| `docs/architecture/decision-records/NNNN-slug.md` | A decision and its trade-offs | When a boundary or rule changes |

The local trackers are the source of truth. There is no external board.

## Session start

1. Read `docs/FeatureTracker.md`: active task, up next, blockers.
2. Read the tracker of the feature you'll work on, and the architecture note its task points at.
3. Pick the highest-priority unblocked task. **One task at a time.**

## Per task

1. **Before coding**
   - Set the task to "In Progress" in the feature tracker and in `FeatureTracker.md` (with the start date).
   - Read the acceptance criteria. If one is unclear or looks wrong, ask before building.
   - For a non-trivial task, plan first: which modules change, which tests prove it.
2. **Build it**
   - Follow `docs/architecture/feature-template.md` order (from F2): domain, adapter, screen, wiring.
   - Branch: `feature/f#/t#-short-description`, from `main`.
3. **Verify**
   - Build every brand variant: `./gradlew assemble` (both `sleepguard` and `lite`, debug and release).
   - `./gradlew check`: formatting, detekt, the architecture's source rules, unit tests (JVM and Robolectric), Android Lint. Module boundaries are checked while Gradle configures, so any build proves them.
   - Tick each acceptance criterion only when you have seen it hold. If something could not be verified (for example, needs a real device or an emulator), write that down instead of ticking.
4. **After verified**
   - Tracker: status "Done", completion date, notes (decisions, deviations, anything left out).
   - `FeatureTracker.md`: counts, progress, activity log line, "Up Next".
   - Check whether the task unblocked others.
5. **Commit** only after the owner says yes. Message: `F#-T# — Short description` plus bullets. No AI attribution.

Until F4 ships, tasks are documentation; "verify" means the documents' facts were checked against their sources, and the drafted code still builds.

## Feature done

When every task in a feature is Done:

1. Write `docs/features/f#-name.md`:
   - **Files:** every file created or changed, with its purpose
   - **Routes:** intents a screen emits and how the app's navigation handles them
   - **State:** what state exists, who owns it, how long it lives
   - **Ports and use cases:** added or changed
   - **Brand differences:** capabilities read, and where
   - **Edge cases:** how each is handled
   - **Tasks completed**
2. Update `docs/Roadmap.md` and the feature row in `FeatureTracker.md`.
3. Correct any architecture note the feature proved wrong.

## Session end

Always, even mid-feature:

1. Write a fragment in `docs/sessions/` (template in its README). One sitting, one file, no session number.
2. Give the owner the **handover**: files changed (one line each), what was verified and what was not, follow-ups needing a decision, suggested branch, suggested commit.

Never end with just "done".

## Git

- `main` holds only reviewed, committed work. Every task gets a branch `feature/f#/t#-short-description` from `main`; the owner merges.
- Commit and push only when the owner says yes. Nothing outward-facing (push, remote, pull request) without asking.
- One task, one commit (or a few, all prefixed with the task ID).

## Work that touches the iOS app

- The iOS app's repositories are read-only references. Never modify them from here.
- A rule both platforms share (the score formula, detection) is ported, not redesigned: the Android tests reuse the iOS cases and goldens, so a mismatch is a parity bug. Note the iOS source file in the test.

## When to write an ADR

- A module boundary or dependency rule changes.
- A rule in `AGENTS.md` changes.
- A common pattern is adopted or rejected.
- A reviewer would reasonably ask "why not the obvious alternative?"

Keep it short: context, decision, consequences with the costs stated, alternatives.
