# Glassy — Project Structure

> Actual structure as of SESSION-002 (2026-12-15). **Single Gradle module (`:app`)**; every layer is a package under `com.lumina.glasswidgets.app` (ADR-015). Build outputs, `.gradle/`, `.kotlin/`, `.idea/` and `local.properties` are untracked and omitted.

## 1. Directory Tree

```text
Code/
├── app/
│   ├── build.gradle.kts                    all module configuration (SDK, Compose, Hilt, R8)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── keepRules/rules.keep        R8 keep rules (AGP 9 location)
│       │   ├── res/                        launcher icons, values/ (strings, colors, themes), values-night/, xml/
│       │   └── kotlin/com/lumina/glasswidgets/app/
│       │       ├── GlassyApplication.kt    @HiltAndroidApp
│       │       ├── MainActivity.kt         single activity
│       │       ├── MainViewModel.kt        app-level state (theme mode)
│       │       ├── di/
│       │       │   └── CoroutinesModule.kt
│       │       ├── ui/
│       │       │   └── GlassyApp.kt        Navigation 3 host
│       │       ├── core/
│       │       │   ├── common/
│       │       │   │   ├── dispatcher/GlassyDispatchers.kt
│       │       │   │   └── error/GlassyError.kt
│       │       │   ├── model/
│       │       │   │   ├── appearance/ThemeMode.kt
│       │       │   │   └── widget/         WidgetCategory, WidgetSize, GlassMaterial, WidgetIds
│       │       │   └── designsystem/
│       │       │       ├── theme/          GlassyTheme, Color, Typography, Shape
│       │       │       └── tokens/         GlassyPalette, GlassyDimens
│       │       ├── domain/
│       │       │   └── repository/ThemePreferenceRepository.kt
│       │       ├── data/
│       │       │   ├── di/DataModule.kt
│       │       │   └── repository/DataStoreThemePreferenceRepository.kt
│       │       ├── feature/
│       │       │   └── home/
│       │       │       ├── navigation/HomeNavigation.kt
│       │       │       └── presentation/HomeScreen.kt
│       │       └── widget/
│       │           └── engine/
│       │               ├── template/       WidgetTemplate, WidgetCapability
│       │               └── configuration/  WidgetConfiguration, WidgetConfigurationValidator
│       ├── test/kotlin/com/lumina/glasswidgets/app/          mirrors main packages
│       │   ├── MainViewModelTest.kt
│       │   ├── data/repository/DataStoreThemePreferenceRepositoryTest.kt
│       │   └── widget/engine/{configuration,template}/…Test.kt
│       └── androidTest/kotlin/com/lumina/glasswidgets/app/
│           └── feature/home/presentation/HomeScreenTest.kt
├── docs/            ARCHITECTURE.md · PROJECT_STRUCTURE.md · TECH_STACK.md · DECISIONS.md
├── gradle/          libs.versions.toml · gradle-daemon-jvm.properties · wrapper/
├── CLAUDE.md · README.md
├── ai doc/   (audit.md · memory.md · session log.md · session starter.md)
├── .gitattributes · .gitignore
├── build.gradle.kts · settings.gradle.kts · gradle.properties
└── gradlew · gradlew.bat
```

## 2. Packages (Layers)

| Package | Layer | Responsibility |
|---|---|---|
| `com.lumina.glasswidgets.app` (root files), `.di`, `.ui` | App / composition root | Application, MainActivity, app-level ViewModel, navigation host, app-wide DI |
| `.core.common` | Core | Dispatcher qualifiers, typed errors |
| `.core.model` | Core | Shared immutable models, enums, IDs |
| `.core.designsystem` | Core | Design tokens, `GlassyTheme` |
| `.domain` | Domain | Repository contracts, business rules, use cases (when justified) |
| `.data` | Data | Repository implementations, mapping, caching, Hilt bindings |
| `.feature.<name>` | Presentation | One package per feature: navigation + presentation |
| `.widget.engine` | Widget subsystem | Template/configuration contracts and validation |

## 3. Planned Packages (create when needed)

| Package | Intended responsibility | Trigger |
|---|---|---|
| `.core.ui` | Shared composables: loading / empty / error / permission states, preview utilities | Second feature needs a shared component |
| `.core.navigation` | Top-level destinations, deep-link mapping | 5-tab bottom navigation |
| `.core.network` | Retrofit/OkHttp/serialization setup | Weather or backend approved |
| `.core.database` | Room database, DAOs, migrations | Persisting widget configurations |
| `.core.datastore` | DataStore preferences (replaces in-memory theme repo, AUD-009) | DataStore approved |
| `.feature.onboarding`, `.explore`, `.search`, `.widgetdetails`, `.create`, `.editor`, `.simulator`, `.installation`, `.themes`, `.wallpapers`, `.iconpacks`, `.mystudio`, `.community`, `.premium`, `.account`, `.settings`, `.support` | One feature each | Feature approved and scheduled |
| `.widget.renderer`, `.widget.templates`, `.widget.provider`, `.widget.configuration`, `.widget.scheduler`, `.widget.actions`, `.widget.compatibility` | Widget subsystem (see ARCHITECTURE.md §8) | First real widget |

Shared test helpers (fakes, `MainDispatcherRule`) go in `app/src/test/kotlin/com/lumina/glasswidgets/app/testing/` when a second test needs them.

## 4. Package Dependency Rules

With one Gradle module, these rules are **enforced by convention and code review**, not by the compiler:

- `core.model`, `core.common`, `domain`, `widget.engine` must not import `android.*`, `androidx.*`, Compose, or Hilt (only `javax.inject` annotations and `kotlinx.coroutines`).
- `domain` must not import `data` or `feature`.
- `feature.a` must not import `feature.b`; cross-feature navigation goes through callbacks wired in `ui/GlassyApp.kt`.
- `core.*` must not import `domain`, `data`, or `feature`.
- `widget.engine` must not import ViewModels or Compose UI.
- Composables never access `data` directly; they go through a ViewModel.

Quick check before committing (should print nothing):

```bat
findstr /S /R /C:"^import android" /C:"^import androidx" app\src\main\kotlin\com\lumina\glasswidgets\app\domain\*.kt app\src\main\kotlin\com\lumina\glasswidgets\app\core\model\*.kt app\src\main\kotlin\com\lumina\glasswidgets\app\core\common\*.kt app\src\main\kotlin\com\lumina\glasswidgets\app\widget\engine\*.kt
```

## 5. Naming Conventions

**Packages:** `com.lumina.glasswidgets.app.<layer>[.<area>]` — e.g. `com.lumina.glasswidgets.app.feature.home.presentation`. **Source root:** `src/main/kotlin`.

| Kind | Pattern | Example |
|---|---|---|
| Route composable | `<Feature>Route` | `HomeRoute` |
| Screen composable | `<Feature>Screen` | `HomeScreen` |
| ViewModel | `<Feature>ViewModel` | `MainViewModel` |
| UI state / actions | `<Feature>UiState`, `<Feature>UiAction` | — |
| Navigation key | `<Feature>NavKey` | `HomeNavKey` |
| Entry registration | `<feature>Entry()` | `homeEntry()` |
| Repository contract / impl | `<Thing>Repository` / `<Strategy><Thing>Repository` | `ThemePreferenceRepository` / `DataStoreThemePreferenceRepository` |
| Hilt module | `<Area>Module` | `DataModule`, `CoroutinesModule` |
| Design tokens | `Glassy<Category>` | `GlassySpacing`, `GlassyPalette` |
| String resources | `<area>_<screen>_<purpose>` (all in `app/src/main/res/values/strings.xml`) | `feature_home_smoke_title` |
| Tests | `<Subject>Test`, same package as subject | `WidgetConfigurationValidatorTest` |

## 6. Feature Package Convention

```text
com/lumina/glasswidgets/app/feature/<name>/
├── navigation/          <Name>NavKey, <name>Entry()
└── presentation/
    ├── <Name>Route.kt   (may share a file with Screen while small)
    ├── <Name>Screen.kt
    ├── <Name>ViewModel.kt
    ├── <Name>UiState.kt
    ├── <Name>UiAction.kt
    ├── components/      feature-only composables
    └── model/           presentation models
```

Create only the files a feature actually needs.

## 7. Adding a New Feature

1. Confirm the feature is approved (memory.md §11); read ARCHITECTURE.md §6.
2. Create `app/src/main/kotlin/com/lumina/glasswidgets/app/feature/<name>/` following §6.
3. Add a `@Serializable` `<Name>NavKey` (stable IDs only) and `EntryProviderScope<NavKey>.<name>Entry(...)` taking navigation callbacks as parameters.
4. Implement Route → Screen → ViewModel (`@HiltViewModel`) → UiState; handle loading, empty, error, offline, and permission-denied states as applicable.
5. Register `<name>Entry()` in `ui/GlassyApp.kt`.
6. Add strings to `res/values/strings.xml` with the `feature_<name>_` prefix.
7. Add ViewModel tests under `app/src/test/kotlin/.../feature/<name>/` and Compose UI tests under `app/src/androidTest/...`.
8. Follow the package rules in §4; run the README verification commands; update memory.md, audit.md, session log.md.

## 8. Adding a New Widget Template

*Applies once the renderer exists; today only the contract layer is implemented.*

1. Confirm category, sizes, materials, and capabilities in the approved template spec.
2. Define it as data: `WidgetTemplate(id = WidgetTemplateId("<category>.<variant>"), ...)` in the (future) `widget.templates` package. IDs are permanent once shipped.
3. Declare every `WidgetCapability` it needs so installation can request permissions up front.
4. Compose its layout from shared `WidgetElement`s; add a new element type only if none fits.
5. Test that its default `WidgetConfiguration` passes `WidgetConfigurationValidator`.
6. Verify the preview and home screen adapters on at least two launchers (RISK-004).
7. On schema changes, bump `schemaVersion` and migrate stored configurations.
