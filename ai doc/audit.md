# audit.md — Living Project Audit

> Living audit register for **Glassy Widgets: Widget & Icons**. Record only verified findings. Feasibility concerns are tracked separately as risks, not bugs. Never delete issues — move resolved ones to the Resolved Issues section.

---

## 1. Audit Overview

| Field | Value |
|---|---|
| Project name | Glassy Widgets: Widget & Icons |
| Current project phase | 33 planned screens built; ads and Firebase added; device testing and release preparation |
| Last audit date | 2026-12-16 |
| Last audit session | 2026-12-16 docs update before push (§2 below is the SESSION-002 snapshot) |
| Audit scope | Build, unit tests, lint, package boundaries, secrets scan of the files to be committed |
| Overall project status | Debug build, 314 unit tests and lint (0 errors, 57 warnings) pass. Device verification is partial. Not release-ready (see Release blockers). |

---

## 2. Current Project Assessment (SESSION-002, 2026-12-14)

| Area | Finding | Evidence |
|---|---|---|
| Version control | Local Git repo on `main`; baseline commit `b335494`; foundation changes uncommitted (awaiting authorization) | `git log` |
| Identity | `com.lumina.glasswidgets.app`, versionName 0.1.0, versionCode 1, label "Glassy Widgets: Widget & Icons", targetSdk 37 | `aapt2 dump badging app-debug.apk` |
| Structure | One Gradle module `:app`; layers as packages under `com.lumina.glasswidgets.app` (ADR-015). Imports match docs/ARCHITECTURE.md §5; no Android imports in core.model/core.common/domain/widget.engine | Source tree and imports inspected (2026-12-15) |
| Debug build | `:app:assembleDebug` SUCCESS (clean, no build cache) | Gradle output |
| Release build | `:app:assembleRelease` SUCCESS, R8 ran, unsigned APK 1.09 MB; not run on a device | Gradle output |
| Unit tests | 16 tests, 0 failures, 0 skipped (`widget.engine` 12, `data` 2, `MainViewModel` 2) | JUnit XML reports (2026-12-15) |
| Lint | `:app:lintDebug`: 0 errors; 8 `NewerVersionAvailable` advisories (by decision ADR-007) | SARIF report (2026-12-15) |
| Compiler warnings | None after migrating to `v2.createComposeRule` | Clean build with `--warning-mode=all` |
| Instrumentation | `HomeScreenTest` compiles; not executed — no device/AVD | `assembleDebugAndroidTest` |
| Permissions | None declared by the app; merged manifest adds only AndroidX signature permission `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | `aapt2` |
| Secrets | None in tracked files; `local.properties`, keystores, `secrets.properties` gitignored | `.gitignore`, `git ls-files` |

### Historical assessment (SESSION-001)
Directory contained an unmodified Android Studio Compose template (`com.ozair.glassy_widgets_muhammad_faizyaab`, minSdk 24, never built, no Git). Replaced in SESSION-002 (ADR-005).

---

## 3. Audit Summary

| Category | Count | Issue IDs |
|---|---|---|
| Critical issues | 0 | — |
| High-priority issues | 0 | — |
| Medium-priority issues | 2 open | AUD-010, AUD-014 |
| Low-priority issues | 6 open | AUD-008, AUD-011, AUD-012, AUD-015, AUD-017, AUD-019 |
| Resolved issues | 12 | AUD-001 – AUD-007, AUD-009, AUD-013, AUD-016, AUD-018, AUD-020 |
| Pending verification | 1 | AUD-014 (release runtime) |
| Technical and release risks | — | RISK-001 – RISK-027 |

---

## 4. Issue Tracking Format

```
### AUD-XXX — <Title>
- Category:
- Severity: Critical | High | Medium | Low
- Status: Open | In Progress | Resolved | Won't Fix | Pending Verification | Blocked
- Affected file or module:
- Description:
- Expected behaviour:
- Actual behaviour:
- Root cause:
- Recommended solution:
- Resolution:
- Verification status:
- Date discovered:
- Date resolved:
```

IDs are sequential and never reused. Risks use RISK-XXX.

---

## 5. Open Issues

### AUD-007 — Backup configuration not reviewed for privacy
- **Category:** Privacy / Security
- **Severity:** Low
- **Status:** Resolved (SESSION-024), not verified on a device
- **Affected file or module:** `app/src/main/AndroidManifest.xml` (`allowBackup="true"`), `res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`
- **Description:** Template backup rules retained. Future data (tokens, photo URIs, location) may need explicit exclusion.
- **Expected behaviour:** Backup rules deliberately include/exclude each data store.
- **Actual behaviour:** Template defaults (no app data stored yet).
- **Root cause:** Template generation.
- **Recommended solution:** Define rules when Room/DataStore are introduced.
- **Resolution:** SESSION-024. Android 12+: cloud backup excludes `glassy_designs/` (designs, drafts, bindings; they hold weather coordinates and notes) and `photos/`; device-to-device transfer excludes only the bindings file. Android 11 and older: designs and photos are excluded from both, because one rule set covers both. Favourites and preferences are still backed up; the weather cache was already in no_backup.
- **Verification status:** Build and lint only; no backup or restore run on a device
- **Date discovered:** 2026-12-14
- **Date resolved:** 2026-12-16

### AUD-008 — Dependencies held behind latest releases by Kotlin 2.2.10
- **Category:** Dependency management / Technical debt
- **Severity:** Low
- **Status:** Open (accepted by decision ADR-007)
- **Affected file or module:** `gradle/libs.versions.toml`
- **Description:** Lint reports 8 `NewerVersionAvailable` advisories: Kotlin compose/serialization plugins 2.2.10 → 2.5.0; Hilt 2.59.2 → 2.61; coroutines 1.10.2 → 1.11.0; serialization 1.9.0 → 1.13.0.
- **Expected behaviour:** Dependencies reasonably current.
- **Actual behaviour:** Newer releases require Kotlin ≥ 2.3 metadata support.
- **Root cause:** User decision to keep Kotlin 2.2.10 (AGP built-in default).
- **Recommended solution:** Plan a dedicated Kotlin upgrade task (e.g. 2.4.x), then raise Hilt / serialization / coroutines together and re-verify.
- **Resolution:** —
- **Verification status:** Advisories reviewed; not suppressed
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-009 — Theme preference is not persisted
- **Category:** Architecture / Technical debt
- **Severity:** Medium
- **Status:** Resolved (SESSION-022)
- **Affected file or module:** `app/.../widgets/data/repository/InMemoryThemePreferenceRepository.kt`
- **Description:** The foundation's theme repository is in-memory (ADR-013) and labelled temporary.
- **Expected behaviour:** Appearance preference survives process death and restarts.
- **Actual behaviour:** Resets to `ThemeMode.SYSTEM` on process death. No UI changes it yet, so no user-visible impact today.
- **Root cause:** DataStore was not approved. Update (SESSION-005): DataStore 1.3.0 is now installed and backs the onboarding flag only; the theme preference is still in-memory.
- **Recommended solution:** Add a `core.datastore` package with a DataStore-backed implementation; rebind in `DataModule`.
- **Resolution:** SESSION-022: `DataStoreThemePreferenceRepository` persists theme, accent and animation switch; Screen 30 changes them.
- **Verification status:** `DataStoreThemePreferenceRepositoryTest` (restart round trip)
- **Date discovered:** 2026-12-14
- **Date resolved:** 2026-12-16

### AUD-010 — Instrumentation tests cannot run (no device or emulator)
- **Category:** Testing
- **Severity:** Medium
- **Status:** In Progress (2026-12-16: a temporary API 36 emulator was used; only `TemplateGalleryTest` has run, the other instrumented tests have not)
- **Affected file or module:** `app/src/androidTest/.../feature/home/presentation/HomeScreenTest.kt`
- **Description:** No connected device and no AVD exist. An API 36 Play Store x86_64 system image is installed.
- **Expected behaviour:** `connectedDebugAndroidTest` runs in CI or locally.
- **Actual behaviour:** Test compiles (`assembleDebugAndroidTest` SUCCESS) but has never executed. The app has also never been launched on a device.
- **Root cause:** Environment.
- **Recommended solution:** Create an AVD from the installed API 36 image (or connect a device), then run `gradlew.bat connectedDebugAndroidTest` and launch the app manually.
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-011 — Provisional colour role mapping not contrast-audited
- **Category:** UI/UX consistency / Accessibility
- **Severity:** Low
- **Status:** Open
- **Affected file or module:** `app/.../widgets/core/designsystem/theme/Color.kt`
- **Description:** Proposed palette mapped to Material 3 roles for Light/Dark/AMOLED without formal contrast measurement. Light mode uses Material's default error colour because Soft Coral lacks contrast on Pearl White. Design system remains *proposed*.
- **Expected behaviour:** All text/background role pairs meet WCAG AA.
- **Actual behaviour:** Unmeasured.
- **Root cause:** Design system not approved.
- **Recommended solution:** Measure contrast for every on-/container pair at design approval; adjust tokens.
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-012 — Temporary smoke-test screen and default launcher icon
- **Category:** UI/UX consistency / Technical debt
- **Severity:** Low
- **Status:** Open (2026-12-16: the smoke-test screen is gone; only the default launcher icon remains)
- **Affected file or module:** `app/.../widgets/feature/home/presentation/HomeScreen.kt`, `app/src/main/res/mipmap-*`, `drawable/ic_launcher_*`
- **Description:** Home shows only "Glassy Widgets: Widget & Icons / Architecture foundation ready." (technical smoke test). Launcher icon is the Android Studio default.
- **Expected behaviour:** Approved Home design and branded adaptive icon.
- **Actual behaviour:** Placeholders, clearly labelled in code.
- **Root cause:** Phase 01 scope.
- **Recommended solution:** Replace in the Home feature phase; commission/approve an original icon.
- **Resolution:** —
- **Verification status:** —
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-014 — Release build not verified at runtime
- **Category:** Build and deployment
- **Severity:** Medium
- **Status:** Pending Verification
- **Affected file or module:** `app/build.gradle.kts` (R8 `optimization`), `app/src/main/keepRules/rules.keep`
- **Description:** R8-optimised release APK builds, but has not been installed. Navigation 3 restores `@Serializable` keys via kotlinx-serialization, which is sensitive to shrinking.
- **Expected behaviour:** Release APK launches, survives configuration change and process death.
- **Actual behaviour:** Unknown at runtime. No release signing configured (intentional).
- **Root cause:** No device (AUD-010).
- **Recommended solution:** Install a debug-signed variant of the release build on a device; test rotation and "Don't keep activities".
- **Resolution:** —
- **Verification status:** Build-time only
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-017 - Home dashboard is unverified visually and has temporary destinations
- **Category:** Verification / Technical debt
- **Severity:** Low
- **Status:** Open (SESSION-009; ExploreViewModel follows the same Activity-scoped convention in SESSION-010)
- **Affected file or module:** `feature/home`
- **Description:** Screen 05 compiles, unit tests pass, lint clean. Never rendered on a device (no device/AVD): layout overlap/clipping, hero stacking threshold, 2.0 font scale, light theme contrast, TalkBack and the favourite/entrance animations are unchecked. Explore, Create, Saved, Studio, Settings, PRO and widget details show a "coming soon" snackbar. Widget previews are illustrative sample data; no template is installable (widget engine renderer not built). `HomeViewModel` is Activity-scoped (no hilt-navigation / nav3 ViewModel decorator). Catalogue names are English literals in `LocalWidgetCatalog`.
- **Recommended solution:** Run on a device/emulator and fix layout; replace each notice as its screen is built.
- **Resolution:** -
- **Verification status:** Unit tests: catalogue filter, HomeViewModel (search, filters, favourites, notices), DataStore favourites persistence. UI not run.

### AUD-015 — Package boundaries are not compiler-enforced
- **Category:** Architecture
- **Severity:** Low
- **Status:** Open (accepted by ADR-015)
- **Affected file or module:** `app/src/main/kotlin/com/lumina/glasswidgets/app/**`
- **Description:** With a single Gradle module, layer rules (no Android in `core.model`/`core.common`/`domain`/`widget.engine`, no feature→feature, no domain→data) are conventions only.
- **Expected behaviour:** Violations are caught before merge.
- **Actual behaviour:** No automated check; currently no violations (imports inspected 2026-12-15).
- **Root cause:** User decision to use one module with packages (ADR-015).
- **Recommended solution:** Run the import check in `docs/PROJECT_STRUCTURE.md` §4 during review; add an architecture test (e.g. Konsist) if the codebase grows, or extract packages into modules.
- **Resolution:** —
- **Verification status:** Manual inspection only
- **Date discovered:** 2026-12-15
- **Date resolved:** —


### AUD-016 — Onboarding has no screen; splash routes everything to the temporary Home
- **Category:** Technical debt
- **Severity:** Low
- **Status:** Resolved (SESSION-008)
- **Affected file or module:** `ui/GlassyApp.kt`
- **Description:** Onboarding state is persisted (DataStore, SESSION-005). Screens 02-04 (SESSION-006) now exist, and `StartDestination.Onboarding` routes to them; Skip/Get Started hand off to the temporary Home as a stand-in for Screen 05 (Aesthetic Preferences). Nothing calls `markOnboardingCompleted()` yet, so the introduction shows on every launch until Screen 05 completes onboarding.
- **Expected behaviour:** First-time users reach onboarding; returning users reach Home.
- **Actual behaviour:** Everyone sees the 3-page intro, then the temporary Home (the persisted flag is always false). The animation-visibility part of this issue is resolved: 4000 ms minimum (changed from 1500 ms in SESSION-007 by user request) branding time, run concurrently with init.
- **Root cause:** Persistence and onboarding are later screens.
- **Recommended solution:** Screen 05 replaces the Home hand-off in `GlassyApp` and calls `markOnboardingCompleted()` on its finish.
- **Resolution:** SESSION-008: Screen 05 dropped (product is a widget app, not a launcher). Skip/Get Started call `MainViewModel.completeOnboarding()` then open Home; returning users start at Home.
- **Verification status:** Persistence + startup gate unit-tested (`DataStoreOnboardingStateRepositoryTest`, `MainViewModelTest`); navigation not run on a device
- **Date discovered:** 2026-12-15
- **Date resolved:** —
---

## 6. Audit Categories

| Category | Linked issues / risks | Current state |
|---|---|---|
| Architecture | AUD-009, AUD-015 | Single module; package boundaries documented, enforced by review |
| Code quality | — | No compiler warnings; no base-class hierarchies |
| UI/UX consistency | AUD-011, AUD-012 | Tokens centralized; design system still proposed |
| Widget functionality | RISK-001, 003, 005, 010 | Contracts and validation only; no widgets |
| Android compatibility | RISK-004 | minSdk 26, target 37, compile 37.1 |
| Performance | RISK-002 | Not assessable yet; `:benchmark` deferred |
| Battery consumption | RISK-003, RISK-007 | No background work exists |
| Security | AUD-007 | No secrets, no cleartext, only launcher activity exported |
| Privacy | AUD-007 | No data collected; future permission rules in ARCHITECTURE.md §10 |
| Accessibility | AUD-011 | Type in `sp`; 48dp touch-target token defined |
| Permissions | RISK-019 | INTERNET, ACCESS_NETWORK_STATE, ACCESS_COARSE_LOCATION (weather only); notification-listener service (music only, user-granted in Android settings) |
| Dependency management | AUD-008 | Version catalog; versions verified against Kotlin 2.2.10 |
| Testing | AUD-010 | 16 unit tests passing; instrumentation blocked |
| Build and deployment | AUD-014 | Debug + release build; no signing; no CI |
| Documentation | — | docs/ + README created; living docs updated |
| Technical debt | AUD-008, AUD-009, AUD-012 | Tracked |

---

## 7. Technical Feasibility Risks (Pending Investigation)

Unchanged in SESSION-002; mitigation planning documented in docs/ARCHITECTURE.md §8.

| ID | Risk | Concern to investigate | Status |
|---|---|---|---|
| RISK-001 | Home screen widget rendering limitations | RemoteViews/Glance support a restricted view set; no shaders or custom views; glass likely needs pre-rendered bitmaps/layered drawables | Pending investigation |
| RISK-002 | Real-time wallpaper blur limitations | Widgets cannot blur content behind them; requires wallpaper sampling + pre-rendered blur per widget position | Pending investigation |
| RISK-003 | Widget refresh restrictions | `updatePeriodMillis` ≥ 30 min; WorkManager/alarms subject to Doze; clocks need `TextClock` | Pending investigation |
| RISK-004 | Launcher compatibility | Sizing, radii, resizing differ across Pixel, One UI, MIUI, third-party launchers | Pending investigation |
| RISK-005 | Automatic widget pinning | `requestPinAppWidget` requires launcher support and user confirmation | Pending investigation |
| RISK-006 | Icon pack application restrictions | No system-wide icon replacement; only supporting launchers or shortcut workarounds | Pending investigation |
| RISK-007 | Background execution and battery optimization | OEM restrictions may stop updates | Pending investigation |
| RISK-008 | Media session compatibility | Built on notification-listener access (SESSION-019); varies by player; see RISK-020 | Open (no device verification) |
| RISK-009 | Weather API reliability | Open-Meteo, non-commercial free tier only; offline cache built; see RISK-019 | Open (commercial use undecided) |
| RISK-010 | Advanced widget layout limitations | Responsive layouts/rounded corners API 31+; complex Fusion layouts may exceed RemoteViews limits | Pending investigation |

---

## 8. Resolved Issues

| ID | Title | Severity | Resolution | Verification result | Date resolved |
|---|---|---|---|---|---|
| AUD-001 | Git repository not initialized | Medium | `git init -b main`; baseline commit `b335494`; `.gitignore` extended (build/, .kotlin/, keystores, secrets); `.gitattributes` added | `git log` shows baseline; `git ls-files` contains no `local.properties` or `.gradle` | 2026-12-14 |
| AUD-002 | Template package name / applicationId | High | Namespace & applicationId `com.lumina.glasswidgets.app` (ADR-004); template package directories removed | `aapt2 dump badging`: `package: name='com.lumina.glasswidgets.app'` | 2026-12-14 |
| AUD-003 | App name and theme identifiers off-brand | Low | Label "Glassy Widgets: Widget & Icons"; XML theme `Theme.Glassy`; Compose `GlassyTheme`; root project `GlassyWidgets` | `aapt2`: `application-label:'Glassy Widgets: Widget & Icons'`; build succeeds | 2026-12-14 |
| AUD-004 | Template theme conflicts with proposed design system | Low | Template purple theme removed; tokenized proposed palette with Light/Dark/AMOLED; dynamic colour disabled (ADR-012). Remaining contrast work tracked as AUD-011 | Debug build + lint pass | 2026-12-14 |
| AUD-005 | Template placeholder code and tests | Low | `Greeting`/example tests deleted; replaced by real tests (16). New, intentional smoke-test screen tracked as AUD-012 | Unit tests 16/16 pass | 2026-12-14 |
| AUD-006 | Build health unverified | Medium | Toolchain made compatible (KSP 2.3.15, compileSdk 37.1, Kotlin-2.2-compatible library versions) | Clean `assembleDebug`, `assembleRelease`, tests, lint all SUCCESS | 2026-12-14 |
| AUD-013 | Incubating Gradle feature (type-safe project accessors) | Low | Feature removed with the single-module change (ADR-015); `settings.gradle.kts` no longer enables it | Build succeeds without it | 2026-12-15 |

---

## 9. Pending Audit Tasks

- [ ] Run instrumentation tests and launch the app on a device/emulator (AUD-010).
- [ ] Verify the R8 release build at runtime (AUD-014).
- [ ] Contrast audit of colour roles at design approval (AUD-011).
- [ ] Privacy review of backup rules when storage is added (AUD-007).
- [ ] Plan a Kotlin upgrade and dependency refresh (AUD-008).
- [ ] Prototype glass rendering in a real widget (RISK-001, RISK-002).
- [ ] Measure widget update frequency and battery impact (RISK-003, RISK-007).
- [ ] Test widgets on Pixel Launcher and Samsung One UI (RISK-004).
- [ ] Permission audit as features add permissions.
- [ ] Accessibility audit: TalkBack, font scaling, touch targets once real UI exists.
- [ ] Dependency licence audit before release.
- [ ] Set up CI (build, unit tests, lint) once a remote repository is chosen.

- **RISK-011 (SESSION-011):** installed clock widget, pin flow and TextClock formats are unverified on a launcher; RemoteViews cannot do font family, free layout or backdrop blur. Properties-based design codec is a documented shortcut.
- **RISK-012 (SESSION-011, Phases B-D):** none of the create/install flow has run on a device. Specific unverified points: the 12 clock layout variants and system font families on real launchers; `requestPinAppWidget` callback delivering `EXTRA_APPWIDGET_ID` through a FLAG_MUTABLE PendingIntent; launcher cancellation is undetectable (UI shows "not confirmed" after 60 s, and a late callback is still honoured); only one pin request can be pending (single 60 s slot); a widget added manually from the picker takes the most recently saved design; deleting a design does not remove or re-render copies already on the home screen; installed preview vs Compose preview can differ slightly (bitmap vs Canvas); drafts and designs are plain files with no encryption or backup policy decision yet. RISK-011 update: font and alignment are now supported through layout variants.
- **RISK-013 (SESSION-012, Phase E):** nothing here has run on a device. Update mechanisms: digital/analog clock tick inside the host (TextClock/AnalogClock); battery relies on `updatePeriodMillis=1800000` (30 min, launcher may stretch it) plus manifest receivers for DATE_CHANGED/TIME_SET/TIMEZONE_CHANGED/LOCALE_CHANGED/BATTERY_LOW/OKAY/POWER_* that Android 8+ may NOT deliver to a manifest receiver (implicit-broadcast limits), so the battery can be stale up to ~30 min; calendar/countdown use ONE inexact `AlarmManager.set` (no permission) re-armed by `RefreshScheduler`, which Doze can delay. Analog: hands are native `AnalogClock` drawables scaled to a 200dp square; hand colour is 4 prebuilt tones x 16 layouts (arbitrary colour impossible), the face disc is a bitmap and must line up with the scaled hands (UNVERIFIED on API 31+ where AnalogClock was rewritten); face size is not configurable. Bitmap widgets (battery, calendar, photo, notes, countdown) are one bounded bitmap (<=480px side): text does not follow system font scale and is softer than native text. Photo: Photo Picker/SAF copy into `filesDir/photos` (max 1024px JPEG); orphan files are removed only at app start (`GlassyApplication`), referenced = saved designs + drafts. Shortcuts: launch intent from PackageManager, immutable PendingIntent, `<queries>` LAUNCHER only; removed apps are hidden. Config activity (`WidgetConfigActivity`, exported) validates the appWidgetId against our provider, claims a pending pin first, binds on pick, returns RESULT_CANCELED otherwise; an unbound instance shows a "Tap to choose a design" placeholder (no silent auto-bind any more). Enum option labels in the new panels are derived from enum names (English) - localisation debt. Instrumented tests for the create flow, PhotoStore/WidgetConfigActivity and any renderer output do not exist. Explore "customise this template", Saved and Studio tabs are still notices.

**RISK-014 (SESSION-013, Screen 19 Widget Details):** Build/unit-tested only (138 tests); no device, no rendered pixel, no TalkBack/reduced-motion/font-scale check. Previews exist for 10 configurations but were only compiled, not viewed. Known limits: each Customize/Simulator/Install tap writes a draft or design (simulator drafts are not cleaned up until a Saved/Studio dashboard exists); selections survive Studio round trips via an Activity-scoped ViewModel but not process death; Details back-stack/navigation behaviour (Home/Explore state kept, no duplicate Details) is implemented in `GlassyApp` but has no automated test; layout is a plain two-pane at >=720dp; related-widget ranking is category then material only; feature copy per kind is hand-written and must be revisited when a renderer gains or loses a capability; quick tint maps to ONE colour per category (not a full recolour). Weather/Music show a labelled sample and a disabled install.
**RISK-015 (SESSION-014, Screen 20 Saved):** Build/unit-tested only (160 tests); no device, no pixel viewed, no TalkBack/reduced-motion/font-scale check; 11 previews only compiled. Known limits: sort choice is not persisted; one pending Undo (a newer removal replaces the older); Undo is dropped when the screen is left or recreated (rotation); favourites for ids missing from the catalogue are hidden, not deleted; legacy favourites have no time and sort as oldest; Details still shows Pro/Premium states while the product is meant to be free (Screen 19, not changed here); Home still has a Premium header action. Card semantics changed (heart is now its own node, card no longer merges children) and also affects Explore.

**RISK-016 (SESSION-015, Screen 21 My Studio + free-product cleanup):** Build/unit-tested only (179 tests); no device, no pixel viewed, no TalkBack/reduced-motion/font-scale check; 11 previews compiled, not looked at. Unverified on a device: `AppWidgetManager` reconciliation against a real launcher, editing a shared design, independent copy, refresh, delete-while-installed placeholder, and the pin flow started from Studio. Known limits: (a) 'recent installs' orders by appWidgetId, no install time is stored; (b) the dashboard stays on the loading state if the first disk read of the design store fails (existing store behaviour, no timeout); (c) `FileDesignStore.delete/discardDraft/bind` swallow IO errors, so Studio reads back to detect failure; (d) duplicating keeps the same photo file name (safe: cleanup keeps any referenced file, but one file then backs two designs); (e) Settings is a labelled notice, not a screen; (f) Manage/View all are lightweight sheets, not Screens 22-23; (g) no `GlassyApp` navigation test. Free product: `Entitlement`, `AccessFilter`, `SortOrder.FREE_FIRST`, `CatalogScope.FREE`, `Availability.ProRequired`, Home Premium action and 'Free to explore' row, Details Pro pill and all Free/Pro badges were removed; stable template ids are unchanged, saved designs and favourites are unaffected. `GlassyPalette.PremiumGold` remains as a colour token (Luxury material, Home gold accent).

**RISK-017 (SESSION-016, Screens 22-23 managers, load-failure fix, KSP build fix):** Build/unit-tested only (203 tests, 0 failures; `assembleDebug`, `lintDebug` 0 errors / 42 warnings, `compileDebugAndroidTestKotlin` green); no device, no pixel viewed, no TalkBack/reduced-motion/font-scale check; ~35 previews compiled, not looked at; 4 new instrumented tests written but NOT run. Unverified on a device: real `AppWidgetManager` inventory and stale-binding pruning, Choose design / Repair configuration against a real launcher widget, per-instance refresh, independent-copy editing, Simulator opened from the managers (its Continue button still enters the Save flow), selection/long-press/custom accessibility actions, back-stack behaviour (no `GlassyApp` navigation test). Known limits: (a) inventory sort is by design edit time, never install time; (b) Repair starts the exported `WidgetConfigActivity` with `ACTION_APPWIDGET_CONFIGURE` for the id; whether it can bind an unbound widget outside the launcher's configure handshake is untested; (c) search/sort/selection state is kept in activity-scoped ViewModels and is lost on process death (data is persisted); (d) category search matches English enum names, not localized labels (only English exists); (e) pruning stale bindings runs only on the user's Refresh, never on resume, so a transient empty answer cannot unbind widgets; (f) `FileDesignStore.delete/discardDraft/bind` still swallow IO errors, the workspace reads back to detect failure; (g) Home/Explore/Saved/create flows still hang silently on a failed first read (only Studio screens use `reload()`); (h) AppWidgetOptions sizes are not shown. **Build fix:** `:app:kspDebugKotlin` repeatedly failed with 'Number of loaded files in snapshots differs' (stale KSP incremental snapshot); `ksp.incremental=false` added to `gradle.properties` (no dependency/SDK change). If it ever recurs, delete `app/build/kspCaches`.

**RISK-018 (SESSION-017, Screens 24-25, simulator purpose, first-read failure):** Build/unit-tested only (225 tests, 0 failures; `assembleDebug`, `lintDebug` 0 errors / 42 warnings, `compileDebugAndroidTestKotlin` green); no device, no pixel viewed, no TalkBack/reduced-motion/font-scale check; 22 previews compiled, not looked at; no new instrumented tests. Supersedes RISK-017 (g) in part: the Create dashboard (the only remaining screen that read saved designs without a failure path) now calls `reload()` and shows Retry. Home and Explore read only the bundled catalogue plus favourites; `favouriteIds` still degrades an unreadable favourites store to 'no favourites' (by contract, not a spinner) and Saved already had Retry. Details/Studio/Save/Install load single designs and show a missing state. Simulator: the Continue-enters-Save bug is fixed by `SimulatorPurpose`; a template preview's draft is removed on Done/back, but process death with the preview open leaves that draft. Unverified: real navigation (no `GlassyApp` navigation test; contracts covered by key-level unit tests only), back from Studio to Category Details, Home tile / Explore chip behaviour, artwork legibility and contrast, 320x568 and font 2.0 layouts, scroll restoration on return from Widget Details. Known limits: (a) Home 'Clock' opens Digital Clock only; Analog Clock is reached from All Categories; (b) category and alias search is English-only (only English strings exist); (c) filter/search state is in activity-scoped ViewModels, one per category id, never released, and lost on process death; (d) Category Details shows one hero art variant (no per-category hero layout); (e) the category list cannot fail (no data source), so it has no error state; (f) no catalogue designs exist for Photo, Notes, Countdown, App Shortcuts, Analog beyond one; the 100-template library is out of scope.

- **RISK-019 (SESSION-018, Weather):** (a) LICENCE: Open-Meteo's free API is for non-commercial use only (no subscriptions, ads, "commercial products or promotional activities"; < 10,000 calls/day, limits also apply per application). A free, ad-free app is one of their non-commercial examples, but a company publishing Glassy or using it for promotion is not clearly covered: confirm with Open-Meteo or buy a plan before a store release. (b) CC BY 4.0: the app shows linked credits; the widget shows only the text "Open-Meteo.com" (not a link). (c) Nothing is device-verified: rendering at real sizes, permission dialog, location providers, job timing, refresh button, reboot re-arming. (d) Updates are requested, not guaranteed; Doze/standby can delay hours; old data is labelled after max(2 x interval, 2 h) at the next redraw. (e) Rate-limit pause and retry floor live in memory and reset with the process. (f) PRIVACY: search text and ~1 km coordinates go to Open-Meteo; coordinates are also stored in designs, which are included in device backup (cache is not) - decide under AUD-007 and say so on the Privacy screen. (g) "My location" has no reverse geocoding and does not follow the device. (h) The weather bitmap does not follow system font scale (as other bitmap widgets). (i) OPEN: `DataStoreFavouriteTemplatesRepositoryTest` has 2 failing tests on this machine (file rename), untouched code.
  - Update 2026-12-16: the widget no longer shows the "Open-Meteo.com" text (user request); the credit is only in Help > About. The app now carries ads, so the non-commercial condition in (a) is not met as it stands.

- **RISK-019 update (SESSION-019):** item (i) RESOLVED: the two DataStore tests failed because JVM unit tests take the `File.renameTo` path (SDK_INT = 0), which cannot overwrite on Windows; test storage changed to `OkioStorage`, 253/253 pass. Items (a)-(h) are unchanged and still open: Open-Meteo usage terms, attribution link on the widget, coordinates sent to the provider, location in Android backup.

- **RISK-020 (SESSION-019, Music):** (a) Notification access is far broader than music; Play policy requires a clear disclosure and a core use, and review may question it. Delivery of notification types is disabled in the manifest only on Android 12+; on 8-11 the system still calls the listener, which ignores it. (b) NOTHING is device-verified: players, access grant/revoke, rendering, buttons, artwork. (c) Updates depend on the bound listener; OEM battery management may kill it, leaving a stale card until the next system update or button tap. If Android gives no disconnect callback on revocation, a placed widget keeps the last track until then. (d) Progress is drawn at update time and does not move in between; no seek. (e) The widget's Grant access / Choose player states open the app's start screen, not the design's Music Studio. (f) Player list shows only players with a session now. (g) Very small footprints (2x1) are tight; layout arithmetic only. (h) Bitmap text ignores system font scale. Device installation and runtime testing are postponed until all planned screens are completed (user instruction, 2026-12-16).

- **RISK-021 (SESSION-020, Fusion):** (a) Nothing is device-verified: nested RemoteViews re-apply, native clocks inside cells, per-component intents, buttons in small cells. (b) Readability at 2x2 and 4x1 is layout arithmetic only; digital clock cells keep 12dp padding and may clip in low cells. (c) Clock and countdown/notes/weather/photo taps open the app's start screen, not a clock app or that component's editor (opening a clock app would need the SET_ALARM permission). (d) No manual weather refresh button inside Fusion. (e) Bitmap text ignores system font scale. (f) RISK-019 and RISK-020 apply unchanged to weather and music components, including coordinates in backup.

- **RISK-022 (SESSION-021, Settings):** (a) Nothing is device-verified: layout, contrast, TalkBack, font scale, back navigation. (b) Eight rows lead to Screens 30-33, which do not exist; they say "coming soon". (c) The theme summary is always "System default" because the preference is not persisted or changeable (AUD-009). (d) "Music access: on" means notification access is granted, not that the listener is connected.

### AUD-018 - App stuck on the splash screen
- **Category:** Bug / Navigation
- **Severity:** High
- **Status:** Resolved (2026-12-16)
- **Affected file or module:** `feature/splash`, `ui/GlassyApp.kt`
- **Description:** Reported by the user. The splash never left.
- **Root cause:** Navigation 3 caches entries per back stack; the destination was captured as a plain value while still null. Same class of bug applies to any changing value passed into an entry builder.
- **Resolution:** Lambdas over `rememberUpdatedState`; shorter startup times.
- **Verification status:** Unit tests; on an API 36 emulator the app left the splash and reached onboarding and Home
- **Date discovered:** 2026-12-16
- **Date resolved:** 2026-12-16

- **RISK-023 (SESSION-022, Screen 30 and navigation):** (a) Not device-verified: splash exit, Back, widget repair and taps, Screen 30 layout, TalkBack, font scale. (b) Light theme is provisional (AUD-011): accents are contrast-tested as text on plain backgrounds only, and many elements still use fixed Aurora gradients and illustrations that do not follow the accent. (c) The splash itself may animate once even with the app's animation switch off. (d) English is the only language.

- **RISK-024 (SESSION-023, Screen 31):** (a) Nothing is device-verified; battery and notification settings pages differ between manufacturers. (b) "Granted" (precise) location can't occur: only coarse location is declared. (c) The app records no render times and no background refresh failures; diagnostics show forecast fetch times and the failures of a manual refresh only. (d) Weather interval editing goes through the Weather/Fusion screen into Glass Studio and takes effect only after the design is saved. (e) RISK-022 (b) now applies to Screens 32-33 only.

- **RISK-025 (SESSION-024, Screen 32):** (a) Nothing is device-verified, including the file picker, cloud document providers and the backup rules. (b) Backup files are not encrypted or signed: checksums detect damage, not tampering, and the file can hold photos, notes and weather locations. (c) Android cloud backup no longer restores creations or photos; the user must make a backup file. Cloud copies made by earlier builds may persist until Android replaces them. (d) A restored copy gets a "(restored)" suffix in English. (e) Design files that are already unreadable on the device are not exported. (f) Limits: 250 MB, 4000 entries. (g) RISK-019 (f): weather coordinates no longer go to cloud backup; they still travel in device transfer on Android 12+ and in backup files.

### AUD-019 - Widget picker entry is named for the clock only
- **Category:** UI/UX consistency
- **Severity:** Low
- **Status:** Open
- **Affected file or module:** `res/values/strings.xml` (`widget_clock_name`, `widget_clock_description`)
- **Description:** One provider renders every category, but the launcher's widget list calls it "Glass Digital Clock". The Help text explains this.
- **Recommended solution:** Rename to a neutral label and update the manual install steps and FAQ.
- **Date discovered:** 2026-12-16

- **RISK-026 (SESSION-025, Screen 33):** (a) Not device-verified, including links, scrolling and screen readers. (b) The licence list was written by hand from the debug runtime dependency list; several artifacts had no cached POM and rely on their publishers' known licences. Run a dependency licence audit before release. (c) Help and Privacy text can drift from behaviour; `HelpTest` only guards permissions, request hosts and the cloud-backup rules. (d) RISK-022 (b) no longer applies: all Settings rows lead somewhere.

## Update 2026-12-16 (SESSION-026)

- First device use reported. Crash on Explore / Saved / Category Details (format argument mismatch): **fixed**, not yet confirmed on the device.
- Further crashes were reported without traces: **open**, logcat needed.

## Ads, Firebase and premium unlock (2026-12-16)

### AUD-020 - Firebase config file and the public repository
- **Category:** Security / Deployment
- **Severity:** Medium
- **Status:** Resolved (2026-12-16, user decision: never commit it; listed in `.gitignore`)
- **Affected file or module:** `app/google-services.json`
- **Description:** The repository is public and the file holds the Firebase API key and project identifiers. Google treats this key as an identifier rather than a password, and it ships inside every APK, but publishing it cannot be taken back. It was left out of the commit.
- **Recommended solution:** Restrict the key in Google Cloud console (Android apps: package and signing certificate), then decide whether to commit the file. A clone without it builds and shows test ads, without Firebase.
- **Date discovered:** 2026-12-16

- **RISK-027 (premium unlock and ads):** (a) Without a network, premium materials cannot be unlocked. (b) An unlock lasts only until the process ends. (c) Designs that already use a premium material stay usable. (d) A wrong `admob_rewarded_id` in Remote Config makes every unlock fail; an empty value uses Google's test unit. (e) `AD` tags on Start design and Glass Studio have not been seen on screen.
- Verified on an emulator: test native, interstitial (third click) and rewarded ads, unlock after reward, no ad on bottom-nav taps. Not verified: live Remote Config updates, Firebase events.

## Release blockers (2026-12-16, replaces the SESSION-025 list)

1. Device testing is partial (AUD-010, AUD-017, RISK-011 to RISK-027); crashes reported without traces are open.
2. No UMP consent form: AdMob requires one for users in the EEA, UK and Switzerland.
3. `ADMOB_APP_ID` and all unit IDs are Google test values.
4. No published privacy policy or support contact; Play Data safety and advertising ID declarations are needed.
5. Open-Meteo's free tier is non-commercial and the app shows ads (RISK-019): a paid plan or another provider is needed.
6. Release build never run; no release signing (AUD-014).
7. Notification access needs a Play policy disclosure and review (RISK-020 a).
8. Default launcher icon (AUD-012).
9. Dependency licence audit not done (RISK-026 b).
