# memory.md — Persistent Project Knowledge Base

> Persistent knowledge for **Glassy Widgets: Widget & Icons**. A new session must be able to understand the project from this file without any previous conversation history. Distinguish clearly between **Proposed**, **Approved**, **Implemented**, and **Tested**.

**Last updated:** 2026-12-16

---

## 1. Project Identity

| Field | Value |
|---|---|
| Project name | Glassy Widgets: Widget & Icons |
| Platform | Android-first |
| Product category | Personalization |
| Tagline | Your screen. Your style. |
| Current phase | 33 planned screens built, ads and Firebase added; device testing and release preparation |
| Project root | `D:\Muhammad_Faizyaab\Glassy_Widgets\Code` |
| Application name | Glassy Widgets: Widget & Icons (shown in screens as "Glassy Widgets" with subtitle "Widget & Icons") |
| Namespace / applicationId | `com.lumina.glasswidgets.app` (approved, ADR-004 — permanent once published) |
| SDK levels | minSdk 26 · targetSdk 37 · compileSdk 37.1 (ADR-006) |
| Version | 0.1.0 (versionCode 1) |
| Version control | Git, branch `main`, remote `origin` https://github.com/OzairMehmood/Glassy_Widgets (public) |
| Competitor reference | https://play.google.com/store/apps/details?id=com.glassywidgets.app (reference only — no copying of assets or code) |

---

> **Scope correction (SESSION-008):** Glassy is a premium glass home screen *widget* app, NOT a launcher or home screen replacement. Onboarding is 3 pages only (Discover, Customize, Add to Home); the planned "Aesthetic Preferences" Screen 05 is dropped. Wallpaper/icon-pack items below are secondary, not onboarding messaging.

## 2. Product Scope (Planning Targets — Not Implemented)

| Target | Quantity |
|---|---|
| Main application screens | 50 |
| Dialogs and bottom sheets | 20 |
| Widget categories | 20 |
| Widget design templates | 100 |
| Core functional groups | 30 |
| Signature glass materials | 8 |
| Primary navigation tabs | 5 |
| Application appearance modes | 3 |

These are long-term planning targets. None are implemented. The MVP subset is not yet decided.

---

## 3. Primary Navigation (Proposed)

1. Home
2. Explore
3. Create
4. Themes
5. My Studio

---

## 4. Core Product Modules (Proposed)

- Splash and onboarding
- Home and discovery
- Widget library
- Widget details
- Glass Studio
- Widget creation and customization
- Widget data configuration
- Widget installation
- Home screen simulator
- Themes
- Wallpapers
- Icon packs
- My Studio
- Community
- Premium membership
- Account management
- Settings and support

---

## 5. Widget Categories (Proposed — 20)

1. Clock
2. Weather
3. Battery
4. Calendar
5. Music
6. Photo
7. App Launcher
8. Contacts
9. Device Information
10. Search
11. Quick Actions
12. Fitness
13. Productivity
14. Notes
15. Countdown
16. Quotes and Mood
17. Islamic Widgets
18. Compass and Cosmic
19. Fun and Creative
20. Widget Fusion

---

## 6. Signature Glass Materials (Proposed — 8)

- Liquid Glass
- Frosted Glass
- Smoked Glass
- Crystal Glass
- Holographic Glass
- Neon Glass
- Pastel Glass
- Luxury Glass

How these render inside actual home screen widgets is unverified — see `audit.md` RISK-001 and RISK-002.

---

## 7. Flagship Features (Proposed)

- Advanced Glass Studio
- Smart Wallpaper Matching
- Smart Contrast Adjustment
- Widget Fusion
- Home Screen Simulator
- AI-assisted Widget Creation
- Matching Themes and Icon Packs (feasibility constraint: `audit.md` RISK-006)

---

## 8. Proposed Design System

**Status: PROPOSED — not yet approved.** Since SESSION-002 the tokens below are implemented *provisionally* in package `com.lumina.glasswidgets.app.core.designsystem` (palette, spacing, radius, size, elevation; Light/Dark/AMOLED schemes; dynamic colour off — ADR-012). Role mapping is not contrast-audited (`audit.md` AUD-011). Fonts use the platform default until licensed assets are approved.

**Design direction:** Premium Liquid Glass and Minimalism, with the **Aurora Crystal** palette below (replaces the earlier proposed palette in SESSION-004; still pending formal approval and contrast audit, AUD-011). Dark-first; the light scheme is a provisional inversion.

### Colour tokens

| Token | Hex |
|---|---|
| Background | `#090D16` |
| Surface | `#151D2C` |
| Elevated surface | `#1E293B` |
| Primary accent (Aurora Blue) | `#83B9FF` |
| Secondary accent (Ice Mint) | `#9BEBD9` |
| Crystal Lavender | `#B5A7F5` |
| Primary text | `#F4F7FC` |
| Secondary text | `#A0AEC0` |
| Muted text | `#718096` |
| Error | `#FF7B8B` |
| Success | `#66E8B5` |

Signature gradient: Aurora Blue → Ice Mint → Soft Lavender (`GlassyPalette.SignatureGradient`). Brand mark: two overlapping translucent glass tiles rotated about -13° with a four-point sparkle (`GlassyBrandLogo`); wordmark `glassy.` with the final dot in Ice Mint; tagline "Your screen. Your style."

### Typography

- Primary: Plus Jakarta Sans
- Widget typography: Manrope or Space Grotesk (undecided)

### Layout

| Property | Value |
|---|---|
| Base design frame | 360 × 800 |
| Spacing scale | 4, 8, 12, 16, 20, 24, 32 |
| Screen padding | 20dp |
| Card radius | 20–24dp |
| Button radius | 16dp |
| Primary button height | 52dp |
| Minimum touch target | 48dp |

### Appearance modes

- Light
- Dark
- AMOLED

Open question: whether Material You dynamic colour is used at all (provisionally disabled — ADR-012).

---

## 9. Technology Stack (Approved — ADR-003, ADR-007, ADR-008)

Exact versions and compatibility reasoning: `docs/TECH_STACK.md`. Summary:

| Area | Selection | Status |
|---|---|---|
| Language | Kotlin **2.2.10** (AGP 9.5.3 built-in Kotlin; user decision ADR-007) | Implemented |
| UI | Jetpack Compose (BOM 2026.12.00), Material 3, single activity, edge-to-edge | Implemented |
| Architecture | AndroidX ViewModel, Coroutines 1.10.2, Flow/StateFlow | Implemented |
| DI | Hilt 2.59.2 + KSP 2.3.15 | Implemented |
| Navigation | Navigation 3 1.2.2 + kotlinx-serialization 1.9.0 | Implemented |
| Build | Gradle 9.6.0, AGP 9.5.3, version catalog, single `:app` module (ADR-015) | Implemented |
| Testing | JUnit 4.13.2, kotlinx-coroutines-test, Compose UI test (v2) | Implemented |
| Ads and Firebase | play-services-ads 25.5.0; Firebase BoM 34.19.0 (Analytics, Crashlytics, Remote Config), ADR-019 | Implemented |
| Preferences DataStore 1.3.0 | Onboarding, favourites, appearance | Implemented |
| Room, Retrofit/OkHttp, Coil, WorkManager, Glance, Play Billing, Health Connect, cloud backup, AI provider | — | Not installed. Widgets use platform RemoteViews; weather uses platform HTTP (ADR-016) |

**Kotlin 2.2.10 constraint:** any new library must have been compiled with Kotlin ≤ 2.3 (check `kotlin-stdlib` in its Gradle module metadata) — e.g. Hilt ≥ 2.60 and kotlinx-serialization ≥ 1.10 are incompatible.

---

## 10. Architecture Decision Register (summary)

Full records with context and consequences: `docs/DECISIONS.md` (canonical).

| ID | Decision | Status | Date |
|---|---|---|---|
| ADR-001 | Five-file documentation/memory system | Approved | 2026-12-14 |
| ADR-002 | Leave template untouched in SESSION-001 | Superseded by ADR-005 | 2026-12-14 |
| ADR-003 | Core stack: Kotlin, Compose, M3, ViewModel, Coroutines/Flow, Hilt+KSP, version catalog; infra deferred | Approved | 2026-12-14 |
| ADR-004 | Identity `com.lumina.glasswidgets.app`, "Glassy Widgets: Widget & Icons", 0.1.0 | Approved (user) | 2026-12-14 |
| ADR-005 | Replace template with 8-module foundation | Superseded by ADR-015 | 2026-12-14 |
| ADR-006 | minSdk 26, targetSdk 37, compileSdk 37.1 | Approved (user; 37.1 dependency-required) | 2026-12-14 |
| ADR-007 | Kotlin 2.2.10; Hilt 2.59.2, serialization 1.9.0, coroutines 1.10.2, KSP 2.3.15 | Approved (user) | 2026-12-14 |
| ADR-008 | Navigation 3 | Approved (user) | 2026-12-14 |
| ADR-009 | Convention plugins in `build-logic` | Superseded by ADR-015 | 2026-12-14 |
| ADR-010 | Local Git repo, baseline commit `b335494` | Approved (user) | 2026-12-14 |
| ADR-011 | No Android code in core/domain/engine; design system independent of domain | Approved (amended by ADR-015) | 2026-12-14 |
| ADR-012 | Dynamic colour disabled | Provisional | 2026-12-14 |
| ADR-013 | Temporary in-memory theme repository | Provisional | 2026-12-14 |
| ADR-014 | JUnit 4 for all tests | Approved | 2026-12-14 |
| ADR-015 | Single `:app` module; layers as packages under `com.lumina.glasswidgets.app` | Approved (user) | 2026-12-15 |
| ADR-016 to ADR-018 | See `docs/DECISIONS.md` (017: music via notification listener; 018: Fusion model and rendering) | 016: see record; 017, 018 Provisional | 2026-12-16 |
| ADR-019 | AdMob ads with Firebase; premium materials unlocked by a rewarded ad | Approved (user) | 2026-12-16 |

Add new decisions to `docs/DECISIONS.md` first, then summarise here. Never silently change an approved decision.

---

## 11. Feature Implementation Status

Status values: **Proposed · Approved · Not Started · In Progress · Implemented · Tested · Blocked**

| Feature / area | Status | Notes |
|---|---|---|
| Project documentation system | Implemented | SESSION-001; extended with `docs/` in SESSION-002 |
| Gradle foundation (single `:app` module, layered packages) | Tested | Clean debug + release builds succeed |
| Design system foundation (tokens, Light/Dark/AMOLED) | Implemented | Provisional (design not approved); no UI tests of themes |
| Navigation 3 host | Implemented | Only `HomeNavKey` registered; not run on device |
| Theme preference (domain → data → app) | Tested (unit) | In-memory only (AUD-009); no UI to change it |
| Widget engine contracts + configuration validation | Tested (unit) | 12 tests; no rendering |
| Smoke-test Home screen | Implemented | Temporary (AUD-012); UI test compiled, not run (AUD-010) |
| App shell / navigation (5 tabs) | Proposed | — |
| Splash (Screen 01) | Implemented | Compiles, unit-tested start logic; **never run on a device** (AUD-010). Exits as soon as start destination resolves |
| Onboarding | Implemented (Screens 02-04, SESSION-006) | `feature/onboarding`: one HorizontalPager route, Canvas artwork, responsive (two-column >= 560dp), local Customize demo state. Page 3 = glass clock/weather/battery widgets on an Android home screen (icons/wallpaper are context only). Skip/Get Started persist the completed flag (`MainViewModel.completeOnboarding`) and go to Home. Not run on a device |
| Home dashboard (Screen 05) | Implemented (SESSION-009) | `feature/home`: header, search, Liquid Glass hero, 8 categories, popular/free card rows, 6 material tiles, create CTA, 5-item bottom bar; local catalogue (`LocalWidgetCatalog`, 6 templates), favourites in DataStore. Explore/Create/Saved/Studio/Settings/PRO/details are honest "coming soon" notices. "Recently edited" omitted (no drafts exist). Not run on a device (AUD-017) |
| Explore widgets (Screen 06) | Implemented (SESSION-010) | `feature/explore`: header, search (name/category/material/size), category chips, modal filter sheet with draft state (materials, sizes), sort (Recommended, A-Z, Z-A); the All/Free/Pro control and Free-first sort were removed in SESSION-015, removable filter chips, adaptive grid (1-4 cols), empty state. Shared UI moved to `core.designsystem.glass` (style, glyphs, previews, `AppBottomBar`, `FavouriteButton`); filtering in `domain.catalog.ExploreFilter` (+ shared `matchesText`). Home/Explore are sibling tabs (one on the back stack); Home entries open Explore through `ExploreSeed`. Card tap shows a 'coming soon' notice (no Widget Details yet). Verified by build + 67 unit tests; never run on a device. |
| Create flow Phase A (design model, persistence, clock widget engine) | Implemented, unverified on device (SESSION-011) |
| Create flow Phases B-D (Create dashboard, category, size, starting design, Glass Studio, simulator, save, add-to-home, confirmed success) | Implemented, build/unit-tested only; NOT device-verified (SESSION-011) |
| Create flow Phase E: Analog Clock, Battery, Calendar, Photo, Notes, Countdown, App Shortcuts + manual-add configuration activity | Implemented, build/unit-tested (118 tests); NOT device-verified. Config lives in `WidgetDesign.extras` (`x.` keys, additive, no schema bump). One provider (`ClockWidgetProvider`) renders every kind via `WidgetRenderer`. Weather/Music/Fusion/Device remain unsupported |
| Screen 19 Widget Details + template install (`DetailsNavKey`, `feature/create/presentation/details/`) | Implemented, build/unit-tested (138 tests); NOT device-verified. Opens from Home and Explore cards (notices removed). `TemplateBlueprints` (domain) maps catalogue -> real design: Aurora=Digital Clock, Midnight=Analog Clock (artwork is a dial), Mint=Battery, Frost=Calendar; Weather/Music = NoRenderer, Pro = ProRequired (no purchase exists). Quick tint (6) drives text/pin/progress/today colour. Customize saves a draft -> Studio; Add to home screen saves a design -> existing Install flow (success only on confirmed binding) |
| Screen 20 Saved Widgets (`SavedNavKey`, `feature/saved/`) | Implemented, build/unit-tested (160 tests); NOT device-verified. Saved tab = catalogue favourites only (not designs/drafts/installs). Search (shared `matchesText`), category chips (only categories with a favourite), sort Recently/Oldest/A-Z/Z-A, remove + Undo snackbar (one pending Undo, token-guarded; `restore` is a no-op if re-favourited), load-error Retry, empty / no-match states, no Free/Pro badge, unsupported templates labelled. `FavouriteTemplatesRepository` gained `saved` (id->saved time; reads throw so Saved can Retry), `remove`, `restore`; times in per-id `favourite_at.<id>` DataStore keys, old favourites read as 0 (sort oldest). Card, chips, search bar moved to `core.designsystem.glass.CatalogComponents` (shared, no feature->feature). Home/Explore/Create Saved tab opens it; Saved back goes Home. Sort is NOT persisted across app restarts. |
| Screen 21 My Studio dashboard (`MyStudioNavKey`, `feature/mystudio/`) | Implemented, build/unit-tested (203 tests incl. Screens 22-23); NOT device-verified. Studio tab = the user's own work: installed widgets, saved designs, drafts (separate from Saved favourites). Installed = alive in `AppWidgetManager` (`InstalledWidgets.liveIds`) AND bound to an existing design (`reconcileInstalled`); stale bindings, pending pin requests and unconfigured widgets are not counted; the count shows an en dash when the system cannot be asked. Actions: edit, preview, refresh (existing `refresh`), info, removal guidance (no fake launcher removal), shared-design warning + independent copy (rebinds one instance), rename (keeps unsaved draft edits), duplicate (new id, same config, photo files shared by name), delete with linked-widget warning (repo `delete` unlinks, then `refreshAll` + photo `cleanup`; success is verified by reading back), draft continue/rename/duplicate/delete, add to home via existing `InstallNavKey`. Installed count and Manage open Screen 22; Creations/Drafts counts and View all open Screen 23 (the temporary sheets are gone). New widget pushes `CreateCategoryNavKey` over Studio; `finish()` returns to Studio. Settings icon shows a labelled coming-soon notice. One write at a time (`busy`). Screen-local code only; `DesignKind.nameRes` moved to `core.designsystem.glass`. |
| Screen 22 Installed Widgets Manager (`InstalledManagerNavKey`, `feature/mystudio/presentation/Installed*`) | Implemented, build/unit-tested; NOT device-verified. Nested destination (no bottom bar); back returns to Studio. Summary card (real count, en dash/'checking'/error when Android cannot be asked), search + category chips + sort (recently edited design, name A-Z/Z-A, category; NO recently-installed: no install time exists), shown/total count, cards with preview, name, category, configured size, installed status in words, quick Edit/Preview/Refresh + overflow (info, removal guide). Top-bar Refresh = inventory reconcile (re-reads storage + `liveIds`; only after a successful query it unbinds bindings of widgets the system no longer hosts); per-card Refresh = content-update request for ONE instance (`InstalledWidgets.refreshInstance`), never claimed as rendered. Unbound section for hosted widgets with no/deleted design: Choose design (picker, binds exactly that appWidgetId, verified by read-back), Repair configuration (opens `WidgetConfigActivity` via `ACTION_APPWIDGET_CONFIGURE` for that id; cancel leaves state untouched), removal guidance. Preview opens the existing Simulator (`SimulatorNavKey`). Launcher-measured sizes are NOT shown. |
| Screen 23 Creations & Drafts Manager (`LibraryNavKey(tab)`, `feature/mystudio/presentation/Library*`) | Implemented, build/unit-tested; NOT device-verified. Nested destination; Creations/Drafts tabs with real counts and independent search/category/sort/scroll per tab (initial tab applied once per visit); sorts recently/oldest edited, name A-Z/Z-A from persisted `updatedAt`; search over name, category, material and size. Responsive grid (1-4 columns), cards reuse `DesignThumb`/`OverflowMenu`. Actions via the shared `StudioWorkspace`: edit/continue (same id, no new draft), preview, rename, duplicate, add to home (existing `InstallNavKey`), delete with linked-widget count. Selection mode (long press, explicit Select, custom a11y action): select visible, clear, bulk delete with confirmation; partial failures are reported ('N of M'); selection never includes hidden items and is cleared on tab change. Empty/filtered-empty/failed states with Canvas art. |
| Screen 24 All Widget Categories (`AllCategoriesNavKey`, `feature/categories/`) | Implemented, build/unit-tested (225 tests); NOT device-verified. Nested destination (no bottom bar). The one category registry is `DesignKind` (`supported` = availability), via `domain/catalog/CategoryDiscovery` (stable id = enum name, `parse` rejects unknown ids, `kindOf(template)`, `kindFor(homeCategory)`, English aliases, `search` over localized name/description/aliases supplied by the UI). 8 available + 4 'Coming later' (Weather, Music, Device Info, Fusion); search covers both groups. Cards: original Canvas art per kind (`CategoryArt`, decorative, hidden from a11y), name, description, real template count only when >0, status. 2 columns on phones, up to 4 on wide windows, 1 at font scale >1.5 on narrow widths. Entry points: Home category tiles (known category -> its page, More/See all -> this list), Explore 'Browse all categories' chip (Explore's own category chips remain filters). |
| Screen 25 Category Details (`CategoryDetailsNavKey(categoryId)`, one `CategoryDetailsRoute`/`CategoryDetailsViewModel` for every category) | Implemented, build/unit-tested; NOT device-verified. One `LazyVerticalGrid`: top bar, hero (eyebrow, title, line, art, CTA), feature list (only what each renderer supports; none for unavailable kinds), search, material/size chips (only when the category's templates differ), real result count + sort (Recommended = catalogue order, Name A-Z/Z-A), shared `ExploreCard`s linking to existing Widget Details, shared favourites repository. Create CTA pushes the existing `CreateSizeNavKey(kind)` (category already chosen; Studio and finish() return to this page). Available kinds without catalogue designs show 'Make the first one yours' (no fake designs). Unavailable kinds: disabled CTA with an explanation, illustrative designs labelled, no creation. Invalid id: not-found state. |
| Simulator purpose (`SimulatorNavKey.purpose`: Create / Saved / Template) | Implemented, unit-tested; NOT device-verified. Create keeps Edit + Save widget (Continue enters Save). Saved (opened from Studio managers) and Template (opened from Widget Details) show a single Done that returns to the origin; Template also removes the temporary draft on Done, top-bar back and system back (`PublishViewModel.discardTemplateDraft`). Process death while a template preview is open can leave that draft (it appears under Drafts). |
| Shared Studio workspace (`StudioWorkspace`) + load-failure fix | Implemented, unit-tested. One class holds every Studio data read and write (rename, duplicate, delete, independent copy, bulk delete, choose design, reconcile) used by three ViewModels, so nothing exists twice; it owns no persistence. `DesignRepository.reload(): Result<Unit>` (default success; `FileDesignStore` re-reads designs, drafts and bindings and reports failure) replaces the endless spinner: screens show a failed state with Retry. `readAll` now fails when an existing directory cannot be listed and `readBindings` fails when an existing file cannot be read (previously treated as empty, which let the next `bind` erase every binding). Other consumers of the flows (Home, Explore, Saved, create VMs) still wait silently on a failed first read. |
| Screen 26 Weather Studio + Weather widget | Implemented, build/unit-tested; NOT device-verified (SESSION-018). Open-Meteo behind `WeatherProvider`; shared per-location file cache (`noBackupFilesDir/weather`, 10 min min age, failures keep old data); `JobScheduler` 30/60/180 min; `WeatherSpec` in `extras` (`x.w.*`); layouts current/hourly/daily/detailed by size; coarse location optional, city search needs no permission; coordinates rounded to 2 decimals. Privacy screen (future) must say search text and coordinates are sent to Open-Meteo. Device Info and Fusion remain unsupported |
| Screen 27 Music Studio + Music widget | Implemented, build/unit-tested (253 tests); NOT device-verified (SESSION-019). Media sessions via notification-listener access (`widget/music`, `data/music`, ADR-017); no notification content processed; play/pause/previous/next where advertised, no seek; four layouts; `MusicSpec` in `extras` (`x.m.*`), only the chosen player's package and label stored. Privacy screen (future) must explain notification access. Device testing is postponed until all planned screens are done |
| Screen 28 Fusion Studio + Fusion widget | Implemented, build/unit-tested (269 tests); NOT device-verified (SESSION-020). Ten component categories, Split/Stack/Grid/Focus, 2 to 4 components by size, ADR-018. Only Device Info is now unavailable. Next: Screen 29 |
| Screen 29 Settings Dashboard (`SettingsNavKey`, `feature/settings/`) | Implemented, build/unit-tested (273 tests); NOT device-verified (SESSION-021). Opened from Home and My Studio. Screens 30-33 have navigation contracts only; rows show "coming soon". Next: Screen 30 |
| Screen 30 Appearance and Language (`AppearanceLanguageNavKey`, `feature/settings/`) | Implemented, build/unit-tested (280 tests); NOT device-verified (SESSION-022). Theme, accent (`colorScheme.primary`), animation switch persisted; English only. Splash and Back bugs fixed. Rule: values that change must reach Navigation 3 entries as lambdas/State, never plain parameters. |
| Screen 31 Permissions and Widget performance (`PermissionsPerformanceNavKey`, `feature/settings/`) | Implemented, build/unit-tested (286 tests); NOT device-verified (SESSION-023). Real permission, battery and widget states; manual refresh; never requests a permission or battery exemption by itself. Next: Screen 32 |
| Screen 32 Backup and restore (`BackupRestoreNavKey`, `feature/settings/`, `data/backup/`) | Implemented, build/unit-tested (295 tests); NOT device-verified (SESSION-024). ZIP format 1 with manifest checksums (bump `BackupArchive.VERSION` on incompatible change); additive restore with journal rollback; no bindings, permissions or caches; not encrypted. Android cloud backup excludes designs and photos. Next: Screen 33 |
| Screen 33 Help, Privacy and About (`HelpAboutNavKey`, `feature/settings/`) | Implemented, build/unit-tested (302 tests); NOT device-verified (SESSION-025). Last of the 33 planned screens. Text in `strings_help.xml` must change with the behaviour it describes; add new dependencies to the licence list. Release blockers: audit.md. |
| Built-in widget library | Implemented | 110 templates (10 looks x 11 categories) in `domain/catalog/TemplateLibrary.kt`, drawn by the widget renderer; checked by eye on an emulator, launcher resizing not verified |
| Ads | Implemented | `core/ads`: banner (screens without bottom nav), native, interstitial (every third navigation click, never bottom-nav tabs; Save/Apply/Add), app open, rewarded. One Remote Config switch per placement (`docs/ads_config.json`, 1/0). Test ad IDs; partly checked on an emulator |
| Premium materials | Implemented | Holographic, Neon, Luxury show an `AD` tag; one watched rewarded ad unlocks that material until the process ends. Needs a network |
| Firebase Analytics, Crashlytics, Remote Config | Implemented, events not observed | Active only when `app/google-services.json` exists |
| Widget library and details | Implemented | See Screen 19 and the built-in library rows above |
| Glass Studio | Implemented, not fully device-verified | Apply button saves; feasibility limits RISK-001, RISK-002 |
| Widget creation and customization | Implemented, not fully device-verified | See the screen rows above |
| Widget data configuration | Implemented, not fully device-verified | See the screen rows above |
| Widget installation (pinning) | Implemented, not fully device-verified | Real launcher behaviour unverified (RISK-005) |
| Home screen simulator | Implemented, not fully device-verified | See the screen rows above |
| 20 widget categories | Implemented, not fully device-verified | 11 categories have a renderer; Device Information does not |
| Themes | Proposed | — |
| Wallpapers | Proposed | — |
| Icon packs | Proposed | Feasibility: RISK-006 |
| My Studio | Implemented, not fully device-verified | See the screen rows above |
| Community | Proposed | Requires backend decision |
| Premium membership | Dropped (SESSION-015) | No subscriptions or purchases. Since 2026-12-16 three materials need a rewarded ad (user request) |
| Account management | Proposed | Requires backend decision |
| Settings and support | Implemented, not fully device-verified | See the screen rows above |

---

## 12. Project Structure (Actual, 2026-12-16)

Single Gradle module (`:app`); layers are packages (ADR-015).

```
app/src/main/kotlin/com/lumina/glasswidgets/app/
├── GlassyApplication.kt · MainActivity.kt · MainViewModel.kt
├── di/ · ui/            app wiring, Navigation 3 host
├── core/                ads, common, designsystem, model
├── domain/              backup, catalog, design, music, repository, weather
├── data/                backup, catalog, design, di, music, repository, weather
├── feature/             splash, onboarding, home, explore, categories, create, saved, mystudio, settings
└── widget/              engine, render, provider, config, install, schedule, music, photo, di
app/src/test/ · app/src/androidTest/    mirror the main packages
```

---

## 13. Important Constraints

**Platform constraints**
- Home screen widgets are rendered by the launcher via RemoteViews/Glance; a Compose screen cannot be used as a widget (RISK-001, RISK-010).
- Widgets cannot blur live content behind them (RISK-002).
- Widget update frequency and background work are restricted by the OS and OEMs (RISK-003, RISK-007).
- Widget pinning requires launcher support and user confirmation (RISK-005).
- System-wide icon replacement is not possible for a normal app (RISK-006).
- Reading other apps' media sessions requires notification-listener access (RISK-008).

**Architecture constraints (approved)**
- Package dependency rules in `docs/ARCHITECTURE.md` §3/§5: no feature→feature, no domain→data, no Android imports in `core.model`/`core.common`/`domain`/`widget.engine`, no ViewModels in the widget engine. Not compiler-enforced (single module) — check imports in review (AUD-015).
- Versions only in `gradle/libs.versions.toml`; SDK levels only in `GlassyBuildConfig.kt`.
- Kotlin 2.2.10 library-compatibility constraint (§9).

**Product / legal constraints**
- Original branding and assets only; no copying from competitors.
- No hardcoded secrets; `local.properties` and credentials never committed.
- Fonts bundled only after licence verification.

**Privacy requirements**
- Request only necessary permissions, at the moment of need, with clear rationale; handle denied states.
- Location, photos, contacts, calendar, health, and media data are sensitive (`docs/ARCHITECTURE.md` §10); review backup rules (AUD-007).
- No new analytics, ads, or backend SDKs without approval. AdMob and Firebase are approved (ADR-019); new SDKs beyond these still need it.

**Process constraints (user preferences)**
- No unrequested features; no fabricated results.
- No commits or pushes without explicit authorization (local Git exists since SESSION-002).
- No dependency installs or architecture changes without approval.

---

## 14. Known Issues

See `audit.md` for details.

- AUD-007 — Resolved (SESSION-024): backup rules exclude designs, bindings and photos from cloud backup
- AUD-008 — Dependencies behind latest due to Kotlin 2.2.10 (Low, accepted)
- AUD-009 — Resolved (SESSION-022): appearance persisted
- AUD-018 — Resolved: splash exits (emulator, 2026-12-16)
- AUD-010 — Instrumented tests mostly not run (Medium)
- AUD-011 — Colour roles not contrast-audited (Low)
- AUD-012 — Default launcher icon (Low)
- AUD-020 — Resolved: `app/google-services.json` is never committed (user decision, 2026-12-16)
- AUD-014 — Release build not verified at runtime (Medium, Pending Verification)
- AUD-015 — Package boundaries not compiler-enforced (Low, accepted by ADR-015)
- RISK-001 – RISK-027 — feasibility and release risks; release blockers are at the end of `audit.md`
- Resolved in SESSION-002: AUD-001 – AUD-006, AUD-013

---

## 15. Pending Decisions

| # | Decision | Notes |
|---|---|---|
| 1 | Backend requirements | No user backend. Firebase is used for Analytics, Crashlytics and Remote Config only (ADR-019) |
| 2 | Weather provider | Open-Meteo in use (non-commercial tier, ADR-016). OPEN: commercial/paid terms before any monetised or promotional release (RISK-019) |
| 3 | Monetization model | RESOLVED (2026-12-16): free app with ads; three materials unlock by rewarded ad. No purchases |
| 4 | Final MVP scope | Subset of the 50 screens / 20 categories |
| 5 | Final branding and design-system approval | Tokens implemented provisionally; fonts; launcher icon |
| 6 | Material You dynamic colour | Provisionally disabled (ADR-012) |
| 7 | Kotlin upgrade timing | Currently 2.2.10 by choice (ADR-007, AUD-008) |
| 8 | CI | Remote is GitHub (public); no CI |
| 9 | Screenshot-testing tool | Deferred |

Resolved in SESSION-002: technology stack (ADR-003), minimum SDK (ADR-006), package name (ADR-004), architecture pattern (ADR-011, ADR-015), Git initialization (ADR-010).

---

## 16. Current Development State

**Exists (2026-12-16)**
- All 33 planned screens, 110 built-in widget templates in 11 categories, AdMob ads and Firebase.
- Debug build, 314 unit tests and lint (0 errors, 57 warnings) pass; androidTest sources compile.

**Partly verified**
- On a temporary API 36 emulator: onboarding, Home, Explore, Widget details, bottom navigation, test native / interstitial / rewarded ads, template rendering (`TemplateGalleryTest`).
- The user has started testing on their own phone.

**Not verified**
- Widget pinning and resizing on real launchers, location permission flow, 30-minute weather refresh over time, music widget with real players, backup and restore, live Remote Config updates, Firebase events, R8 release build.

**Not started**
- Device Information category, languages other than English, release preparation.

---

## 17. Next Recommended Task

1. Test the latest debug build on the phone and collect logcat for any crash.
2. Work through the release blockers at the end of `audit.md`.
