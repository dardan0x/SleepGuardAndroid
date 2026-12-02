# F2 — Architecture docs and ADRs

The approved architecture, written as the reference to build from: one note per topic, each saying what enforces its rules, and a decision record for every choice a reviewer would question.

## Files

| File | Purpose |
|------|---------|
| `docs/architecture/INDEX.md` | Orientation: which note to read when |
| `architecture-overview.md` | Shape, dependency rule, patterns used and not, a request's path |
| `modularization.md` | Modules, `ModuleRules.kt`, convention plugins, adding a module |
| `domain-layer.md` | Entities, rules, ports, use cases; porting a rule from the iOS app |
| `data-layer.md` | Room 3, driver, transactions, mapping, migrations, files, contract tests |
| `presentation-layer.md` | ViewModel, UI state, Route/Screen, events as state, strings, accessibility |
| `navigation.md` | Navigation 3 in `:app`, `AppNavigator`, deep links |
| `dependency-injection.md` | `AppGraph`, `Infrastructure`, scopes, the Metro trigger |
| `concurrency.md`, `error-handling.md`, `testing-strategy.md`, `coding-standards.md` | Cross-cutting rules |
| `android-platform-integration.md`, `security-and-privacy.md`, `brands.md` | Platform, privacy, white-label |
| `feature-template.md`, `rules.md` | Building a feature; the review checklist |
| `decision-records/README.md`, `0001`–`0011` | The decisions |

## Decisions recorded

Hexagonal JVM domain (0001), feature modules with build-enforced boundaries (0002), MVVM + UDF with events as state (0003), Navigation 3 in the app (0004), manual DI with Metro as the upgrade path (0005, owner), Room 3 (0006), ported night rules (0007), brands as flavors: SleepGuard and Lite (0008, owner), fakes and contracts (0009), toolchain and detekt alpha (0010), minSdk 30 and `com.dardan.sleepguard` (0011, owner).

## Edge cases

- **Plan claims that didn't hold:** the 200-line limit can't be enforced by detekt (a source rule in F4); string literals in Compose are review-only; explicit API in Android libraries must be proved in F4.

## Tasks completed

- F2-T1 — Architecture docs and ADRs (2026-12-02)
