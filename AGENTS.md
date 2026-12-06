# AGENTS.md

SleepGuardAndroid: SleepGuard as a native Android app. It records a night through the microphone, detects snoring and sleep talk, keeps a clip of each event, scores the night, and shows history and trends. It is built on a hexagonal core and ships as white-label apps. `CLAUDE.md` is an exact copy of this file; keep them in sync (`AGENTS.md` wins).

## Principles

Don't assume. Don't hide confusion. Surface trade-offs.

- State assumptions before implementing. If uncertain, ask.
- If several interpretations exist, present them; don't pick silently.
- If a simpler approach exists, say so. Push back when warranted.
- Minimum code that solves the problem: no speculative features, no abstraction for single-use code, no configurability nobody asked for.
- Touch only what the task needs. Match existing style. Mention unrelated dead code; don't delete it.
- **Every type must have one job you can state in a sentence.** If a type exists only because a familiar template has it, remove it.
- Stable releases only; a pre-release needs an ADR.

## Stack

Kotlin 2.5 · Gradle 9.9 (wrapper pinned with checksum) · AGP 9.5 with built-in Kotlin · JDK 21 (required by `gradle/gradle-daemon-jvm.properties`; bytecode target 17) · Jetpack Compose (BOM 2026.12.00) · Material 3 · Lifecycle 2.11 · Navigation 3 · Room 3 (KSP) · Firebase Remote Config (BoM 35.2, ADR 0017) · Coroutines and Flow · JUnit 4, Robolectric, Turbine · Spotless + ktlint, detekt 2 (alpha, ADR 0010), Android Lint. compileSdk 37.2, targetSdk 36, minSdk 30. Versions live only in `gradle/libs.versions.toml`.

## Architecture in one page

```
:app   (flavors = brands)  Application, AppGraph (composition root), MainActivity, Navigation 3, brand folders
  ├──► :feature:*          Route + stateless Screen + ViewModel + UiState; intents out as lambdas
  ├──► :core:designsystem  theme from a brand palette; components that take values
  ├──► :adapter:*          persistence (Room 3, files); later audio, health. Implement ports
  └──► :core:domain ◄──────┘  entities, rules, ports, use cases. Pure Kotlin on the JVM
       :core:testing          fakes, port contracts, fixtures (tests only)
```

**The dependency rule:** everything points at `:core:domain`. Nothing in it knows Android, persistence, DI, navigation or brands.

| Module | May depend on | Never |
|---|---|---|
| `:core:domain` | `kotlinx-coroutines-core` | anything else |
| `:core:testing` | `:core:domain` | Android; production code (test configurations only) |
| `:core:designsystem` | Compose | domain, features |
| `:adapter:*` | `:core:domain`, the one framework it wraps | UI, features, other adapters |
| `:feature:*` | `:core:domain`, `:core:designsystem`, Lifecycle, Compose | other features, adapters, Navigation, `:app` |
| `:app` | everything | — |

**Enforced by the build.** `build-logic/.../ModuleRules.kt` checks every project dependency while Gradle configures. A forbidden one fails with the rule in the message; a module with no row fails too, so a new kind of module needs an ADR and a row. Gradle class paths don't leak, so a module can't use what it doesn't declare. `checkSourceRules` (part of `check`) catches what the compiler allows but the architecture forbids.

## Domain (`:core:domain`)

- **Entities and values** are immutable `data class`es (ids are value classes); invariants in `init`. **Rules** are pure functions; nothing reads the clock (pass an `Instant` or `Clock`). Time: `java.time.Instant`, `kotlin.time.Duration`.
- **Ports** are interfaces named for their role, no suffix (`NightRepository`, `ClipFileStore`), in the `port` package. `suspend` for one-shot work, cold `Flow` for changing data, domain types only. Each documents what it throws.
- **A use case exists only when it applies a policy or coordinates two or more ports** (`CommitNightUseCase`, `DeleteNightsUseCase`, `LoadNightDetailUseCase`). A plain read is the port in the ViewModel's constructor. Never a use case whose body is one forwarded call; a use case never calls another.
- A use case is a class named for the operation + `UseCase`, collaborators in the constructor, one `suspend operator fun invoke`.
- **Parity with iOS:** the night's rules (episodes, snoring time, score inputs, score, save rules, detection) are ported from the iOS app's SleepCore, with its tests and expected values unchanged. A failing ported test is a bug in the port. Use the `port-shared-rule` skill.
- No brand, feature flag, localized text or logging in the domain. A rule that differs per brand takes a value.

## Data (`:adapter:*`)

- One adapter module per framework. Implementations are named for their technology (`RoomNightRepository`, `FileClipStore`) and are `internal`, like records, DAOs and mappers. The module's public surface is one factory class (`PersistenceAdapters`) exposing ports.
- Framework types never cross a port; mappers are pure and round-trip tested.
- **Room 3** (`androidx.room3`): KSP, `AndroidSQLiteDriver` in production and tests, schema exported and checked in, every version bump has a migration and a migration test. Room 3's API differs from Room 2's (`@Relation(parentColumns, entityColumns)`). Saving replaces a night with its events in one transaction; deleting is all or none.
- A night is stored with its summary; lists never load events.
- Clips are app-private (`filesDir/clips`), plain file names only, excluded from cloud backup. File I/O uses an injected `ioDispatcher`.
- **Every port has a fake** in `:core:testing`. **A stateful port has a contract**, an abstract test class that the fake and the adapter both extend. A new stateful port gets one.

## Screens (`:feature:*`)

- **Every screen has a ViewModel** exposing one `StateFlow<…UiState>`. Loading, empty, loaded and error are cases of one sealed type, never separate booleans. Intents are public methods. Build with the `new-feature-module` skill.
- **A ViewModel imports Kotlin, coroutines, Lifecycle's `ViewModel` and the domain only.** No Compose, `Context` or resources (checked). It never holds navigation callbacks: it outlives the composition that would pass them.
- **UI events are state.** An alert that is due is a value in the state; dismissing it is an intent. A result that should navigate is state the route reacts to. No `SharedFlow` or `Channel` in features (checked).
- **Route + Screen.** `…Route` collects with `collectAsStateWithLifecycle()` and wires intents and the outward lambdas; `…Screen` is stateless (state and lambdas in), previewed and tested alone. No business logic in composables: decisions go to the ViewModel or a pure item builder (tested).
- Observed data: `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)`. One-shot loads with a `retry()` intent.
- Purely visual state (scroll, expansion) is `rememberSaveable` in the composable; what survives process death goes through `SavedStateHandle`.
- **Strings** are resources in the feature (or the design system); no literal in a composable; text naming the app takes the brand's name. A ViewModel never builds user-facing text.
- **Theme** comes from the brand's palette through `SleepGuardTheme`; never hard-code a colour, radius or size a token covers. Screen structure and spacing follow SleepGuard's design file.
- **Accessibility:** icon-only buttons have a `contentDescription`; a custom drawing is one semantics node with a label and a value; decorative visuals are hidden; touch targets ≥ 48 dp.
- **Limits:** a production Kotlin file has at most 200 lines (`checkSourceRules`). Split lists into an item builder.

## Navigation (`:app`)

- **Navigation 3, used only by `:app`.** Keys are `@Serializable` types in `:app` carrying ids and plain values, never domain objects. The back stacks are app-owned state: one per tab, each kept (with its entries' saved state and ViewModels) while another tab shows.
- **`AppNavigator`** is a plain class over the tabs' back stacks and the selected tab, and holds every navigation decision (Back from another tab's root goes to the start tab). Entries create the ViewModel from `AppGraph` and map a feature's lambdas to navigator calls. It is tested on a plain list, with no Compose and no spy.
- **Features never navigate:** no Navigation dependency, no `NavController`/`NavBackStack`, no `startActivity` (checked).
- **Deep links** (`<brand scheme>://night/<id>`, `…://last7nights`, …) parse to an `AppRoute`: a tab and a synthetic back stack on it (History, then the night). While a night is recording, they are held until it ends.
- Recording a night belongs to a foreground service and its session, not to a screen; screens observe it.

## Dependency injection

- **Constructor injection everywhere. One composition root, `AppGraph`, in `:app`. No DI framework** (ADR 0005).
- Modules below `:app` contain no DI annotations, container or lookups. Nothing is resolved by type at runtime: no service locator, no global container.
- `AppGraph` is built by `Application` from an `Infrastructure` (the ports: adapters in production, fakes in tests) and the brand's `BrandConfiguration`.
  - Process-scoped objects are `by lazy`.
  - ViewModels come from `AppGraph` functions called in the entry's `viewModel { }`.
  - `AppGraph` holds wiring only: no logic, no navigation, no brand `if`s.
- Android-created objects (Activity, Service, `WorkerFactory`) reach the graph through `Application`, only at those entry points.
- Switch to Metro when the graph needs scoped subgraphs or `AppGraph` passes about 300 lines.

## Concurrency

- **Every coroutine has an owner:**
  - `viewModelScope` for screens;
  - the recording service's scope, cancelled in `onDestroy`;
  - the app scope `AppGraph` owns (`SupervisorJob()`);
  - `LaunchedEffect`/`rememberCoroutineScope` for UI work only.
- No `GlobalScope`, no `runBlocking` in production code (checked).
- **Every `suspend` function is main-safe**; the class that blocks moves its own work off the main thread.
- **Dispatchers are injected** as `CoroutineDispatcher` parameters; only `:app` names `Dispatchers.IO`/`Default` (checked).
- `StateFlow` for state. `SharedFlow` only for hot broadcasts inside adapters. `Channel` only for ordered hand-offs inside a pipeline. Cold `Flow` from repositories. UI collects with `collectAsStateWithLifecycle()`.
- **Never catch `CancellationException`.** Use `suspendRunCatching`, never `runCatching`, around suspending work. Long loops check `isActive`; set an error state only if still active.
- The night runs in a `microphone` foreground service started while the app is visible. WorkManager is for deferrable housekeeping only.
- **Detection is one ordered stream:** samples → classification → one `Channel` → one coroutine running the detection state machine, which performs its outputs in order. Nothing changes detection state from a side path; clip compression and disk writes run beside it.

## Errors

- **Typed results** for outcomes the caller acts on (`CommitNightUseCase.Result.TOO_SHORT`).
- **Domain-owned exceptions** for actionable failures (`NightNotFoundException`).
- **Everything else propagates** to the ViewModel, which maps it to an error state with a retry intent.
- No `Result<T>` in port signatures. No empty or log-only catches. No log-and-rethrow at every layer. Programmer errors are `require`/`check`.
- A use case spanning two ports orders its steps so that a failure between them leaves a consistent state, and its KDoc says how.

## Testing

- **JUnit 4, `kotlin.test`, coroutines-test, Turbine, Robolectric.** Everything runs in `./gradlew check` without a device. Robolectric runs the target SDK (`androidTargetSdk`: the app's own, and set as `testOptions.targetSdk` for libraries by the convention plugins).
- **Must have tests:** rules, use cases, ViewModels (with fakes), mappers, adapters (in-memory Room, temporary folders), item builders, `AppNavigator` and deep links, and `AppGraph` built for every brand with every ViewModel factory called.
- **Screens** get Compose UI tests under Robolectric: each state renders, clicks call intents, semantics.
- **Fakes, never mocks:** no MockK or Mockito in the build. Interfaces exist only at boundaries (ports); everything else is tested as the real class.
- **No time in tests:** virtual time and `MainDispatcherRule`, never `Thread.sleep`, real delays or polling.
- **Test names** are sentences in backticks.
- **Device-only behaviour** (a real night, OEM battery managers, calls during capture) is a manual check, listed in the feature's tracker with the device it was checked on.

## Quality

- Kotlin warnings are errors; explicit API mode in libraries.
- Spotless/ktlint (Android Studio style, 120 columns), detekt, Lint with warnings as errors: all in `check`.
- Immutability by default. No `!!` in production code. No `println` (checked). No unchecked casts (checked). KDoc on public types and on every non-obvious *why*.
- **Naming:**

  | Thing | Pattern |
  |---|---|
  | Port | role (`NightRepository`) |
  | Adapter | technology + role (`RoomNightRepository`) |
  | Use case | `…UseCase` |
  | Fake | `Fake…` |
  | Contract | `…Contract` |
  | Screen | `…ViewModel`, `…UiState`, `…Route`, `…Screen` |
  | Navigation key | `…Key` |

- **Dependency updates** are deliberate changes:
  - read the release notes;
  - check the requirements (AGP, Kotlin, JDK);
  - update the catalog;
  - run the whole verification.

## Brands (white-label)

- Brands are product flavors in one dimension, `brand`: `sleepguard` and `lite` (ADR 0008).
  - The flavor entry in `app/build.gradle.kts` holds build-time identity: application id suffix, deep-link scheme.
  - `app/src/<brand>/` holds `Brand.kt` (its `BrandConfiguration`) and its resources.
- `BrandConfiguration` (palette, tabs, capability ports or `null`, capability values) has no defaults. A brand that misses a field doesn't compile.
- **No `if (brand == …)` anywhere.** Capabilities are read only in `:app`: which entries and tabs exist, and which values go into constructors. A brand without a capability doesn't link its adapter.
- Adding a brand stays one flavor entry and one folder. If a change makes it more, stop and rethink.
- Application id `com.dardan.sleepguard` (brands add a suffix).

## Platform and privacy

- **Microphone service:**
  - a foreground service of type `microphone`, with `FOREGROUND_SERVICE_MICROPHONE` and `RECORD_AUDIO`;
  - started only while the app is visible; a delayed start waits inside the running service;
  - the draft night is checkpointed and recovered after process death.
- **Permissions** are requested in context, with the reason. The app works, without recording, when the microphone is denied.
- **No user data leaves the device:**
  - the network is Firebase Remote Config's alone (ADR 0017): it fetches config and sends Firebase's installation ID; no audio, nights, health data, profile or logs;
  - only the launcher Activity is exported, plus Health Connect's privacy screen in the brands that have it (ADR 0015);
  - clips are shared via `FileProvider`, started by the user;
  - no audio, paths or health data in logs;
  - R8 in release builds;
  - no secrets in the repository.
- SDK-version branches live in `:app` or adapters, never in features or the domain.

## Never

- Commit a task before the owner says "go on". Push to `main`, open or merge a pull request, force-push, or delete a pushed branch without being asked. No AI attribution in commit messages.
- Weaken a check (suppress a rule, lower a threshold, skip or delete a test) to get green.
- Edit a ported rule's expected values to make a test pass.
- Modify the iOS app's repositories (read-only references).
- Edit a vendored skill in `.claude/skills/` (see `.claude/third-party/README.md`).
- Stage `docs/architecture/`, `docs/CODING_WORKFLOW.md` or `docs/ARCHITECTURE_PLAN.md`: they are kept local.

## Workflow and trackers

The project runs from local trackers, **one task at a time**. Detail: `docs/CODING_WORKFLOW.md`.

```
"continue" / session start   read the Resume point in docs/FeatureTracker.md and the latest docs/sessions/ fragment,
                             check git agrees, carry on from the step it names
feature start                feature branch feature/f#-short-name from an up-to-date main, start commit, push
per task                     task branch feature/f#/t#-short-description (local) → build → verify → handover → wait
owner says "go on"           trackers, session fragment, commit, merge --no-ff into the feature branch, push
feature done                 feature doc and roadmap; the owner merges the pull request into main on GitHub
```

| Step | Meaning |
|---|---|
| `building` | Task in progress |
| `awaiting-approval` | Handover given; wait for "go on" |
| `awaiting-github-merge` | Feature pushed; wait for the owner's merge, then start the next feature |

- `docs/FeatureTracker.md` and `docs/trackers/f#-*.md` are the source of truth. Update them at every step, and keep the resume point current. Use the `session-handover` skill.
- Each feature is one task (`F#-T1`) unless the owner splits it.
- Write an ADR (`docs/architecture/decision-records/NNNN-slug.md`: status, context, decision, consequences with honest costs, alternatives) when a task changes a boundary, a rule in this file, or a trade-off a reviewer would question.
- Never mark a task done without proving it: use the `verify` skill.

## Build and report

```bash
./gradlew help         # configuration; module boundaries
./gradlew assemble     # every brand variant (sleepguard, lite × debug, release)
./gradlew check        # Spotless, detekt, checkSourceRules, JVM + Robolectric tests, Lint
./gradlew spotlessApply
```

The build exists from F4; until then, tasks are documents.

Gradle runs on JDK 21 and refuses to start without one (`gradle/gradle-daemon-jvm.properties`; nothing is downloaded). It finds a JDK through `JAVA_HOME`, the usual install folders, or `org.gradle.java.installations.paths` in `~/.gradle/gradle.properties` (needed for Homebrew's `openjdk@21`, which stays out of `/Library/Java`).

A task is done only when every brand variant assembles and `check` passes.

At the end of every task, the handover gives:
- files changed, one line each;
- what was verified, and what wasn't;
- follow-ups needing a decision;
- the branch;
- the commit message `F#-T# — Short description` plus bullets.

## Claude Code tooling

| Tool | Job |
|---|---|
| Project skills: `verify`, `new-feature-module`, `port-shared-rule`, `session-handover` | This project's procedures |
| Google `android/skills`: `navigation-3`, `agp-9-upgrade`, `testing-setup`, `android-permissions-security`, `edge-to-edge` | Platform recipes (vendored, pinned) |
| `chrisbanes/skills`: Compose and Kotlin review guidance, `gradle-run` | Review checklists (vendored, pinned) |
| Plugins (`.claude/settings.json`): `kotlin-lsp`, `security-guidance`, `pr-review-toolkit`, `claude-md-management` | Code navigation, security and review passes, keeping this file honest |

**Where a skill disagrees with this file, this file wins.** For example, skills that accept event channels, Hilt or Koin recipes, or `api`/`impl` feature modules.

## Architecture reference

Local notes (`docs/architecture/`): `INDEX.md` for orientation, then:

| Note | Covers |
|---|---|
| `architecture-overview.md`, `modularization.md` | Shape and modules |
| `domain-layer.md`, `data-layer.md` | Domain and data |
| `presentation-layer.md`, `navigation.md` | Screens and navigation |
| `dependency-injection.md`, `concurrency.md`, `error-handling.md` | Wiring, coroutines, failures |
| `testing-strategy.md`, `coding-standards.md` | Tests and code quality |
| `android-platform-integration.md`, `security-and-privacy.md` | Platform and privacy |
| `brands.md`, `feature-template.md`, `rules.md` | Brands, building a feature, the review checklist |
| `decision-records/` | ADRs 0001–0016 |

Research behind the decisions: `docs/RESEARCH.md`.
