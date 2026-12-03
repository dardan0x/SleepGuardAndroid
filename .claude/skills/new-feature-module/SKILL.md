---
name: new-feature-module
description: Use when SleepGuardAndroid needs a new screen family (a new :feature module) or a new screen inside one. Scaffolds the module, UI state, ViewModel, route, stateless screen, strings and tests in the project's shape, plus the wiring stubs in :app.
---

# New feature module

Builds a screen the way every screen in this project is built (`AGENTS.md`, "Screens"). Domain and adapter work comes first (`AGENTS.md`, "Building a feature"). This skill covers the screen and its wiring.

## 1. The module (only for a new family)

- Add `include(":feature:<family>")` to `settings.gradle.kts`.
- `feature/<family>/build.gradle.kts`:
  ```kotlin
  plugins { alias(libs.plugins.sleepguard.android.feature) }
  android { namespace = "com.dardan.sleepguard.feature.<family>" }
  ```
- Run `./gradlew help`. The feature convention already adds the domain, the design system, Lifecycle and the test dependencies.

## 2. The screen

In `feature/<family>/src/main/kotlin/com/dardan/sleepguard/feature/<family>/`:

| File | Content |
|---|---|
| `<Screen>UiState.kt` | `data class <Screen>UiState(val content: Content, val alert: <Screen>Alert? = null)`, with `Content` a sealed interface (`Loading`, `Empty` if the screen has one, `Loaded(…)`, `Error`) |
| `<Screen>ViewModel.kt` | `ViewModel()` subclass. Constructor: ports, use cases, plain values; never a `Context`. One `StateFlow<<Screen>UiState>`. Intents as `public fun on…()`. No Compose, Android UI, `SharedFlow` or `Channel` imports |
| `<Screen>Route.kt` | `@Composable public fun <Screen>Route(viewModel, on<Intent>: (…) -> Unit)`: `collectAsStateWithLifecycle()`, passes state and lambdas down |
| `<Screen>Screen.kt` | `@Composable internal fun <Screen>Screen(state, …lambdas)`: stateless; previews for each state |
| `<Screen>Item.kt` | Only for a list: the row type and a pure function from domain values to rows (ktlint names the file after its one class) |
| `res/values/strings.xml` | Every string the screen shows |

Keep each file to 200 lines at most (`checkSourceRules` fails past that). Put decisions in the ViewModel or the item builder, never in a composable.

## 3. Tests

In `src/test/kotlin/…`:

- **`<Screen>ViewModelTest`**:
  - Uses `@get:Rule val main = MainDispatcherRule()` and fakes from `:core:testing`.
  - Covers each state, each intent, a scripted failure (`fake.failure = IOException()`), and that cancellation never shows an error.
- **`<Screen>ScreenTest`**:
  - Runs with `@RunWith(RobolectricTestRunner::class)` and `androidx.compose.ui.test.junit4.v2.createComposeRule()` (the v1 rule is deprecated, and warnings are errors). A lazy list composes only what is on screen: scroll to a row (`performScrollToNode`) before asserting it.
  - Each state renders; clicks call the lambdas; semantics (labels, roles).
- **`<Screen>ItemsTest`**, if there is a builder.

## 4. Wiring in `:app`

- `AppGraph`: `fun <screen>ViewModel(…) = <Screen>ViewModel(…)`.
- Navigation: a `@Serializable` key, and an entry that creates the ViewModel with `viewModel { graph.<screen>ViewModel(…) }` and maps the route's lambdas to `AppNavigator` calls.
- `AppNavigator` tests for the new transitions; the `AppGraph` test calls the new factory for every brand.

## 5. Verify

Use the `verify` skill.
