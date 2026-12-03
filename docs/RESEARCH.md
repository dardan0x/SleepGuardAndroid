# Research (F1-T1)

The evidence behind `ARCHITECTURE_PLAN.md`. Every fact here was checked against its source on **2026-12-02**; where something could not be checked, it says so. Re-check versions before adopting a newer one (`coding-standards.md`, "Dependency updates", from F2).

## 1. Method

| Source | How it was read |
|---|---|
| SleepGuard for iOS | Architecture notes and decision records, the domain's ports and use cases, the recording session, brand composition, the feature module list |
| SleepGuardShared | `SleepCore`: `Night`, `NightEvent`, `NightSummary`, `NightEpisode`, `Night+Metrics`, `SnoringEpisodes`, `SleepScore`, `SleepScoreConfig`, `SaveRules`, value types, `CaptureSample`, `SleepPreferences`; tests `SleepScoreFormulaTests`, `ScoreGoldenTests`, `NightFixtures` |
| Versions | `maven-metadata.xml` from Google Maven, Maven Central and the Gradle Plugin Portal; `services.gradle.org` for Gradle. Pre-releases filtered out unless named |
| Platform rules | developer.android.com (AGP 9 and 9.5 release notes, built-in Kotlin, Room 3 release notes, Navigation 3 guide and deep links, foreground service restrictions), the Android Developers blog (Room 3.0, Navigation 3 stable) |
| Reference apps | Shallow `git clone` of each repository; build files, version catalogs, module lists and the source files named below were read. Nothing is claimed about a project beyond what was read |
| Claude Code tooling | Shallow clones of `anthropics/claude-plugins-official`, `android/skills`, `chrisbanes/skills`; GitHub API for existence, stars, last push and archive state of every other repository named |

## 2. Versions (stable unless stated)

| Component | Version | Source | Notes |
|---|---|---|---|
| Gradle | 9.9.3 | services.gradle.org (`current`) | Wrapper pinned with SHA-256 `4f2135b7…2b1e4b` |
| Android Gradle Plugin | 9.5.3 | Google Maven | Needs Gradle ≥ 9.6 and JDK ≥ 17; max API 37 (AGP 9.5 release notes). Compiles Kotlin itself ("built-in Kotlin", AGP 9.0+; needs KGP ≥ 2.2.10) |
| JDK | 17 (minimum), 21 works | Local: Homebrew 17.0.19, Android Studio JBR 21.0.10 | Bytecode target 17 |
| Kotlin (KGP) | 2.5.0 | Maven Central | On the build classpath, so AGP's built-in Kotlin uses it |
| KSP | 2.3.14 | Maven Central | KSP2 is versioned independently of Kotlin; Google's AGP 9 skill requires ≥ 2.3.6 |
| compileSdk / targetSdk | 37 (minor 2) / 36 | Google's SDK repository lists `android-37.2` as stable (2026-12-03); AGP installed it on first build | Raised from 36.1 in F4: Compose BOM 2026.12.00 and androidx.core 1.19 declare a minimum compileSdk of 37.1 in their AAR metadata, so 36.1 fails `checkDebugAarMetadata`. targetSdk (the behaviour changes) stays 36 |
| minSdk | 30 (proposed) | — | Decision in the plan (§ 14) |
| Compose BOM | 2026.12.00 | Google Maven | UI 1.13.1, Material 3 1.5.0 |
| Activity | 1.13.0 | Google Maven | |
| Lifecycle | 2.11.1 | Google Maven | `lifecycle-runtime-compose`, `-viewmodel-compose`, `-viewmodel-navigation3` |
| Navigation 3 | 1.2.2 | Google Maven | Stable since 1.0 (Nov 2025). Deep links (`DeepLinkRequest`, `UriDeepLinkMatcher`) since 1.2.0 |
| Navigation Compose (Nav 2) | 2.10.2 | Google Maven | Evaluated, not chosen |
| Room 3 | 3.0.3 (Sep 2026) | Google Maven | New package `androidx.room3`, KSP only, Kotlin codegen, coroutine-only DAOs, a `SQLiteDriver` required. 3.1 is alpha. Room 2.8.5 is the previous line |
| SQLite driver | `androidx.sqlite` 2.7.1 | Google Maven | `sqlite-framework` (`AndroidSQLiteDriver`) or `sqlite-bundled` |
| DataStore | 1.3.0 | Google Maven | For preferences (F11) |
| WorkManager | 2.12.0 | Google Maven | Deferrable work only (§ plan 9) |
| Media3 | 1.11.1 | Google Maven | Clip playback (F10) |
| Health Connect client | 1.1.0 | Google Maven | 1.2.0 is alpha |
| LiteRT | 2.4.1 | Google Maven (`com.google.ai.edge.litert:litert`) | TFLite's successor; 16 KB page-size aligned (Somn's catalog notes `org.tensorflow:tensorflow-lite` 2.16.1 is not) |
| Coroutines | 1.11.0 | Maven Central | |
| kotlinx.serialization | 1.13.0 | Maven Central | Navigation keys |
| Hilt / Dagger | 2.60.1 | Maven Central | Evaluated, not chosen |
| Koin | 4.2.2; compiler plugin 1.2.3 | Maven Central | Evaluated, not chosen. The compiler plugin's checks were not evaluated in depth |
| Metro | 1.6.1 | Maven Central (`dev.zacsweers.metro`) | Evaluated; the named upgrade path (plan § 6) |
| JUnit 4 | 4.13.2 | Maven Central | JUnit 6.1.3 exists; Robolectric and Compose's test rule run on JUnit 4 |
| Robolectric | 4.18.1 | Maven Central | Runs SDK 35 and below on Java 17; SDK 36 and later need Java 21 (its `DefaultSdkProvider`; found in F6) |
| Turbine | 1.2.1 | Maven Central | |
| MockK | 1.14.13 | Maven Central | Not adopted (fakes policy) |
| Roborazzi | 1.80.0 | Maven Central | Screenshot tests, later |
| Molecule | 2.3.0 | Maven Central | Element X's presenters; not adopted |
| Konsist | 0.18.1 | Maven Central | Architecture tests; not adopted (plan § 11) |
| detekt | 2.0.0-alpha.7 (`dev.detekt`) | Plugin Portal | 1.23.8 is the last stable; built for Kotlin 2.0. The 2.0 alphas track current Kotlin (exact version not checked); used in production builds by Element X (alpha.6) and Thunderbird (alpha.6) |
| ktlint | 1.8.0 | Maven Central | Through Spotless 8.9.0 |
| dependency-analysis plugin | 3.9.0 | Plugin Portal | Candidate for later (plan § 11) |

Proved locally: Gradle 9.9.3 + AGP 9.5.3 + Kotlin 2.5.0 + KSP 2.3.14 + Room 3.0.3 + detekt 2.0.0-alpha.7 + Spotless 8.9.0 configure together, and the drafted `:core:domain` and `:core:testing` compile with 28 passing tests (re-run with `--rerun-tasks`). `:adapter:persistence` **fails** in Room's KSP step when forced to re-run: Room 3's `@Relation` takes `parentColumns`/`entityColumns` (arrays), the draft used Room 2's `parentColumn`/`entityColumn`. An earlier "compiles" was a cached result. Not yet proved: detekt, Spotless and Lint actually running, Robolectric on SDK 36, Compose on the BOM above. (F4 proved the first three. F6 fixed the `@Relation` names and found that Robolectric needs Java 21 for SDK 36, so tests run SDK 35.)

## 3. Reference projects

Each was cloned on 2026-12-02. "Read" lists what the claims rest on.

### Now in Android — https://github.com/android/nowinandroid

- **Last commit:** 2026-10-20. **Read:** `settings.gradle.kts`, `gradle/libs.versions.toml`, `build-logic/convention`, `core/navigation`, `feature/foryou/{api,impl}`, `feature/topic` navigation, `core/domain/build.gradle.kts`, `core/testing`, `ForYouViewModel`, the two `docs/*LearningJourney.md`.
- **Architecture:** layered (UI, optional domain, data), offline-first. **Notably not hexagonal:** `core:domain` declares `api(projects.core.data)`, and the repository interfaces (`NewsRepository`, …) live in `core:data`. The domain depends on the data layer.
- **Modules:** 36: `core:*` by technical concern (`common`, `data`, `database`, `datastore`, `designsystem`, `domain`, `model`, `navigation`, `network`, `ui`, `testing`, …), `feature:<name>:api` (navigation keys) and `:impl` (screens, ViewModels, entries), `sync:work`, `benchmarks`, `lint`.
- **DI:** Hilt 2.59, KSP; assisted injection for ViewModels that take a navigation key (`hiltViewModel<TopicViewModel, Factory>(key = id) { it.create(id) }`).
- **Navigation:** Navigation 3 1.2.0. `core:navigation` holds a `Navigator` over a `NavigationState` with one back stack per top-level destination; features expose `EntryProviderScope.xEntry(navigator)` and call other features' `navigateToX` extension functions (`feature:foryou:impl` depends on `feature:topic:api`).
- **Testing:** hand-written test doubles (`TestNewsRepository`, …) in `core:testing`, no mocking library; `MainDispatcherRule`; Robolectric; Roborazzi screenshots; Jacoco.
- **State:** `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), …)`.
- **Learn:** convention plugins per module kind; a version catalog; test doubles over mocks; `core:testing`; Nav3 entry decorators for saved state and ViewModel scope; `WhileSubscribed` state.
- **Don't copy:** the domain-on-data dependency; repository interfaces in the data module; feature-to-feature `api` dependencies (features know each other's keys); the module count (36) for an app with a smaller surface; Firebase and flavors for demo/prod.
- **Suitable for SleepGuard?** As the reference for **build and tooling conventions, Nav3 mechanics and testing doubles**: yes. As the reference for **layering**: no.

### Bitwarden — https://github.com/bitwarden/android

- **Last commit:** 2026-12-02. **Read:** `settings.gradle.kts`, catalog, `ui/.../BaseViewModel.kt`.
- **Modules:** 11 by layer (`app`, `core`, `data`, `network`, `ui`, `authenticator`, `testharness`, `detekt-rules`, …), not by feature.
- **DI / nav / tests:** Hilt 2.60.1; Navigation 3; MockK, Turbine, Robolectric; detekt 1.23.8 with custom rules.
- **Presentation:** an MVI-style `BaseViewModel<State, Event, Action>`: a `StateFlow` of state, a `Channel` of one-shot events, an action channel processed in order.
- **Learn:** custom detekt rules for house conventions; a test harness module.
- **Don't copy:** the event `Channel` (Google's guidance is to model UI events as state; a `Channel` loses events while nobody collects); the base-class hierarchy; layer modules (every feature change touches several).
- **Suitable?** Partly: a production security-sensitive app on today's stack, useful for comparison.

### Element X Android — https://github.com/element-hq/element-x-android

- **Last commit:** 2026-12-02. **Read:** catalog, `features/` list, `libraries/architecture/Presenter.kt`, `LogoutPresenter`, its tests, `docs/_developer_onboarding.md` (architecture section).
- **Modules:** ~273 Gradle files; `features/<name>/{api,impl,test}`, `libraries/*`.
- **DI:** Metro 1.6.0 (compile-time, a Kotlin compiler plugin; no KSP). **Navigation:** Appyx `Node`s; a parent node knows only its children, which is close to a coordinator. **Presentation:** compose-runtime presenters (`fun interface Presenter<State> { @Composable fun present(): State }`), no AndroidX `ViewModel`; tested with Molecule + Turbine.
- **Quality:** detekt 2.0.0-alpha.6, ktlint, Konsist tests, Paparazzi, Maestro.
- **Learn:** `api`/`impl`/`test` per feature for a very large team; Metro in production; Konsist as executable conventions; detekt 2 alpha is workable in production builds.
- **Don't copy:** Appyx (a niche navigation library replacing Jetpack's); Compose-runtime presenters (powerful, but a second mental model next to ViewModel and harder to onboard); the module granularity.
- **Suitable?** As evidence for Metro and detekt 2: yes. As a template: no, it's built for a much larger team.

### Thunderbird for Android — https://github.com/thunderbird/thunderbird-android

- **Last commit:** 2026-12-02. **Read:** catalog, top-level folders, `docs/architecture/README.md`, `module-structure.md` (headings and key rules), `AGENTS.md` (opening), the Konsist module.
- **Shape:** **white-label** (`app-thunderbird`, `app-k9mail`) with an `app-composition` module; `feature:<name>:api` / `:internal` (renamed from `:impl` by their ADR-0009); `core:*`, `library:*`, `legacy` being migrated.
- **DI:** Koin (BOM 4.2.2). **Navigation:** Navigation Compose 2.10.2. **Tests:** Mockito, Turbine, Robolectric. **Quality:** detekt 2.0.0-alpha.6 + compose rules, Konsist (`ValidateMviConventions`), ADRs, RFCs, an `AGENTS.md` for AI agents.
- **Learn:** the closest match to this project's *process* (ADRs, agent rules, white-label); "everything `internal` in an implementation module, except what DI needs".
- **Don't copy:** Koin's runtime resolution; Mockito; the api/internal split for every module.
- **Suitable?** As a reference for **documentation, agent rules and white-labelling**: yes.

### Somn — https://github.com/Vic-41148/somn

- **Last commit:** 2026-11-28. **Read:** module list, catalog, manifests (service types), `core/audio` (YAMNet labels, `AudioRecord` setup), `core/domain` build file and packages, the foreground-service test.
- **Why it matters:** the only active open-source Kotlin **sleep tracker that classifies audio** found. YAMNet (`yamnet.tflite`, 521 AudioSet classes, `Snoring`/`Snort` mapped to snoring) on LiteRT 2.1.5; `AudioRecord(MediaRecorder.AudioSource.MIC, …)`; a foreground service of type `health|microphone|specialUse`; a unit-tested decision table for `startForeground`'s type per SDK level and granted permissions; a note that `org.tensorflow:tensorflow-lite` 2.16.1 isn't 16 KB-aligned.
- **Shape:** 14 modules (`core:{data,domain,audio,ui,notifications,health}`, `feature:*`); Hilt 2.60.1; Navigation Compose 2.8.5; Room 2.8.5; AGP 9.5.1.
- **Don't copy:** a domain module that depends on `core-ktx` (Android in the domain); an Android `Context` in audio controllers; GPL-3.0 code (**read for ideas only; no code may be copied**).
- **Suitable?** As a **platform reference** for microphone, classifier and service handling: yes. As an architecture reference: no.

### Smaller references

| Project | Last commit | Read | Take |
|---|---|---|---|
| Fossify Voice Recorder — https://github.com/FossifyOrg/Voice-Recorder | 2026-11-24 | Manifest, recorder classes | A shipped `microphone` foreground service with `FOREGROUND_SERVICE_MICROPHONE`; single module. GPL: ideas only |
| Plees Tracker — https://github.com/vmiklos/plees-tracker | 2026-12-02 | Settings, manifest | A long-running sleep tracker as a `specialUse` service; single module |
| Pokedex Compose — https://github.com/skydoves/pokedex-compose | 2026-04-10 | Catalog, module list | AGP 9.0.1, Hilt, Nav 2.9.7, 37 modules; a showcase, not a product. Not selected |
| architecture-samples — https://github.com/android/architecture-samples | 2025-07-17 | Catalog | Stale (Kotlin 2.1, Room 2.6); not selected |

**Searched, not found:** a well-architected open-source Android snore detector. GitHub's results (`snore detection android`) are 2017 Java prototypes or have no stars.

### Selected references

1. **Now in Android**: build conventions, Navigation 3 mechanics, test doubles, `core:testing`.
2. **Thunderbird**: documentation, ADRs, agent rules, white-label composition.
3. **Somn**: the platform side of overnight audio (service, permissions, classifier).
4. **Element X**: evidence for Metro and detekt 2 alpha in production.

None of them is hexagonal.

## 4. Claude Code tooling

### Official Anthropic (`anthropics/claude-plugins-official`, 48,991 stars, pushed 2026-12-02)

| Plugin | What it says it does (its `plugin.json`) | Verdict |
|---|---|---|
| `kotlin-lsp` | Kotlin language server: definitions, references, diagnostics. Needs `brew install JetBrains/utils/kotlin-lsp` | **Install** |
| `security-guidance` | Pattern warnings on edits, diff review on Stop, a commit reviewer | **Install** (audio, files and permissions are privacy-sensitive) |
| `pr-review-toolkit` | Review agents for comments, tests, error handling, type design, quality | **Install** |
| `claude-md-management` | Audit CLAUDE.md, capture session learnings | **Install** (keeps AGENTS.md/CLAUDE.md honest) |
| `code-review`, `code-simplifier`, `feature-dev`, `hookify`, `commit-commands`, `skill-creator` | As named | Optional. `/code-review` and `/simplify` already ship with Claude Code; `feature-dev` overlaps our own feature workflow; `commit-commands` conflicts with "commit only on the owner's yes" |
| `context7` (external) | Hosted docs lookup MCP | Optional; sends queries to a third party |

### Official Google (`android/skills`, 10,842 stars, pushed 2026-11-23)

Agent skills from developer.android.com, "focused on workflows where evaluations show LLMs underperform". Installed with the `android` CLI (`android skills add <name> --project=.`) or by copying into `.claude/skills/`.

| Skill | Use here |
|---|---|
| `navigation/navigation-3` | **Install**: Nav3 recipes incl. deep links, multiple back stacks, ViewModel scoping (used for this research) |
| `build-system/agp/agp-9-upgrade` | **Install**: built-in Kotlin, new DSL, KSP rules |
| `testing/testing-setup` | **Install** |
| `security/android-permissions-security` | **Install** (microphone, notifications, services) |
| `device-ai/litert/litert-runtime` | **Install at F9** (LiteRT `CompiledModel` API) |
| `system/edge-to-edge` | **Install** (targetSdk 36 enforces edge-to-edge) |
| `performance/anr-audit-and-fix`, `jetpack-compose/jetpack-compose-performance` | Later, when profiling |
| `migration/ios-to-android` | Read for checklists; not installed. Its premise (port an iOS app) is the opposite of this project's |

### Community

| Repository | State | Verdict |
|---|---|---|
| `chrisbanes/skills` (1,175 stars, pushed 2026-12-02) | Personal repo of a Google Android team member; not an official Google release. Skills such as `kotlin-concurrency-and-flow`, `compose-state-and-effects`, `compose-ui-testing-patterns`, `kotlin-api-design`, `gradle-run` | **Install selectively** (the four above): review guidance that matches our rules. Pin a commit |
| `rcosteira79/android-skills` (185), `dpconde/claude-android-skill` (364, last push 2025-12-07), `haidrrrry/compose-kotlin-agent-skills` (69, "strict MVI"), `wenubey/claude-android-skills` (1) | Third-party collections | **Don't install**: overlap with the official ones, unknown review, and some prescribe patterns we reject (strict MVI) |

### MCP servers

| Server | State | Verdict |
|---|---|---|
| `mobile-next/mobile-mcp` (11,068 stars, pushed 2026-12-01) | Drives Android emulators and devices | **Configure at F7**, when there is an app to look at (needs an emulator image) |
| `JetBrains/mcp-jetbrains` (962 stars, last push 2026-01-07) | IDE bridge | Not recommended; stale |

### Project-specific skills to write (F3)

| Skill | Responsibility |
|---|---|
| `verify` | Run `assemble` for every brand variant and `check`; summarise failures by rule; never mark a task done on red |
| `new-feature-module` | Scaffold a feature module from `feature-template.md`: build file with the feature convention, ViewModel, UI state, stateless screen, route, tests, the app wiring stub |
| `port-shared-rule` | Port a SleepCore rule: read the Swift source and its tests, write the Kotlin rule, port the tests and goldens unchanged, cite the Swift files |
| `session-handover` | Write the session fragment and the handover in the required shape; update both trackers |
