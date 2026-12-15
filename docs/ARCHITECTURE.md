# Glassy — Architecture

> Status: **Foundation implemented and verified (SESSION-002, 2026-12-15).** Describes the architecture that exists in the repository, plus clearly marked *planned* sections. Decisions are recorded in [`DECISIONS.md`](DECISIONS.md).

---

## 1. Overview

Glassy is a native Android, single-activity Jetpack Compose application built with **Clean Architecture layers organised as packages inside one Gradle module** (`:app`, package `com.glassy.widgets` — ADR-015), using **MVVM** presentation and **unidirectional data flow (UDF)**. Home screen widgets are treated as an **independent subsystem** (`widget.*` packages), not as ordinary app screens.

```
                 com.glassy.widgets  (single :app module)
   ┌─────────────────────────────────────────────────────────────┐
   │ root · di · ui      GlassyApplication, MainActivity,         │
   │                     MainViewModel, GlassyApp (Nav 3), DI     │
   └───────┬──────────────────┬──────────────────┬───────────────┘
           ▼                  ▼                  ▼
     feature.home           data          core.designsystem
           │                  │
           ▼                  ▼
        domain ◄──────────── data implements domain contracts
           │
           ▼
      core.model ◄──── widget.engine        core.common (used by any layer)
```

## 2. Principles

| Principle | How it is applied |
|---|---|
| Separation of concerns | Presentation (`feature`) → domain contracts (`domain`) → implementations (`data`) |
| Dependency inversion | `domain` declares interfaces; `data` implements them; Hilt binds them in `data.di` |
| Single source of truth | Repositories own state; ViewModels derive UI state from repository flows |
| Immutable UI state | ViewModels expose `StateFlow` of immutable values; `MutableStateFlow` stays private |
| Reactive streams | Kotlin `Flow` from repository to UI; `collectAsStateWithLifecycle` in Compose |
| Pure business logic | `core.model`, `core.common`, `domain`, `widget.engine` contain no Android/Compose imports (convention, see §5) |
| Composition over inheritance | No `BaseViewModel` / `BaseActivity` / `BaseRepository` |
| Avoid over-engineering | One Gradle module; packages created only when they have a responsibility |

## 3. Layers

| Layer | Packages | May import | Must not import |
|---|---|---|---|
| App / composition root | root, `di`, `ui` | everything it wires | — |
| Presentation | `feature.*` | `core.designsystem`, `core.model`, `core.common`, `domain` | other features, `data`, `widget.*` internals |
| Domain | `domain` | `core.model`, `core.common` | `data`, `feature`, Android, Compose |
| Data | `data` | `domain`, `core.model`, `core.common`, infrastructure (`core.database`, … when added) | `feature`, UI |
| Core | `core.*` | lower `core` packages | `feature`, `data`, `domain` |
| Widget subsystem | `widget.engine` | `core.model` | `feature`, ViewModels, Compose UI |

## 4. Package Responsibilities (active)

| Package | Responsibility | Current contents |
|---|---|---|
| root, `di`, `ui` | Application, single Activity, root navigation, app-level state, app-wide DI | `GlassyApplication`, `MainActivity`, `MainViewModel` (theme mode), `ui/GlassyApp` (NavDisplay), `di/CoroutinesModule` |
| `core.common` | Dispatcher contracts, typed errors | `@Dispatcher` + `GlassyDispatchers`, `GlassyError` |
| `core.model` | Shared immutable models, IDs, enums | `WidgetCategory` (20), `WidgetSize`, `GlassMaterial` (8), `WidgetTemplateId`, `WidgetInstanceId`, `ThemeMode` |
| `core.designsystem` | Tokens and theme | Palette, spacing, radius, size, elevation tokens; Light / Dark / AMOLED schemes; `GlassyTheme` |
| `domain` | Repository contracts, business rules, use cases (when justified) | `ThemePreferenceRepository` |
| `data` | Repository implementations, mapping, caching, DI bindings | `InMemoryThemePreferenceRepository` (**temporary**, AUD-009), `DataModule` |
| `feature.home` | Home presentation | `HomeNavKey`, `homeEntry()`, temporary smoke-test `HomeScreen` |
| `widget.engine` | Widget contracts: templates, configuration, validation | `WidgetTemplate`, `WidgetCapability`, `WidgetConfiguration`, `WidgetConfigurationValidator` |

Planned packages: [`PROJECT_STRUCTURE.md` §3](PROJECT_STRUCTURE.md#3-planned-packages-create-when-needed).

## 5. Package Dependency Rules

Actual imports as of 2026-12-15: `feature.home` → `core.designsystem`; `data` → `domain`, `core.model`; `domain` → `core.model`; `widget.engine` → `core.model`; root/`ui` → `core.designsystem`, `core.model`, `domain`, `feature.home`; `di` → `core.common`. `widget.engine` is not yet used by app code; it is covered by unit tests.

**Rules:** no feature→feature; no domain→data; no core→feature/data/domain; no data→UI; no Android/Compose imports in `core.model`, `core.common`, `domain`, `widget.engine`; no ViewModels in `widget.engine`.

**Enforcement:** because everything is one Gradle module, the compiler does **not** enforce these boundaries (trade-off accepted in ADR-015). They are enforced by code review and the import check in `PROJECT_STRUCTURE.md` §4. If boundary violations become a problem, add an automated architecture test (e.g. Konsist) or extract packages into Gradle modules — the package names already match the former module paths, so extraction is mechanical.

## 6. MVVM and Unidirectional Data Flow

```
 Repository (Flow)  ──►  ViewModel  ──StateFlow<UiState>──►  Route  ──state──►  Screen (stateless)
        ▲                    │                                  │                    │
        └─── suspend calls ──┘◄──────── typed UiAction / callbacks ◄────── user input ┘
```

- **Route** obtains the ViewModel (`hiltViewModel()` once features have ViewModels), collects state with `collectAsStateWithLifecycle`, and wires callbacks and navigation.
- **Screen** renders immutable state and reports interactions through callbacks; supports previews.
- **ViewModel** exposes `StateFlow` built with `stateIn(viewModelScope, WhileSubscribed(5_000), initial)`; keeps `MutableStateFlow` private; uses `SavedStateHandle` for restorable input.
- **UiState** is an immutable data class or sealed type modelling loading / content / empty / error.
- **UiAction** is a sealed interface of meaningful user intents or explicit methods — no event bus.
- One-off results (e.g. "saved") are modelled in UI state and explicitly consumed.

Implemented example: `MainViewModel` derives `themeMode: StateFlow<ThemeMode>` from `ThemePreferenceRepository`; `MainActivity` collects it lifecycle-aware and applies `GlassyTheme`.

## 7. Dependency Injection

- **Hilt 2.59.2** with **KSP**, configured in `app/build.gradle.kts`.
- `@HiltAndroidApp GlassyApplication`; `@AndroidEntryPoint MainActivity`; `@HiltViewModel` ViewModels.
- Bindings live next to their implementations: `data/di/DataModule` (`@Binds`, internal), `di/CoroutinesModule` (dispatchers).
- Pure-Kotlin packages (`core.model`, `core.common`, `domain`, `widget.engine`) use only `javax.inject` annotations (`@Qualifier`, `@Inject`), never Hilt/Android types.
- Inject dispatchers with `@Dispatcher(GlassyDispatchers.IO)` instead of referencing `Dispatchers.IO` directly.

## 8. Widget Subsystem Architecture

Widgets are rendered by the **launcher process** through `RemoteViews` (directly or via Jetpack Glance). A Compose screen **cannot** be rendered directly as a home screen widget. The subsystem therefore separates nine concerns:

| # | Concern | Planned package | Status |
|---|---|---|---|
| 1 | Template definitions (data-driven) | `widget.engine` → `widget.templates` | Contract implemented (`WidgetTemplate`) |
| 2 | User customisation | `widget.engine` | Contract + validation implemented (`WidgetConfiguration`, `WidgetConfigurationValidator`) |
| 3 | Widget instance configuration (`appWidgetId` ↔ `WidgetInstanceId`) | `widget.configuration` | ID type only (`WidgetInstanceId`) |
| 4 | Data providers (`WidgetDataSnapshot`) | `widget.provider` + `data` | Deferred |
| 5 | Rendering (`WidgetRenderSpec` → Glance / RemoteViews adapters; in-app preview adapter) | `widget.renderer` | Deferred |
| 6 | Installation (`requestPinAppWidget`) | `widget.configuration` / `feature.installation` | Deferred |
| 7 | Refresh scheduling (WorkManager, `TextClock`) | `widget.scheduler` | Deferred |
| 8 | Widget actions (`WidgetAction` → PendingIntent / Glance actions) | `widget.actions` | Deferred |
| 9 | Launcher compatibility (per-launcher quirks, size buckets) | `widget.compatibility` | Deferred |

**Data-driven templates.** ~100 templates are expressed as `WidgetTemplate` data (category, supported sizes, materials, capabilities, schema version), rendered by a small set of shared renderers composed of `WidgetElement`s — not 100 hand-written widgets.

**Shared configuration.** The in-app preview and the home screen widget consume the same `WidgetConfiguration` and (future) `WidgetRenderSpec`, through two adapters: a Compose preview adapter and a Glance/RemoteViews adapter. Visual parity is a goal, not a guarantee (launchers clip and scale).

**Planned types (not yet created):** `WidgetInstance`, `WidgetElement`, `WidgetAction`, `WidgetRenderSpec`, `WidgetDataSnapshot`. The engine stays free of ViewModels, Compose UI, and Android types.

### Known platform limitations (not yet supported or claimed)

| Topic | Limitation | Audit risk |
|---|---|---|
| Real-time blur | Widgets cannot blur content behind them; "glass" must be pre-rendered (e.g. wallpaper sampling + blurred bitmap per widget) | RISK-002 |
| Launcher-specific rendering | Corner radii, padding, and cell sizes vary by launcher | RISK-004 |
| Resizing | Size is reported as ranges; responsive layouts are API 31+; older APIs need size buckets | RISK-010 |
| Background refresh | `updatePeriodMillis` ≥ 30 min; more frequent updates need WorkManager/alarms subject to Doze | RISK-003, RISK-007 |
| Process death | Widget state must be persisted (Room/DataStore) and keyed by `appWidgetId`; never held only in memory | — |
| Widget restoration | After backup/restore or launcher change, `appWidgetId`s are remapped (`onRestored`) | — |
| Multiple instances | Each placed widget is a separate `appWidgetId` with its own configuration | — |
| Automatic pinning | `requestPinAppWidget` needs launcher support and user confirmation | RISK-005 |
| Media sessions | Reading other apps' playback requires notification-listener access | RISK-008 |
| Battery optimisation | OEM background restrictions can delay or stop updates | RISK-007 |

## 9. Navigation

- **Navigation 3** (`androidx.navigation3` 1.2.2). The back stack is app-owned state (`rememberNavBackStack`), rendered by `NavDisplay` in `ui/GlassyApp.kt`.
- Each feature exposes a `@Serializable` `NavKey` (stable IDs only — never large domain objects) and an `EntryProviderScope<NavKey>.xxxEntry()` extension. `ui/GlassyApp.kt` registers entries; features never navigate to each other directly — cross-feature navigation goes through callbacks wired there.
- **Only implemented destinations are registered** (currently `HomeNavKey`). The five primary tabs (Home, Explore, Create, Themes, My Studio) are added as their features are built.
- Deep links and widget-configuration entry points (`ACTION_APPWIDGET_CONFIGURE`) will map intents to `NavKey`s in `MainActivity` / `ui`.

## 10. Security and Privacy Principles

Implemented now:
- No permissions declared by the app (the only merged permission is AndroidX's signature-level `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`).
- `android:usesCleartextTraffic="false"` explicitly; only `MainActivity` is exported (required launcher entry).
- No API keys, credentials, analytics, advertising, or backend SDKs. `local.properties`, keystores, and `secrets.properties` are gitignored.
- No release signing configured; no fake credentials.

Future requirements (each permission needs approval + rationale + denied-state UI):

| Data | Permission / access | Requirement |
|---|---|---|
| Contacts | `READ_CONTACTS` | Request only when a Contacts widget is configured; store contact IDs, not copies |
| Photos | Photo Picker (no permission) preferred | Persist URI grants; never upload without consent |
| Location | Coarse location preferred; foreground only | Weather only; allow manual city entry as alternative |
| Calendar | `READ_CALENDAR` | Read-only; no event content in logs |
| Health | Health Connect per-type permissions | Least data types; Play health-data declaration |
| Media | Notification-listener access | Explicit explanation screen; graceful fallback |

No sensitive data in logs; backup rules must exclude tokens and personal data (AUD-007).

## 11. Testing Strategy

| Level | Tooling | Where | Status |
|---|---|---|---|
| Pure Kotlin unit | JUnit 4 | `widget.engine` (12 tests) | Passing |
| Repository | JUnit 4 + `kotlinx-coroutines-test` | `data` (2 tests) | Passing |
| ViewModel / Flow | JUnit 4 + `kotlinx-coroutines-test` (`setMain`, `backgroundScope`) | `MainViewModel` (2 tests) | Passing |
| Compose UI (instrumented) | `ui-test-junit4` v2 rule | `feature.home` (1 test) | Compiles; **not run** — no device/emulator (AUD-010) |
| Widget compatibility | Device matrix (Pixel, Samsung) | `widget.*` | Planned |
| Screenshot | TBD (decision pending) | design system / features | Planned |
| Performance | Macrobenchmark + Baseline Profiles | `:benchmark` Gradle module (only module expected outside `:app`) | Planned |

Rules: tests assert real behaviour (no `assertTrue(true)`); fakes over mocks; shared helpers (fakes, `MainDispatcherRule`) move to `app/src/test/.../testing/` when a second test needs them.

## 12. Future Scaling Strategy

- Add packages when a responsibility exists (see `PROJECT_STRUCTURE.md` §3), following the package rules in §5.
- Add infrastructure packages (`core.database`, `core.datastore`, `core.network`) when Room / DataStore / Retrofit are approved.
- Extract `core.ui` when two features share a component.
- Introduce use cases only for logic that combines repositories or carries business rules.
- Keep versions only in `gradle/libs.versions.toml` and build configuration in `app/build.gradle.kts`.
- If build times or boundary violations grow, extract packages into Gradle modules; package names already mirror the module paths, so this is mechanical (ADR-015).
- Add Baseline Profiles and Macrobenchmarks (`:benchmark`) before performance-sensitive features ship.
