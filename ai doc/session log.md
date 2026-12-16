# session log.md — Development Session History

> **Append-only.** Add each new session at the bottom using the template below. Never delete or rewrite past entries; if a factual correction is needed, add a dated correction note beneath the original entry. Record only work that actually happened.

---

## Entry Template

```
## SESSION-XXX — <short title>

### Session Metadata
- Session ID:
- Date:
- Start time:
- End time:
- Session objective:
- Session status: Completed | Partially Completed | Blocked

### Context Reviewed
- Documentation files read:
- Relevant source files inspected:
- Previous session context:

### Work Completed
### Files Created
### Files Modified
### Files Deleted
### Commands Executed
### Decisions Made
### Testing and Verification
- Tests executed:
- Build checks:
- Test results:
- Failed checks:
- Checks not performed:
### Issues Discovered
### Pending Tasks
### Next Session Handoff
```

---

## SESSION-001 — Documentation and Persistent Memory Initialization

### Session Metadata
- **Session ID:** SESSION-001
- **Date:** 2026-12-14
- **Start time:** ~19:55 (local system clock; approximate)
- **End time:** ~20:05 (local system clock; approximate)
- **Session objective:** Establish project documentation, persistent memory, audit tracking, and session management.
- **Session status:** Completed

### Context Reviewed
- **Documentation files read:** None existed (first session).
- **Relevant source files inspected:** `.gitignore`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `local.properties` (keys only), `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/gradle-daemon-jvm.properties`, `app/build.gradle.kts`, `app/.gitignore`, `app/src/main/AndroidManifest.xml`, `MainActivity.kt`, `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/theme/Type.kt`, `res/values/colors.xml`, `res/values/strings.xml`, `res/values/themes.xml`, `app/src/main/keepRules/rules.keep`; full file listing of the project.
- **Previous session context:** None.

### Work Completed
- Inspected the project directory. **Finding:** the directory was not empty as the task anticipated — it contains an unmodified Android Studio "Empty Activity (Compose)" template (package `com.ozair.glassy_widgets_muhammad_faizyaab`, minSdk 24, target/compileSdk 37, Gradle 9.6.0, AGP 9.5.3). The template was left untouched.
- Confirmed Git is not initialized.
- Confirmed the project has never been built (no `build/` output directories).
- Created the five documentation files with initial content.
- Recorded seven initial audit issues (AUD-001 – AUD-007) and ten technical feasibility risks (RISK-001 – RISK-010) in `audit.md`.
- Recorded product scope, proposed design system, proposed stack, decision register (ADR-001 – ADR-004), feature status, constraints, and pending decisions in `memory.md`.

### Files Created
- `CLAUDE.md`
- `audit.md`
- `memory.md`
- `session log.md`
- `session starter.md`

### Files Modified
- None. No existing project file was modified.

### Files Deleted
- None.

### Commands Executed
| Command | Purpose | Outcome |
|---|---|---|
| `pwd`, `ls -la` (project root and parent) | Identify directory and contents | Success — Android Studio template found |
| `git status` | Check for Git | "fatal: not a git repository" |
| `find . -type f` (excluding `.gradle`, `.idea`) | Inventory files | Success — 40 template files listed |
| `cat` on build, config, manifest, source, and resource files | Inspect existing configuration | Success |
| `ls app`, `ls -d app/build` | Check for build output | No `app/build` directory |
| `date` | Timestamp session | Success |
| Post-write verification (`ls`, `wc`, `grep`) | Verify documentation files | See Testing and Verification |

No Gradle, package manager, Git-modifying, or install commands were run.

### Decisions Made
- **ADR-001** — Adopt the five-file documentation system (approved by user request).
- **ADR-002** — Leave the existing Android Studio template untouched during this session (per task scope; no approval to modify existing files).

### Testing and Verification
- **Tests executed:** None (documentation-only session).
- **Build checks:** None. Gradle was intentionally not run.
- **Test results:** Not applicable.
- **Failed checks:** None.
- **Checks performed:** Verified all five documentation files exist in the project root and are non-empty; verified cross-references to filenames and issue IDs; verified no proposed feature is marked Implemented; verified no application source files were created or changed.
- **Checks not performed:** Gradle build, unit tests, instrumented tests, lint (AUD-006).

### Issues Discovered
- AUD-001 — Git not initialized (Medium)
- AUD-002 — Template package name / applicationId not finalized (High)
- AUD-003 — App name and theme identifiers off-brand (Low)
- AUD-004 — Template theme conflicts with proposed design system (Low)
- AUD-005 — Template placeholder code and tests (Low)
- AUD-006 — Build never verified (Medium, pending verification)
- AUD-007 — Backup configuration not reviewed (Low)
- RISK-001 – RISK-010 — Feasibility risks logged for investigation

### Pending Tasks
- User decisions listed in `memory.md` §15 (stack, min SDK, package name, architecture, backend, weather provider, monetization, MVP scope, branding, Git, dynamic colour).
- Product requirements, screen specifications, architecture plan, roadmap.
- Optional (requires authorization): `git init` (AUD-001); verify template build (AUD-006).

### Next Session Handoff
The project is in the **documentation and planning** phase. The root contains five documentation files plus an untouched Android Studio Compose template that has never been built. No product features exist. Git is not initialized. The next session should follow the startup protocol in `CLAUDE.md`, then — per the user's instruction — begin product requirements and MVP scoping, ideally starting with feasibility research for glass rendering in real home screen widgets (RISK-001, RISK-002), and resolve the package name (AUD-002) before significant code is written. Do not modify the template, initialize Git, or run builds without the user's approval.

---

## SESSION-002 — Phase 01: Production-Grade Android Project Foundation

### Session Metadata
- **Session ID:** SESSION-002
- **Date:** 2026-12-14 → 2026-12-15
- **Start time:** ~20:10 (2026-12-14, local system clock; approximate)
- **End time:** 2026-12-15 (exact time not recorded)
- **Session objective:** Establish and verify the Android architecture foundation (Phase 01 brief).
- **Session status:** Completed — instrumentation tests and on-device verification blocked (no device/emulator).

### Context Reviewed
- **Documentation files read:** `CLAUDE.md`, `session starter.md`, `memory.md`, `session log.md` (SESSION-001), `audit.md`.
- **Environment inspected:** JDK 25.0.4.1 (`JAVA_HOME`); Android SDK (`ANDROID_SDK_ROOT`) with platforms 34–37.1 and build-tools up to 37.0.0; Gradle 9.6.0 wrapper distribution cached; no system Gradle; no connected devices; no AVDs (API 36 Play Store image installed); Android Studio 2026.2.3 installed.
- **Versions verified** against Google Maven / Maven Central metadata (GitHub API returned 403). Play target-SDK requirement checked via web search (API 36+ from 2026-08-31).
- **Previous session context:** SESSION-001 documentation; untouched Android Studio template.

### Work Completed
1. **Stage A plan** presented. User approved: identity `com.glassy.widgets` / "Glassy Widgets" / minSdk 26 / targetSdk 37 / 0.1.0; Navigation 3; Git init + baseline commit; Kotlin = the version already in the project (2.2.10).
2. **Git:** `git init -b main`; baseline commit `b335494` (template + SESSION-001 docs).
3. **Template replaced** (approved): template sources, example tests, and template `colors.xml` removed.
4. **Foundation built first as 8 Gradle modules** with `build-logic` convention plugins; verified (build, 16 tests, lint).
5. **Restructured on user request (2026-12-15) to a single `:app` module** with all layers as packages under `com.glassy.widgets` (ADR-015): `core.common`, `core.model`, `core.designsystem`, `domain`, `data`, `feature.home`, `widget.engine`, plus root/`di`/`ui`. Module folders and `build-logic` removed; Home strings merged into `app` resources; configuration moved into `app/build.gradle.kts`.
6. Implemented foundation code: Hilt application/activity/ViewModel; `MainViewModel` theme-mode `StateFlow`; `ThemePreferenceRepository` + temporary in-memory implementation; dispatcher qualifiers; `GlassyError`; widget enums/IDs; `WidgetTemplate`, `WidgetConfiguration`, `WidgetConfigurationValidator`; design tokens and Light/Dark/AMOLED themes; Navigation 3 host with one temporary smoke-test destination ("Glassy Widgets" / "Architecture foundation ready.").
7. Build fixes: KSP 2.2.10-2.0.2 → **2.3.15** (built-in Kotlin incompatibility, fixed without suppressing the check); compileSdk → **37.1** (required by Compose BOM 2026.12.00); `mipmap-anydpi-v26` → `mipmap-anydpi` (lint ObsoleteSdkInt); deprecated `createComposeRule` → v2 API; lint plugin added to pure modules (multi-module phase).
8. Documentation created and updated (see below).

### Files Created
- `README.md`, `.gitattributes`
- `docs/ARCHITECTURE.md`, `docs/PROJECT_STRUCTURE.md`, `docs/TECH_STACK.md`, `docs/DECISIONS.md`
- `app/src/main/kotlin/com/glassy/widgets/`: `GlassyApplication.kt`, `MainActivity.kt`, `MainViewModel.kt`, `di/CoroutinesModule.kt`, `ui/GlassyApp.kt`, `core/common/dispatcher/GlassyDispatchers.kt`, `core/common/error/GlassyError.kt`, `core/model/appearance/ThemeMode.kt`, `core/model/widget/{WidgetCategory,WidgetSize,GlassMaterial,WidgetIds}.kt`, `core/designsystem/theme/{GlassyTheme,Color,Typography,Shape}.kt`, `core/designsystem/tokens/{GlassyPalette,GlassyDimens}.kt`, `domain/repository/ThemePreferenceRepository.kt`, `data/repository/InMemoryThemePreferenceRepository.kt`, `data/di/DataModule.kt`, `feature/home/navigation/HomeNavigation.kt`, `feature/home/presentation/HomeScreen.kt`, `widget/engine/template/{WidgetTemplate,WidgetCapability}.kt`, `widget/engine/configuration/{WidgetConfiguration,WidgetConfigurationValidator}.kt`
- `app/src/test/kotlin/com/glassy/widgets/`: `MainViewModelTest.kt`, `data/repository/InMemoryThemePreferenceRepositoryTest.kt`, `widget/engine/configuration/WidgetConfigurationValidatorTest.kt`, `widget/engine/template/WidgetTemplateTest.kt`
- `app/src/androidTest/kotlin/com/glassy/widgets/feature/home/presentation/HomeScreenTest.kt`
- `app/src/main/res/values/colors.xml` (new content), `app/src/main/res/values-night/{colors,themes}.xml`

### Files Modified
- `settings.gradle.kts` — root project `GlassyWidgets`; single `:app` include.
- `build.gradle.kts` — plugin declarations (AGP, Compose, Serialization, KSP, Hilt).
- `gradle/libs.versions.toml` — verified versions (see `docs/TECH_STACK.md`).
- `.gitignore` — `build/`, `.kotlin/`, keystores, `secrets.properties`.
- `app/build.gradle.kts` — identity, SDK levels, Compose, Hilt/KSP, Navigation 3, tests, R8.
- `app/src/main/AndroidManifest.xml` — `GlassyApplication`, `Theme.Glassy`, `usesCleartextTraffic="false"`.
- `app/src/main/res/values/{strings,themes}.xml` — app name, smoke-test strings, `Theme.Glassy`.
- `CLAUDE.md` — identity, documentation map, Git step, §5a architecture rules.
- `memory.md`, `audit.md`, `session starter.md` — state, decisions, issues, handoff.

### Files Deleted
- Template: `app/src/main/java/com/ozair/…/{MainActivity,ui/theme/Color,Theme,Type}.kt`, `app/src/test/java/…/ExampleUnitTest.kt`, `app/src/androidTest/java/…/ExampleInstrumentedTest.kt`, template `res/values/colors.xml` — replaced by the foundation (approved).
- Intermediate multi-module scaffolding created earlier in this session: `build-logic/`, `core/*/build.gradle.kts`, `domain/`, `data/`, `feature/home/`, `widget/engine/` build files and the moved-away `feature/home/src/main/res/values/strings.xml` — removed by the single-module change (user request, ADR-015). Source files were moved, not deleted.

### Commands Executed
| Command | Outcome |
|---|---|
| `java -version`, SDK directory listings, `adb devices`, `emulator -list-avds` | JDK 25; platforms 34–37.1; no devices; no AVDs |
| Maven metadata / POM / module queries (curl) | Versions and Kotlin compatibility verified |
| `git init -b main`, `git commit` | Baseline `b335494` |
| `gradlew.bat --version` | Gradle 9.6.0, daemon JVM 25 |
| `gradlew.bat projects` | Failed with KSP 2.2.10-2.0.2 (built-in Kotlin) → fixed with KSP 2.3.15 → SUCCESS |
| `gradlew.bat :app:assembleDebug` | Failed `checkDebugAarMetadata` (needs compileSdk 37.1) → fixed → SUCCESS |
| `aapt2 dump badging app-debug.apk` | `com.glassy.widgets`, 0.1.0, target 37, label "Glassy Widgets" |
| Final (single module): `gradlew.bat clean :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:assembleRelease --warning-mode=all` | **BUILD SUCCESSFUL**, no compiler warnings |

### Decisions Made
ADR-003 – ADR-015 recorded in `docs/DECISIONS.md` (ADR-005 and ADR-009 superseded by ADR-015; ADR-011 amended).

### Testing and Verification
- **Unit tests:** 16 executed, 16 passed, 0 skipped (`MainViewModelTest` 2, `InMemoryThemePreferenceRepositoryTest` 2, `WidgetConfigurationValidatorTest` 9, `WidgetTemplateTest` 3).
- **Build checks:** clean debug build SUCCESS; unsigned R8 release build SUCCESS; androidTest APK compiles.
- **Lint:** 0 errors; 8 `NewerVersionAvailable` advisories (accepted, ADR-007 / AUD-008).
- **Package boundaries:** import inspection found no violations.
- **Failed checks:** none remaining.
- **Checks not performed:** `connectedDebugAndroidTest` and any on-device launch — no device/emulator (AUD-010); release runtime (AUD-014).

### Issues Discovered
- New: AUD-008, AUD-009, AUD-010, AUD-011, AUD-012, AUD-014, AUD-015.
- Resolved: AUD-001 – AUD-006, AUD-013 (AUD-013 opened and resolved within this session).

### Pending Tasks
- Commit Phase 01 work (awaiting authorization).
- Run instrumentation tests and launch the app on an emulator/device.
- Choose Phase 02.

### Next Session Handoff
Phase 01 is complete. The app is a single Gradle module (`:app`) with layered packages under `com.glassy.widgets`; architecture rules are in `CLAUDE.md` §5a and `docs/ARCHITECTURE.md`. Builds, unit tests, and lint pass on the command line. Android Studio must be synced (File → Sync Project with Gradle Files) after the restructure. Nothing has run on a device yet. All Phase 01 changes are uncommitted on `main`. Do not start Phase 02 until the user chooses it.

> **Addendum (2026-12-15, SESSION-002, docs consistency pass on user request):** Removed remaining multi-module references from `CLAUDE.md`, `memory.md`, `audit.md`, `README.md`, `docs/DECISIONS.md` (superseded ADR-005/ADR-009 records kept as history). Corrected `README.md`, which stated the app "launches" — it has not yet been run on a device or emulator. Updated `memory.md` date. No code changes.

> **Addendum (2026-12-15, SESSION-002):** `session starter.md` fully updated on user request — startup steps (Git exists, `docs/` reading), Git line in startup response, new §3 Quick Reference (package map, toolchain, verification commands, package boundary check, Android Studio sync), refreshed handoff, and checklists. Boundary check commands executed: no violations.

---

## SESSION-003 — Move AI docs into `ai doc/`, publish repo

### Session Metadata
- Session ID: SESSION-003
- Date: 2026-12-15
- Session objective: Put audit, memory, session log, session starter in a folder `ai doc/`, verify them against the code, push the project to a public GitHub repo.
- Session status: See Addendum below for push result.

### Context Reviewed
- Read all Kotlin sources (main, test, androidTest), `app/build.gradle.kts`, `gradle/libs.versions.toml`, `settings.gradle.kts`, manifest, and the four AI docs.
- Compared docs to code: package layout, ThemeMode/GlassMaterial/WidgetCategory/WidgetSize enums, palette/spacing tokens, Navigation 3 wiring, Hilt modules, validator rules all match. No discrepancies found.

### Work Completed
- Created `ai doc/` and moved `audit.md`, `memory.md`, `session log.md`, `session starter.md` into it.
- Updated path references in `CLAUDE.md`, `README.md`, `docs/DECISIONS.md`, `docs/PROJECT_STRUCTURE.md`.
- No source code changes.

### Testing and Verification
- Build/tests/lint **not re-run** this session (docs-only change). Last verified results are in SESSION-002.

### Next Session Handoff
Docs now live in `ai doc/`. `CLAUDE.md` startup protocol points there. Phase 02 still not chosen; app still never run on a device.

---

## SESSION-004 — Screen 01: Aurora Crystal animated splash

### Session Metadata
- Session ID: SESSION-004
- Date: 2026-12-15
- Session objective: Implement only the animated Splash screen and replace the proposed palette with Aurora Crystal.
- Session status: Completed (code); on-device verification not possible (no emulator/device).

### Work Completed
- `GlassyPalette`/colour schemes replaced with Aurora Crystal tokens; window background now always `#090D16`.
- `core/designsystem/brand/GlassyBrandLogo.kt`: reusable Canvas logo (two glass tiles, border, sheen, clipped reflection sweep, sparkle), per-layer progress lambdas.
- `feature/splash`: `SplashTimeline` (single 1.4 s clock; segments for ambient, rear/front tiles, reflection, wordmark, tagline), `SplashBackground`, stateless `SplashScreen`, `SplashRoute`, `SplashNavKey`.
- Startup: `OnboardingStateRepository` (domain) + in-memory placeholder (AUD-016); `MainViewModel.startDestination`; `GlassyApp` starts at Splash, 300 ms fade to Home, guarded single navigation.
- AndroidX SplashScreen 1.2.0 added (explicitly requested): `Theme.Glassy.Starting`, `ic_splash_logo` vector, system exit animation removed.

### Testing and Verification
- `gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`: BUILD SUCCESSFUL; 17 unit tests, 0 failures (1 new); lint without errors; package-boundary greps print nothing.
- **Not verified:** no device/emulator. Visuals, animation smoothness, white-flash behaviour, system-to-Compose splash alignment, screenshots and recording are all unchecked.

### Issues Discovered
- New: AUD-016.

### Next Session Handoff
Run the app on a device/emulator and review the splash visually. Decide whether to add a minimum splash display time (AUD-016). Then Screen 02 (onboarding) on instruction.

---

## SESSION-005 — Screen 01 final splash refinement

### Session Metadata
- Session ID: SESSION-005
- Date: 2026-12-15
- Session objective: Make the splash animation visible, handle reduced motion and system bars, persist onboarding state.
- Session status: Completed (code); on-device verification still pending (no emulator/device).

### Work Completed
- Minimum branding time: `MainViewModel.beginStartup(reduceMotion)` runs the onboarding read and a 1500 ms `delay` concurrently; `startDestination` emits once when both are done (no delay added after slow init). Idempotent across Activity recreation; ViewModel-scoped, so returning from background does not replay it. Init read has a 5 s timeout and any failure falls back to Onboarding.
- Reduced motion: animator duration scale 0 (read in `MainActivity`) skips the minimum delay and shows the finished composition (`timeline.finish()`).
- System bars: launch theme sets light status/nav icons; Activity starts with `SystemBarStyle.dark`, and keeps light icons until the destination resolves, then follows the app theme.
- Persistence: `DataStoreOnboardingStateRepository` (Preferences DataStore 1.3.0, approved by the user) replaces the in-memory placeholder; `markOnboardingCompleted()` added to the contract (unused until Screen 02); IOException/corruption reads as not completed.
- Brand text font-scale cap raised 1.3 → 1.5 (tagline may wrap; wordmark single line).

### Testing and Verification
- `gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`: BUILD SUCCESSFUL; 26 unit tests, 0 failures (new: fast/slow init timing, reduced motion, single emission, error + timeout fallback, DataStore persistence across restart and corruption). Lint initially failed on `windowLightNavigationBar` (API 27); fixed with `tools:targetApi`.
- **Not verified:** no device/emulator, so visuals, animation, white flash, system-to-Compose alignment, status-bar contrast and reduced motion on a real device are all pending. Reduced motion is only unit-tested at the ViewModel level.

### Issues Discovered
- AUD-016 narrowed (visibility fixed; onboarding screen still missing). Known limits: config change mid-splash replays the animation but not the timer; in landscape at large font scales the brand text may be cut off at the screen bottom.

### Next Session Handoff
Run on a device and review the splash. Then Screen 02 (onboarding) on instruction, which must call `markOnboardingCompleted()` and register the destination.

## SESSION-006 — Onboarding Screens 02, 03, 04

### Session Metadata
- Session ID: SESSION-006
- Date: 2026-12-15
- Session objective: Implement Discover, Customize and Transform onboarding pages.
- Session status: Completed (code); on-device verification pending (no emulator/device).

### Work Completed
- `feature/onboarding`: single `HorizontalPager` route (`OnboardingRoute`/`OnboardingScreen`), shared `OnboardingScreenLayout` (header, indicator, gradient button as real controls), Canvas artwork (`DiscoverArtwork`, `CustomizeArtwork`, `TransformArtwork`, shared `GlassArtworkComponents`). All strings in `strings.xml`; `SoftRose`/`SunGlow` added to `GlassyPalette`.
- Customize: swatches (selectable radio semantics, 48dp targets) and Material3 slider drive the preview tint/transparency; pager scrolling is disabled while the slider is dragged. State is local (`CustomizeDemoState`, saved across config change).
- Navigation: splash -> `OnboardingNavKey` -> temporary Home (stand-in for Screen 05). Next advances one page and ignores taps mid-scroll; Back goes to the previous page; Skip/Get Started finish once. Does not set the completed flag.
- Responsive: compact/standard/large single column with scroll; two columns at >= 560dp width; artwork fraction shrinks at font scale > 1.3; no global font-scale cap. Always-dark screen with light system bar icons, restored on exit. Entrances play once per page; reduced motion shows finished artwork.
- 16 Compose previews (compact, 360x800, 393x852, 430x932, expanded, landscape, font 1.3/2.0).

### Testing and Verification
- `gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`: BUILD SUCCESSFUL; 30 unit tests, 0 failures (new `OnboardingPageTest`: page order, demo state, clamping). Lint: no errors.
- **Not verified:** no device/emulator (`adb devices` empty). Visuals, animation, previews rendering, TalkBack, system bars, font scale and layouts are unchecked. Pager/button behaviour has no UI test; instrumented tests were not run.

### Issues Discovered
- AUD-016 updated. Skipped optional items: one-time glass reflection on cards; unlicensed font not bundled (system font). Customize panel height wraps its content and may slightly exceed the design box on very small screens. Skip intro shows on every launch until Screen 05 sets the flag.

### Next Session Handoff
Review on a device, then Screen 05 (Aesthetic Preferences): replace the Home hand-off in `GlassyApp` and call `markOnboardingCompleted()`.

## SESSION-007
- Splash minimum branding time raised 1500 → 4000 ms (`MainViewModel.MIN_BRANDING_MILLIS`); splash auto-routes to onboarding after it. MainViewModelTest updated. Build + unit tests + lint pass. Not seen on a device.

## SESSION-008 - Product scope correction: onboarding is widget-focused
- Scope: Glassy is a glass home screen widget app, not a launcher. No Aesthetic Preferences screen existed, so none removed; Screen 05 dropped from the plan.
- Page 3 (enum `Transform` kept) now: eyebrow ADD TO HOME, heading "Beautiful widgets.\nRight on your home screen.", new description, Get Started. Artwork: phone with glass clock, weather and battery widgets; icons/wallpaper context only; analog clock removed.
- Skip and Get Started: `GlassyApp` -> `MainViewModel.completeOnboarding()` (Activity-scoped, persists via `markOnboardingCompleted`, failures swallowed) -> Home. AUD-016 resolved.
- Verified: `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug` pass; 31 unit tests, 0 failures (new: completion persists). Not run on a device; artwork layout unseen.

## SESSION-009 - Screen 05: Home dashboard
- Replaced the temporary Home with `feature/home` (HomeViewModel + stateless HomeScreen, Canvas icons/previews, no new dependencies). Splash/onboarding/persistence untouched.
- Data: `core.model.widget.CatalogTemplate`/`Entitlement`; `domain.catalog.filterCatalog`; `WidgetCatalogRepository` (`data.catalog.LocalWidgetCatalog`, 6 templates, ids permanent) and `FavouriteTemplatesRepository` (DataStore string set). `GlassyPalette.PremiumGold` added.
- UI: header (PRO, settings), welcome, local search (filters name/category, empty state), hero (one-time entrance, stacks when narrow/large font), 4x2 categories (filter), popular/free rows, 6 material tiles (filter), create CTA, bottom bar (Home selected; others show a notice). Filtering swaps Hero/Popular/Free/Create for a results section. Light theme uses derived readable colours. "Recently edited" omitted (no drafts).
- Verified: `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug` pass; 51 unit tests, 0 failures; androidTest compiles (not run). 11 new previews in HomePreviews.kt, never rendered.

## SESSION-010 - Screen 06: Explore widgets
- New `feature/explore` (ExploreViewModel + stateless ExploreScreen, LazyVerticalGrid, native Material3 filter sheet with draft state). No new dependencies; catalogue and favourites repositories reused, so hearts sync with Home.
- Shared code moved (not copied) from `feature/home` to `core.designsystem.glass`: style/colours, Canvas glyphs, widget/material previews, `AppBottomBar` (Home/Explore selectable), `FavouriteButton`, label helpers. Features do not import each other.
- Domain: `ExploreFilters`/`exploreCatalog`/`ExploreSeed`; `matchesText` shared with Home search (now also matches material and exact size).
- Navigation: `ExploreNavKey` (serializable seed fields); Home tiles, hero, See all and the search button open Explore; Home typed search and results kept. Home/Explore swap via `openTab` so the stack never holds both; Back from Explore returns to Home. Scroll position kept in the ViewModel.
- Verified: `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:compileDebugAndroidTestKotlin` pass; 67 unit tests, 0 failures (new: ExploreFilterTest, ExploreViewModelTest). 10 previews in ExplorePreviews.kt, never rendered. No device: layouts, sheet, dropdown, font 2.0, TalkBack and back-stack behaviour unseen.
- Limits: card tap shows a "coming soon" notice (no Widget Details); search/filter controls scroll with the grid (not pinned); Create/Saved/Studio remain notices.

---

## SESSION-011 - Create flow, Phase A (real foundation) - checkpoint

**Scope:** user asked for Screens 07-18 plus a real widget engine in 5 phases. Only **Phase A** is done this session; Phases B-E are NOT started.

**Done (Phase A):**
- `core.model.design`: versioned `WidgetDesign` (schema 1), `GlassSpec`, `TextSpec`, `ClockSpec`, `DesignKind` (12 kinds, only DIGITAL_CLOCK `supported`), `DesignSize` (8 sizes; clock offers 2x1, 2x2, 4x1, 4x2).
- `domain.design`: `DesignRules` (validate/sanitize), `GlassPresets` (8 distinct materials), `DesignDefaults`, `DesignRepository`, `WidgetBindingRepository` (appWidgetId -> designId, pending-pin handshake).
- `data.design`: `FileDesignStore` (one file per design/draft in `filesDir/glassy_designs`, atomic write, mutex, corrupt files skipped) + `DesignCodec` (java.util.Properties, no new dependency) + `DesignModule` (Hilt).
- `widget.render`: `GlassBackground` (bounded <=480px bitmap: tint/gradient/opacity/radius/border/highlight/reflection), `ClockWidgetRenderer` (RemoteViews + host `TextClock`, no per-minute work).
- `widget.provider.ClockWidgetProvider` (update/options/deleted/restored), `widget.install.WidgetPinner` + `PinResultReceiver` (requestPinAppWidget; binding is made only on the launcher's confirmation callback).
- Manifest receivers, `widget_clock.xml`, `clock_widget_info.xml`, 2 strings.
- 16 new tests (codec, rules, presets, store, bindings, pending).

**Policy:** each installed instance binds to exactly one saved design; deleting a design removes its bindings and the widget falls back to a default clock.

**Verified:** `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:compileDebugAndroidTestKotlin` pass; 83 unit tests, 0 failures. **Not verified:** no device/emulator - widget install, launcher rendering, pin callback, TextClock formats, tap action all unverified.

**Known limits:** RemoteViews cannot set font family/weight, free layout or backdrop blur, so those are not exposed. Properties codec is flat (shortcut: move to serialization-json when layers need lists; needs approval). Only one pin request in flight (60 s expiry). No UI yet for any of this; nothing calls the repositories from a screen.

**Resume at Phase B:** Create Dashboard (Create tab currently shows a notice in `ExploreScreen`/`HomeScreen` tab handling), category/size/start-design screens, `CreateNavKey`s in `GlassyApp`. Then C (Glass Studio, undo/redo, debounced `saveDraft`), D (simulator, save, pin UI, success screen observing `bindings`), E (other categories).

---

## SESSION-011 (continued) - Create flow Phases B, C, D - checkpoint

**Done (compiles, unit-tested, lint clean; nothing device-verified):**
- Screens: Create dashboard (07), Category (08), Size (09), Starting design (10), Glass Studio (11-15: Glass, Colour, Text, Shape, Effects, Layers, Data, Action tabs), Home-screen simulator (16), Save (17), Add to home screen (18) and Confirmed success (19, same route as 18, driven by state). Keys and `CreateNavigator` in `feature/create/navigation`; registered in `ui/GlassyApp.kt`. Create tab and Home "Start creating" now open the flow.
- Only Digital Clock is selectable; other categories are listed disabled with the reason (no renderer, or no data integration).
- Template cloning copies material and name into a new draft (`sourceTemplateId`); the catalogue is never modified. Blank canvas and 8 material starts also exist.
- Editor: live `DesignPreview` (Compose mirror of the installed widget), undo/redo with slider-drag grouping (`EditHistory`), debounced draft autosave (500 ms), leave dialog (keep draft / discard), HEX colour input with validation, contrast hint, layers as real visibility toggles (date, highlight, reflection, border; time and background locked), time zone, date format, 12/24h, tap action.
- RISK-011 investigation: font (Light/Regular/Bold/Serif) and alignment (left/centre/right) now work on the installed widget by shipping 12 generated RemoteViews layout variants (`widget_clock_{font}_{align}.xml`) and choosing one at render time. TextClock stays, so the clock still ticks in the host with no scheduler. Arbitrary fonts, free layout and backdrop blur remain impossible.
- Persistence: `TextSpec` gained `font` and `align`; the codec treats missing keys as defaults, so schema-1 files load unchanged (no migration needed). kotlinx-serialization-json was approved but NOT added: nothing needed it (layers are visibility toggles on existing fields).
- Install: `InstalledWidgets` (domain interface, Hilt-bound) wraps pin request and refresh. `InstallViewModel` reports success only when a new binding appears after the request; request result is never success. 60 s timeout shows "not confirmed"; a late binding still flips to confirmed. Cancel clears the pending slot. Unsupported/busy outcomes are shown. Save refreshes installed instances of that design.
- Manual add from the launcher picker binds to the most recently saved design (shortcut: no per-widget chooser).

**Verified:** `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:compileDebugAndroidTestKotlin` pass; 98 unit tests, 0 failures (15 new: history, hex, codec font/align and legacy files, studio load/unsaved/autosave/undo, save flow, install state machine). 13 `@Preview`s added (compact, 360, tablet, landscape, font 2.0, light, install states) but never rendered by me. **Not verified:** everything on a device or launcher (pin callback, layout variants, fonts, tap action, bitmap look, TextClock formats), visual layout at any screen size, TalkBack, reduced motion, androidTest execution.

**Not done (Phase E):** Analog Clock, Battery, Calendar, Photo, Notes, Countdown, App Shortcuts. Each needs a renderer + layout(s), a data source (Battery cannot use a manifest ACTION_BATTERY_CHANGED receiver; needs a different update strategy), model fields, editor panel, codec keys and tests. Also not done: Explore "customize this template" entry (Explore still shows its details notice), Saved and Studio tabs (still notices), per-widget chooser for manual adds, instrumented tests for the create flow.

**Resume at Phase E:** add the next `DesignKind` as `supported = true` only together with its renderer and data. Pattern: model fields in `core.model.design`, codec keys with defaults, renderer in `widget/render`, provider in `widget/provider` + manifest + `res/xml` info, editor panels in `studio/StudioPanels.kt`, tests next to existing ones.

## SESSION-012 - Create flow Phase E (seven categories + manual-add configuration)
- Model: `WidgetDesign.extras` (flat map, stored as `x.<key>`), typed accessors in `core/model/design/CategorySpecs.kt`; layouts are coerced to the chosen size (`fitLayoutToSize`). Old files load unchanged; kotlinx-serialization-json NOT needed or added.
- Engine: pure `WidgetMath.kt` (calendar grid incl. 6-row months, first-day, countdown with zone/DST, battery mapping, analog angles, `RefreshPlanner`); renderers `WidgetRenderer`, `ContentPainters` (`WidgetBitmap`), `ShortcutPainter`; 16 analog layouts + 9 drawables, `widget_bitmap`, `widget_shortcuts_{row,grid}`; `RefreshScheduler` (one inexact alarm); `PhotoStore` + `PhotoFiles`; `InstalledAppsImpl`.
- Provider: dispatches by kind; unbound instances claim a pending pin else show a placeholder; `WidgetConfigActivity` binds the chosen design per appWidgetId.
- Studio: tabs per kind, category Data panels, Photo Picker, app picker with reorder, date/time pickers, colour rows with HEX; previews use the installed renderer's bitmap code (`WidgetPreview`/`FitWidgetPreview`).
- Starts: analog and notes presets, existing catalogue templates (Aurora/Midnight clocks, Mint Battery, Frost Calendar) feed real configs. Weather/Music stay unavailable.
- Verified (build only): `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:compileDebugAndroidTestKotlin` green; 118 unit tests, 0 failures (20 new: WidgetMathTest, CategorySpecsTest). NOT verified: anything on a device or launcher, any rendered pixel, TalkBack, instrumented tests. See audit RISK-013.
- Remaining: device verification; instrumented create-flow tests; Explore template entry; Saved/Studio tabs; localise enum labels; photo cleanup on delete (currently next app start); analog face-size control.

## SESSION-013 - Screen 19: Widget Details and template installation

- Added `DetailsNavKey`, `DetailsRoute`/`DetailsScreen`/`DetailsViewModel` (state: template, availability, sizes, size, tint, temporary design, favourite, related, busy/failed), 10 Compose previews, `strings_details.xml`. Home and Explore card taps open it through `GlassyApp.openDetails` (repeat taps ignored); the old coming-soon notices and `ExploreAction.OpenDetails` were removed (one obsolete test rewritten).
- Domain: `TemplateBlueprints` (kind mapping, availability, sizes, build with tint, related) and `QuickTint`. The catalogue entry is only read.
- Actions reuse existing flows: Customize -> draft -> Studio; Try on home screen -> draft -> Simulator; Add to home screen -> saved design -> `InstallNavKey` (existing pin flow; success only on confirmed binding). A synchronous busy flag plus per-save id rotation prevents duplicate designs from rapid taps.
- Boundary choice: the screen lives under `feature.create` (shares its scaffold, buttons and nav) so no feature->feature import is needed; Home/Explore get a callback.
- Verified (build only): assembleDebug, testDebugUnitTest, lintDebug, compileDebugAndroidTestKotlin green; 138 unit tests, 0 failures (20 new: TemplateBlueprintsTest, DetailsViewModelTest). A KSP incremental-cache failure appeared twice and went away after deleting `app/build/kspCaches` (build tooling, not code). NOT verified: device, launcher, rendered output, TalkBack, back-stack behaviour. See audit RISK-014.

## SESSION-014 - Screen 20: Saved Widgets

- Added `feature/saved` (route, screen, ViewModel, state, canvas art, 11 previews, `strings_saved.xml`), `domain/catalog/SavedCollection.kt` (resolve, search + category + 4 sorts). Saved shows only catalogue favourites.
- Favourites persistence extended additively: `saved` flow with times, `remove`, `restore`; per-id `favourite_at.<id>` keys; existing ids untouched, old favourites read as time 0. Same repository and DataStore as Home/Explore/Details, so changes sync immediately.
- Shared UI moved to `core.designsystem.glass.CatalogComponents` (ExploreCard with `showEntitlement`/`note`, GlassChip, CategoryChips, search bar with optional filter button); Explore imports it. Home/Explore/Create Saved tab navigates to `SavedNavKey`; removed the Saved coming-soon notices; bottom bar now marks Saved selected.
- Tests: shared `FakeFavourites` replaces three private fakes; new SavedCollectionTest, SavedViewModelTest (12), two DataStore tests. 160 unit tests, 0 failures. assembleDebug, lintDebug, compileDebugAndroidTestKotlin green. NOT verified: device, rendering, TalkBack, navigation state restore on a real back stack. See audit RISK-015.

## SESSION-015 - Screen 21: My Studio dashboard + free-product cleanup

- Premium removal: deleted `Entitlement`, the Free/Pro access filter and Free-first sort, `CatalogScope.FREE`, `Availability.ProRequired`, the Home Premium header action and 'Free to explore' row, Details Pro pill/notice, all Free/Pro badges, the Crown glyph and their strings; previews and tests updated (access/FREE_FIRST tests removed, a guard test pins `Availability` to Available/NoRenderer). Template ids, saved designs and favourites untouched.
- Added `feature/mystudio` (route, screen, components, dialogs, canvas hero art, 11 previews, `strings_mystudio.xml`) and `domain/design/StudioCollection.kt` (`reconcileInstalled`, `recentFirst`, `duplicateDesign`, `referencedPhotos`). `InstalledWidgets` gained `liveIds` and `refreshAll`; `PhotoStore.cleanup` now uses `referencedPhotos`. No new repository, editor or dependency.
- Wiring: Studio tab on Home, Explore, Saved, Create and Studio itself (`openTab(MyStudioNavKey)`); back from Studio goes Home; New widget/Edit/Install push the existing create keys on top of Studio. Home/Explore/Saved gained `onOpenStudio`; the Studio 'coming soon' notices were removed.
- Tests: `StudioCollectionTest` (6), `MyStudioViewModelTest` (16: counts, unavailable installed, sorting, rename + draft preservation, write failure, duplicate, repeated taps, linked delete, draft delete, shared edit, independent copy, refresh failure).
- Verified (build only): assembleDebug, testDebugUnitTest, lintDebug (0 errors, 38 warnings), compileDebugAndroidTestKotlin green; 179 unit tests, 0 failures. A lint error (`LocalContext.getString` in a snackbar effect) was fixed by resolving the text during composition. NOT verified: any device, launcher, rendering, TalkBack, reduced motion, font scale. See audit RISK-016.

## SESSION-016 - Screens 22 and 23: Installed Widgets Manager and Creations & Drafts Manager

- Build issue: `:app:kspDebugKotlin` failed ('Number of loaded files in snapshots differs') on every build after a stale KSP snapshot. Cleared `app/build/kspCaches` and set `ksp.incremental=false` in `gradle.properties` so it cannot recur.
- Loading fix: `DesignRepository.reload(): Result<Unit>` (default success). `FileDesignStore` re-reads designs/drafts/bindings under its lock, `readAll` fails on an unlistable existing directory, `readBindings` fails on an unreadable existing file. Studio screens call it on start and on Retry and show a failed state instead of an endless spinner.
- New `StudioWorkspace` (feature/mystudio/presentation): the shared data + operations (rename, duplicate, delete, bulk delete, independent copy, choose design, per-instance update request, inventory reconcile) extracted from the Screen 21 ViewModel; `MyStudioViewModel`, `InstalledViewModel` and `LibraryViewModel` each wrap one. `InstalledWidgets` gained `refreshInstance`. Domain: `InstalledSummary` now carries `unbound` and `stale`; `DesignSort`, `searchText`, `categoriesOf`, `queried`.
- Screens: `InstalledScreen/Route/State/ViewModel` (22) and `LibraryScreen/Route/State/ViewModel` (23) with shared `ManagerComponents`/`ManagerArt`; nested destinations `InstalledManagerNavKey` and `LibraryNavKey(tab)` registered in `GlassyApp` (no duplicate stacking via `pushOnce`; `openTab` drops them). The Screen 21 sheets, `ManageSheet` and the Preview dialog were removed; Preview now opens the existing Simulator. `pressable` gained an optional long click; glyphs `Refresh` and `Check` added.
- Tests: `StudioManagersTest` (19), `StudioCollectionTest` (+5), `MyStudioViewModelTest` adapted; 4 instrumented tests written, not run.
- Verified (build only): `assembleDebug`, `testDebugUnitTest` (203 tests, 0 failures), `lintDebug` (0 errors, 42 warnings, none new in Studio files), `compileDebugAndroidTestKotlin`. NOT verified: any device, launcher, rendering, TalkBack, reduced motion, font scale. See audit RISK-017.

## SESSION-017 - Screens 24 and 25: All Widget Categories and Category Details

- New `domain/catalog/CategoryDiscovery` (category registry derived from `DesignKind`, stable ids, template grouping, aliases, search) and `categoryTemplates` (reuses `exploreCatalog`; chips only when a category's templates differ). New package `feature/categories` (navigation keys, `AllCategoriesViewModel`, one `CategoryDetailsViewModel`, Canvas `CategoryArt`, both screens, 22 previews). No dependency, SDK or applicationId change; `ksp.incremental=false` kept.
- Navigation: Home tiles/See all, Explore 'Browse all categories', category cards and the hero CTA are wired in `GlassyApp` (`pushOnce`, `openTab` drops discovery keys). Create CTA pushes `CreateSizeNavKey(kind)`.
- Simulator: `SimulatorNavKey(designId, purpose)`; Create continues to Save, Saved/Template show Done; template preview drops its temporary draft (`PublishViewModel.discardTemplateDraft`).
- Loading: `CreateDashboardViewModel` now calls `reload()` and shows Retry on a failed first read. Home/Explore need no change (no design read); see RISK-018.
- Tests: `CategoryDiscoveryTest` (domain), `CategoriesTest` (view models, key contracts, simulator clean-up, dashboard failure/retry). 203 -> 225 unit tests, 0 failures.
- Verified (build only): `assembleDebug`, `testDebugUnitTest`, `lintDebug` (0 errors, 42 warnings, none new), `compileDebugAndroidTestKotlin`. NOT verified: any device, rendering, TalkBack, reduced motion, font scale. See audit RISK-018.

## SESSION-018 - Screen 26: Weather Studio and a real weather widget

### Scope
- Read before coding: CLAUDE.md, session starter, memory, audit, session log. Checkpoint: Screens 24-25 present in source and documented (SESSION-017, 225 tests); everything since Phase 01 uncommitted. Nothing was committed.

### Done
- Provider: Open-Meteo forecast + geocoding behind `data/weather/WeatherProvider` (terms read 2026-12-16). New dependency: `kotlinx-serialization-json` 1.9.0 (JSON parsing; same version as -core). Networking is `HttpURLConnection`, no HTTP library.
- Cache `CachedWeatherRepository`: one file per location rounded to 2 decimals in `noBackupFilesDir/weather`; shared by widgets; 10 min minimum age (2 min manual); one request per location; failures keep the last good data; 30 s retry floor; 15 min pause after HTTP 429.
- Background: platform `JobScheduler` (`WeatherRefreshJob`), 30/60/180 min, network required, cancelled when no located weather widget is installed. WorkManager not added.
- Model: `WeatherSpec` in `WidgetDesign.extras` (`x.w.*`), additive, no schema bump. `DesignKind.WEATHER` is supported (2x1, 2x2, 4x1, 4x2, 4x4). Catalogue `weather.crystal` keeps its id and is installable.
- Renderer: `WeatherPainter` (current, hourly, daily, detailed; original day/night condition art), `widget_weather.xml` with a refresh button on widgets 100dp or taller, spoken summary.
- Screens: Weather Studio (`WeatherNavKey`) after size/starting design and from Widget Details; the same controls form the Glass Studio Data tab. City search (400 ms debounce) and one-shot approximate device location.
- Manifest: INTERNET, ACCESS_NETWORK_STATE, ACCESS_COARSE_LOCATION.

### Testing and Verification
- `assembleDebug`, `compileDebugAndroidTestKotlin`: pass. `lintDebug`: 0 errors, 43 warnings (one new: newer serialization-json exists).
- `testDebugUnitTest`: 240 tests, 238 pass, 2 FAIL, both in `DataStoreFavouriteTemplatesRepositoryTest` ("Unable to rename ... preferences_pb.tmp", Windows). That test and the class it covers were not changed this session; earlier sessions recorded them passing; cause not determined.
- Live API checked once from the JVM with London: search and forecast parsed (24 hours, 7 days). The temporary probe test was removed.
- NOT verified: anything on a device or launcher (a phone was attached over ADB but in active use, so nothing was installed), rendered pixels, permission dialogs, job execution, pinning, TalkBack, font scale, previews. No new instrumented tests.

### APK
- `D:\Muhammad_Faizyaab\Glassy_Widgets\Code\app\build\outputs\apk\debug\app-debug.apk`

### Next
- Install on a device and check the weather flow and widget layouts; investigate the two DataStore tests; then Settings (including the Privacy text for weather).

## SESSION-019 - Screen 27: Music Studio and a real music widget

### Scope
- Read before coding: CLAUDE.md, session starter, memory, audit, session log. Checkpoint matched: Screens 01-26 in source, 240 unit tests with 2 DataStore failures, lint 0 errors / 43 warnings, no commits. Device installation and runtime testing are postponed until all planned screens are completed (user instruction, 2026-12-16).

### DataStore test failures: cause and fix
- Unit tests run DataStore's Android artifact, which uses `Files.move` on API 26+ and `File.renameTo` below. In JVM tests `Build.VERSION.SDK_INT` is 0, so it used `renameTo`, which on Windows cannot replace an existing file: every second write to a file failed. Devices (minSdk 26) never take that path, so no production change.
- Fix (test only): `DataStoreFavouriteTemplatesRepositoryTest` builds its store on `OkioStorage` + `PreferencesSerializer`. Assertions unchanged. 10 of 10 forced reruns passed. Not determined: why earlier sessions recorded these as passing. `DataStoreOnboardingStateRepositoryTest` writes once per file, so it is unaffected today but would hit the same limit if it wrote twice.

### Done
- Media access: `widget/music/MediaAccessService` (NotificationListenerService) exists only to obtain session access; it overrides no notification callback and the manifest disables delivery of all notification types (honoured on Android 12+). Explanation and confirm dialog before Android settings.
- `data/music/AndroidMusicRepository` behind `domain/music/MusicRepository`: one shared observation through `MediaSessionManager` / `MediaController` callbacks. Artwork from metadata bitmaps or `content://` / `android.resource://` URIs only (never the web), downsampled to 256 px, held in memory for current sessions only.
- Rules (`domain/music/MusicRules`): automatic = playing > buffering > paused > stopped, ties in system order; a selected player is never replaced by another; only advertised commands get buttons; position clamped; unknown duration draws no bar.
- Commands: play, pause, previous, next through a non-exported `MusicCommandReceiver`, re-validated against the design and live session. No optimistic state. No seek (RemoteViews has no control for it).
- Widget: `MusicPainter` + `widget_music.xml` (48dp buttons over the bitmap). Layouts Classic, Album Art (2x2, 4x2, 4x4), Compact (2x1, 4x1), Minimal (2x1, 2x2, 4x1, 4x2). `MusicSpec` in `extras` (`x.m.*`), no schema bump.
- Screens: Music Studio (`MusicNavKey`), same controls in the Glass Studio Data tab; `ConfigRoute` is now shared with Weather Studio. `DesignKind.MUSIC` supported; catalogue `music.lavender` keeps its id and installs. Device Info and Fusion remain unavailable.
- No new dependency (the test fix uses okio, already transitive through DataStore).

### Testing and Verification
- `assembleDebug`, `testDebugUnitTest` (253 tests, 0 failures), `lintDebug` (0 errors, 43 warnings), `compileDebugAndroidTestKotlin`: pass. Package boundary greps clean.
- New `data/music/MusicTest` (13 tests). Existing tests that used Music as the unsupported example now use Device Info.
- NOT verified: anything on a device or launcher. No APK was installed or launched and no ADB command or instrumented test was run this session. Real player compatibility, the access grant/revoke flow, widget rendering at real sizes, buttons, artwork, callbacks after process death, TalkBack, font scale and previews are unverified. The repository, service, receiver and painter have no automated tests.

### APK
- `D:\Muhammad_Faizyaab\Glassy_Widgets\Code\app\build\outputs\apk\debug\app-debug.apk`

### Next
- Screen 28 (Widget Fusion builder), when requested; then the single device-testing phase for all screens.

## SESSION-020 - Screen 28: Fusion Studio and a real Fusion widget

### Scope
- Read before coding: CLAUDE.md, session starter, memory, audit, session log, ADR-017. Checkpoint matched: Screens 01-27 in source, ten categories, 253 tests, lint 0 errors / 43 warnings, no commits.

### Done
- `DesignKind.FUSION` supported (2x2, 4x1, 4x2, 4x4). Components: the ten existing categories (not Device Info, not Fusion). Fusion Studio (`FusionNavKey`), the same builder in the Glass Studio Data tab, component list in Layers, per-component tap actions in Action.
- Model in `extras` (`x.f.*`, own version key `f.v`); codec unchanged (ADR-018). Each component reuses its category's specs, settings panel, painter and data source.
- Limits: 2x2 Stack 2; 4x1 Split 2; 4x2 Split 2, Stack 2, Grid 4, Focus 3; 4x4 Split 2, Stack 3, Grid 4, Focus 4. Minimum 2. Over capacity: kept, explained, Save/Next disabled, widget shows "Finish in Fusion Studio". Cells under 90dp high use one-row variants at render time only.
- Installed: `FusionRenderer` draws glass and dividers, then nests one RemoteViews per component in `widget_fusion_rows.xml` / `widget_fusion_focus.xml`; digital and analog clocks stay native; music buttons and app slots keep their own intents. Preview composes the same geometry into one bitmap.
- Updates: `WidgetDesign.parts()` feeds the weather job (one request per place), date alarm, music redraw and photo cleanup. No new alarm, job, service, permission or dependency.
- Starting compositions: Daily Essentials, Power Time, Daily Planner, Personal Moments, Everyday Dashboard (offered only where the size holds them).

### Testing and Verification
- `assembleDebug`, `testDebugUnitTest` (269 tests, 0 failures), `lintDebug` (0 errors, 47 warnings; the 4 new ones are NestedWeights in the two Fusion layouts), `compileDebugAndroidTestKotlin`: pass. Package boundary greps clean.
- New `domain/design/FusionTest` (16 tests). Two older tests updated: Fusion is no longer unsupported.
- NOT verified: anything on a device or launcher; previews not rendered. No APK installed or launched, no ADB, no instrumented test. `FusionRenderer`, component intents, the builder UI and the photo/music routing have no automated tests.

### APK
- `D:\Muhammad_Faizyaab\Glassy_Widgets\Code\app\build\outputs\apk\debug\app-debug.apk`

### Next
- Screen 29 (Settings Dashboard), when requested. Device testing stays postponed until all planned screens are done.

## SESSION-021 - Screen 29: Settings Dashboard

### Scope
- Read before coding: CLAUDE.md, session starter, session log, audit, memory. Checkpoint matched SESSION-020 (269 tests, lint 0 errors / 47 warnings, nothing committed).

### Done
- New `feature/settings`: `SettingsNavKey`, dashboard (header, brand card with `versionName` from PackageManager, four groups, eight rows), `SettingsViewModel`, 4 previews, `strings_settings.xml`. Six line glyphs added.
- Summaries: theme from `ThemePreferenceRepository` (always System default until AUD-009), language names the app's only translation (English), location permission and music access re-read on resume, installed widget count from `InstalledWidgets.liveIds`. Unknown values show a plain description, never zero or off.
- Home and My Studio settings icons open the dashboard; their coming-soon notices were removed. Back returns to the origin; no bottom bar.
- Contracts for Screens 30-33 (`AppearanceLanguageNavKey`, `PermissionsPerformanceNavKey`, `BackupRestoreNavKey`, `HelpAboutNavKey`, `SettingsEntry.destination()`). Not registered and never pushed; rows show "<title> is coming soon."
- No new dependency, permission or SDK change.

### Testing and Verification
- `assembleDebug`, `testDebugUnitTest` (273 tests, 0 failures; 4 new in `SettingsTest`), `lintDebug` (0 errors, 47 warnings, none new), `compileDebugAndroidTestKotlin`: pass. A first run failed lint (`LocalContext` resource read), fixed with `LocalResources`.
- NOT verified: anything on a device or emulator; previews not rendered. No APK installed or launched, no ADB, no instrumented test. Navigation wiring in `GlassyApp` has no automated test.

### APK
- `D:\Muhammad_Faizyaab\Glassy_Widgets\Code\app\build\outputs\apk\debug\app-debug.apk`

### Next
- Screen 30 (Appearance and Language), when requested. It needs a persisted theme preference (AUD-009). Device testing stays postponed.

## SESSION-022 - Screen 30: Appearance and Language, splash and navigation fixes

### Scope
- User report: the app is stuck on the splash screen (first report from a real run). Checkpoint matched SESSION-021.

### Splash root cause
- Navigation 3 builds each `NavEntry` once per back stack change (`remember(backStack.toList())`). `splashEntry` took the destination as a plain value, so the splash kept the first value (`null`) and never left. Confirmed in the navigation3-runtime 1.2.2 sources; not reproduced on a device.
- Fix: `splashEntry` takes lambdas reading `rememberUpdatedState`. Minimum branding 4000 -> 1500 ms (replaces the SESSION-007 request, to meet "within 3 seconds"), read timeout 5000 -> 2500 ms.

### Other navigation bugs fixed
- A tab switch left only that tab on the stack, so system Back closed the app instead of returning Home. Home now stays at the root.
- Studio "repair widget" used an implicit intent without a DEFAULT category, so nothing opened. Now explicit.
- Widget taps restarted the running app through the splash (`CLEAR_TOP` without `SINGLE_TOP`).
- Back stack rules moved to `ui/AppNavigation.kt` (unit-tested); create-flow pushes ignore a repeated tap; back never empties the stack.

### Screen 30
- `AppearanceLanguageNavKey` registered: theme cards (System/Light/Dark), five accents, animation switch, English-only language block. Settings rows open the matching section.
- Theme, accent and animation switch persist in DataStore (`DataStoreThemePreferenceRepository`); AUD-009 resolved. Accent is `colorScheme.primary`, which `homeColors().accent` now reads. Default Ice Mint keeps the previous look. Saved widget designs are untouched.
- `WidgetConfigActivity` follows the same appearance.

### Testing and Verification
- `assembleDebug`, `testDebugUnitTest` (280 tests, 0 failures), `lintDebug` (0 errors, 47 warnings), `compileDebugAndroidTestKotlin`: pass.
- `SplashExitTest` (instrumented regression for the splash bug) compiles but was NOT run.
- NOT verified on a device: the splash fix, Back behaviour, repair, widget taps, Screen 30 layout and light theme. No APK installed or launched, no ADB.

### APK
- `D:\Muhammad_Faizyaab\Glassy_Widgets\Code\app\build\outputs\apk\debug\app-debug.apk`

### Next
- User to confirm on their device that the app leaves the splash. Screen 31 when requested.

## SESSION-023 - Screen 31: Permissions and Widget Performance

### Scope
- Read before coding: CLAUDE.md, session starter, session log, audit, memory. Checkpoint matched SESSION-022 (280 tests, lint 0 errors / 47 warnings).

### Done
- `PermissionsPerformanceNavKey` registered; the Settings Permissions and Widget performance rows open the matching section. Back returns to Settings.
- Permissions: location (granted / approximate / denied / unavailable), notification access and listener connection as separate lines, Photo Picker explanation. Re-read on resume. Nothing is requested without a tap; the location button uses the same runtime request as "Use my location".
- Performance: battery restriction status with a link to the settings list (no exemption request), weather interval per saved weather or Fusion design with an edit button into the existing Weather/Fusion settings screens, "Refresh now" (one weather request per place with the manual rate limit, then a redraw of every widget), diagnostics (installed, unconfigured, deleted design, forecast fetch times, missing location, blocked music widgets) and a link to the Installed Widgets Manager.
- `openMusicAccessSettings` moved to `widget/music` and shared with Music Studio.
- No new dependency or permission.

### Testing and Verification
- `assembleDebug`, `testDebugUnitTest` (286 tests, 0 failures; 6 new in `PermissionsTest`), `lintDebug` (0 errors, 47 warnings), `compileDebugAndroidTestKotlin`: pass.
- NOT verified on a device: layout, settings intents, permission dialog, state refresh on return, widget redraw, TalkBack, font scale. No APK installed or launched, no ADB, no instrumented test. The screen composables and the `GlassyApp` callbacks have no automated test.

### APK
- `D:\Muhammad_Faizyaab\Glassy_Widgets\Code\app\build\outputs\apk\debug\app-debug.apk`

### Next
- Screen 32 (Backup and restore) when requested. The splash fix (AUD-018) still awaits the user's confirmation.

## SESSION-024 - Screen 32: Backup and Restore

### Scope
- Read before coding: CLAUDE.md, session starter, session log, audit, memory. Checkpoint matched SESSION-023 (286 tests, lint 0 errors / 47 warnings).

### Done
- `BackupRestoreNavKey` registered; the Settings Backup and restore row opens Screen 32.
- Backup contents: saved creations, drafts, favourite templates, widget photos (only those the selected designs use, Fusion included), app preferences. Files are chosen with the Storage Access Framework; no new permission or dependency.
- Format 1 (`data/backup/BackupArchive`): ZIP with `designs/`, `drafts/`, `photos/`, `favourites.properties`, `preferences.properties`, and `manifest.properties` (format, version, creation time, size and SHA-256 per entry). Designs use the existing `DesignCodec`. Not encrypted or signed.
- Restore: whole archive staged and validated (fixed entry names, size and count limits, checksums, version), then a confirmation summary. Additive merge: identical items skipped, clashing ids added as "(restored)" copies, clashing photo names renamed and references rewritten (Fusion included). Preferences replaced only if the user ticks the box (off by default). A journal in `noBackupFilesDir` undoes a failed or interrupted restore. Widget bindings and permissions are never exported.
- Android automatic backup rules corrected (see audit AUD-007). No local data is deleted.

### Testing and Verification
- `assembleDebug`, `testDebugUnitTest` (295 tests, 0 failures; 8 in `BackupTest`, 1 in `BackupSelectionTest`), `lintDebug` (0 errors, 47 warnings), `compileDebugAndroidTestKotlin`: pass. Package boundary greps clean.
- NOT verified on a device: layout, file picker, real document providers, low storage, dialog, TalkBack, font scale, the backup rules. No APK installed or launched, no ADB, no instrumented test. `BackupScreen`, `BackupViewModel` and the ContentResolver adapter have no automated tests; no previews added.

### APK
- `D:\Muhammad_Faizyaab\Glassy_Widgets\Code\app\build\outputs\apk\debug\app-debug.apk`

### Next
- Screen 33 (Help and About) when requested. The splash fix (AUD-018) still awaits the user's confirmation.

## SESSION-025 - Screen 33: Help, Privacy and About (last of the 33 planned screens)

### Scope
- Read before coding: CLAUDE.md, session starter, session log, audit, memory. Checkpoint matched SESSION-024 (295 tests, lint 0 errors / 47 warnings).

### Done
- `HelpAboutNavKey` registered; the Settings Help, Privacy and About rows open their sections. No Settings row shows "coming soon" any more.
- Help: 10 expandable FAQs with buttons to Widget performance, Permissions, the Installed Widgets Manager and Backup.
- Privacy: in-app description taken from the manifest, the Open-Meteo requests, the media service and the backup rules; states it is not a published privacy policy.
- About: logo, tagline, version, build type, licences (Apache 2.0 and BSD 3-Clause texts in `res/raw`), Open-Meteo, GeoNames and CC BY 4.0 links. No support, share or store action.
- Fixed a false note on the install screen: a manually added widget asks which design to show (it claimed the newest design was used and that no chooser existed).
- Navigation audit (source reading, not run on a device): no other disconnected destination found. Unreachable leftovers: `HomeDestination`, `ExploreNotice`, `create_coming_soon`.

### Testing and Verification
- `assembleDebug`, `testDebugUnitTest` (302 tests, 0 failures; 7 new in `HelpTest`), `lintDebug` (0 errors, 47 warnings), `compileDebugAndroidTestKotlin`: pass. Package boundary greps clean.
- NOT verified on a device: layout, section scrolling, expanding, links, back navigation, TalkBack, font scale. No APK installed or launched, no ADB, no instrumented test. `HelpScreen` has no UI test or preview.

### All 33 planned screens: status
All are implemented and unit-tested at logic level. NONE is verified on a device.

Outstanding functionality: Device Information category; the full template catalogue (the catalogue holds a handful of templates); release preparation; a per-widget deep link from widget states into the app; languages other than English.

Known bugs and gaps: AUD-018 (splash fix unconfirmed by the user); the widget picker entry is named "Glass Digital Clock" for every design (AUD-019); widget "Grant access" and "Choose player" states open the app's start screen (RISK-020 e).

Release blockers: see audit "Release blockers".

### APK
- `D:\Muhammad_Faizyaab\Glassy_Widgets\Code\app\build\outputs\apk\debug\app-debug.apk`

### Next
- Device testing of all 33 screens when the user starts that phase.

## SESSION-026 — 2026-12-16 — Crash fix from the first device logcat

- **Reported:** `MissingFormatArgumentException '%4$s'` in `ExploreCard`, plus "other crashes" (only this trace supplied).
- **Cause:** `explore_card_cd` had four placeholders, the call passes three. The card is used by Explore, Saved and Category Details.
- **Fixed:** the string; also added a catch around widget broadcast work (`BroadcastReceiver.async`) and `WeatherRefreshJob`, where any exception would have ended the process (found by reading code, never observed).
- **Added:** `StringFormatArgsTest` (failed before the fix).
- **Verified:** assembleDebug, testDebugUnitTest (303, 0 failures), lintDebug (0 errors, 47 warnings), compileDebugAndroidTestKotlin. Not installed or run on a device.
- **Open:** the other crashes need their logcat traces. Nothing committed.

## SESSION-027 — 2026-12-16 — Widget clipping fix and UI polish

- Root cause of clipped/distorted widgets: the provider rendered bitmaps at OPTION_APPWIDGET_MIN_WIDTH x MIN_HEIGHT; portrait is MIN_WIDTH x MAX_HEIGHT. Now chosen by orientation.
- Digital clock text/padding/date now fit the widget size (`core/model/design/ClockFit.kt`, test `ClockFitTest`); battery, calendar and countdown text capped by height.
- Depth (shaded lower half, lit rim) added to the shared glass background and the clock preview; music buttons have a raised disc (`music_button_bg.xml`).
- Verified by assembleDebug, unit tests, lintDebug, androidTest compile. Not seen on a device or emulator. Nothing committed.

## SESSION-028 — 2026-12-16 — Ads (AdMob), Firebase Analytics, Crashlytics, Remote Config

- **Requested:** add ads as in the owner's launcher project (read-only reference), styled like Glassy; Firebase Crashlytics and Analytics; owner adds `google-services.json`.
- **Done:** `core/ads` (Remote Config `ads_config_json`, interstitial, app open, adaptive banner, native card); placements wired in `GlassyApp` and the screens; privacy text and licences note updated. Template value: `docs/ads_config.json`.
- **Versions:** play-services-ads 25.5.0, Firebase BoM 34.19.0 (newest readable by Kotlin 2.2.10; 25.6.0 / BoM 35.x carry Kotlin 2.4 metadata), google-services 4.6.0, crashlytics plugin 3.0.8.
- **Not done:** rewarded ads (app has no locked content), onboarding native, UMP consent form.
- **Verified:** assembleDebug, unit tests (307 pass), lintDebug (0 errors), androidTest compile; assembleDebug + assembleRelease with a temporary dummy `google-services.json`, then removed. Not run on a device; no ad or Firebase event observed. Nothing committed.


## 2026-12-16 — App name and package rename

- User-requested: app name is now "Glassy Widgets: Widget & Icons", namespace/applicationId `com.lumina.glasswidgets.app` (ADR-004 updated). Source folders moved to match; code, resources and current docs updated. Earlier entries in this log are unchanged.
- Verified: `clean :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:compileDebugAndroidTestKotlin` passed. Not run: instrumented tests, on-device check.
- Not committed.


## 2026-12-16 — Rewarded ad

- User-requested: Holographic, Neon and Luxury materials (Create styles list, Studio glass panel) ask for a rewarded ad; unlock lasts for the app session. New keys in `ads_config_json`: `material_rewarded`, `admob_rewarded_id`. Ready-made templates using these materials are not gated.
- Verified: see build result of this session (assemble, unit tests, lint). Not run: on-device ad check.
- Not committed.

## 2026-12-16 — Live ad config updates

- Real-time Remote Config listener already existed in `core/ads/Ads.kt`. Added: a cached interstitial / app open ad is dropped when its unit ID changes.
- `app/google-services.json` is now present; its package name matches `com.lumina.glasswidgets.app`.
- Verified: assembleDebug, testDebugUnitTest, lintDebug passed. Not run: on-device check of live updates. Not committed.

## 2026-12-16 — Wider ad coverage and Apply in Glass Studio

- Banner on every screen except splash; native ads in scrolling screens (not in the Studio editor, simulator, save and data-setup forms).
- Interstitial: every third navigation click, every Save / Apply / Add to home screen; splash (returning) and Get Started (first run) unchanged.
- Glass Studio no longer autosaves; a new Apply button shows an interstitial, then saves the design and refreshes its widgets.
- New switches: `screen_banner`, `screen_native`, `click_inter`, `apply_inter`.
- Verified: assembleDebug, testDebugUnitTest, lintDebug, compileDebugAndroidTestKotlin passed. Not run: on-device check. Not committed.

## 2026-12-16 — Built-in widget library, size fixes, glass effects, weather auto-location

- **Library:** 110 templates (10 looks x 11 categories with a renderer) in `domain/catalog/TemplateLibrary.kt`; the six original ids/names are kept. Catalogue thumbnails are now drawn by the widget renderer (`LocalTemplateArt`); the handmade Compose artwork and `DesignPreview.kt` were removed.
- **Layout:** fixed clipping/overlap found by eye in battery, calendar, countdown, notes, shortcuts, music, weather, analog and Fusion renderers. Glass effects strengthened with a per-material texture; bitmap cap 480 -> 720 px. This changes how already-saved designs look.
- **Behaviour:** weather default refresh 30 min (saved designs keep their value), manual refresh minimum age 2 min -> 15 s, refresh button on every size, provider's periodic update also fetches; a weather widget added without a city asks for coarse location and uses it. Shortcuts with no chosen apps show everyday apps; photo widgets without a photo show original artwork. Data credit removed from widgets and the weather panel; it remains in Help > About.
- **Verification:** `assembleDebug testDebugUnitTest lintDebug compileDebugAndroidTestKotlin` passed. `TemplateGalleryTest` (new, instrumented) built every template at every size on an API 36 x86_64 emulator; contact sheets reviewed by eye. App launched, Home/Explore checked.
- **Not verified:** real launcher pinning and resizing, the location permission flow, 30-minute updates over time, physical devices. Other instrumented tests not run.
- **Open risk:** Open-Meteo's free tier is for non-commercial use only; the app shows ads, so a paid plan or another provider is needed before release.

## 2026-12-16 — Per-screen ad switches, bottom banners, onboarding native ad

- `screen_banner` / `screen_native` replaced by one switch per screen (`core/ads/AdsConfig.kt`); full list in `docs/ads_config.json` (57 switches, 5 unit IDs), kept in step by a new test in `AdsConfigTest`. Old two keys in Firebase are now ignored.
- On screens without bottom navigation the banner is the last element; action buttons sit above it. Added to the launcher's widget setup screen (`widget_config_banner`).
- Onboarding: native ad instead of banner. Under 800dp height it has no media (`ad_native_small.xml`); under 600dp no ad. Art scales and text shrinks on short screens.
- Checked on an API 36 emulator: onboarding (all three pages at 640dp, first page at 914dp), Home, Explore, Widget details. Other screens, the widget setup screen and a physical phone not checked.
- `BackupTest.restoringAgainSkipsAndConflictsBecomeCopies…` failed once and passed on rerun (flaky, not investigated).

## 2026-12-16 — Rewarded fix, premium AD tag, no ads around bottom nav, new app name

- Banner removed from the five bottom-nav screens; `home_banner`, `explore_banner`, `saved_banner`, `studio_banner`, `create_banner` switches deleted (52 switches left in `docs/ads_config.json`).
- Bottom nav taps neither show nor count towards an interstitial (`Ads.withoutAd`); other navigation clicks still show one every third time.
- Rewarded ad was skipped because it only waited 3.5s and then gave the item away. Now preloaded when the dialog opens, waits up to 15s, and unlocks only after a watched ad (toast otherwise).
- Premium materials (Holographic, Neon, Luxury) carry an `AD` tag and open an unlock dialog on Home, Explore, Category, Saved, related cards, Start design and Glass Studio. Neon was labelled "Crystal"; fixed.
- "Glassy" replaced by the new name in headers, splash and user-visible strings.
- Checked on an API 36 emulator: Home header, bottom-nav taps, AD tags on Explore, dialog, test rewarded ad and unlock, interstitial on the third click. Not checked: Start design and Studio tags, splash, offline toast, physical phone.

## 2026-12-16 — Documentation brought up to date, first push since Phase 01

- User-requested: update the docs, audit, memory, session log and session starter, then push.
- Updated: session starter (handoff), memory (status, stack, structure, state), audit (summary, AUD-010/012/018, new AUD-020 and RISK-027, release blockers), README, ADR-019.
- Verified before committing: `assembleDebug`, `testDebugUnitTest` (314 tests, 0 failures), `lintDebug` (0 errors, 57 warnings), `compileDebugAndroidTestKotlin`; package boundary greps clean; no real ad IDs or keys in the committed files.
- Left out of the commit: `app/google-services.json` (public repository, AUD-020) and local `.idea` files.


## 2026-12-16 — Firebase config file kept out of Git

- User decision: `app/google-services.json` is not to be pushed. Added it to `.gitignore`; AUD-020 resolved.
- Also given: the full `ads_config_json` value (52 switches, 5 Google test unit IDs); no code change.
- Checked: the file has no Git history and is not tracked. Not committed.
- Later, at the user's request: these changes were committed and pushed to `origin main`.
