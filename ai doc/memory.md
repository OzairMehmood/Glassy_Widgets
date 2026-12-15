# memory.md — Persistent Project Knowledge Base

> Persistent knowledge for **Glassy — Widgets & Themes**. A new session must be able to understand the project from this file without any previous conversation history. Distinguish clearly between **Proposed**, **Approved**, **Implemented**, and **Tested**.

**Last updated:** 2026-12-15 (SESSION-002)

---

## 1. Project Identity

| Field | Value |
|---|---|
| Project name | Glassy — Widgets & Themes |
| Platform | Android-first |
| Product category | Personalization |
| Tagline | Your screen. Your style. |
| Current phase | Phase 01 complete — architecture foundation (no product features) |
| Project root | `D:\Muhammad_Faizyaab\Glassy_Widgets\Code` |
| Application name | Glassy Widgets |
| Namespace / applicationId | `com.glassy.widgets` (approved, ADR-004 — permanent once published) |
| SDK levels | minSdk 26 · targetSdk 37 · compileSdk 37.1 (ADR-006) |
| Version | 0.1.0 (versionCode 1) |
| Version control | Local Git, branch `main`, no remote |
| Competitor reference | https://play.google.com/store/apps/details?id=com.glassywidgets.app (reference only — no copying of assets or code) |

---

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

**Status: PROPOSED — not yet approved.** Since SESSION-002 the tokens below are implemented *provisionally* in package `com.glassy.widgets.core.designsystem` (palette, spacing, radius, size, elevation; Light/Dark/AMOLED schemes; dynamic colour off — ADR-012). Role mapping is not contrast-audited (`audit.md` AUD-011). Fonts use the platform default until licensed assets are approved.

**Design direction:** Premium Liquid Glass and Minimalism.

### Colour tokens

| Token | Hex |
|---|---|
| Obsidian Black | `#0B0D17` |
| Midnight Navy | `#1B2035` |
| Liquid Lavender | `#A995FF` |
| Glacier Cyan | `#8FE9FF` |
| Pearl White | `#F7F8FF` |
| Silver Mist | `#B4BCD0` |
| Champagne Gold | `#F5D68D` |
| Mint Green | `#66E8B5` |
| Soft Coral | `#FF7B8B` |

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
| Room, DataStore, Retrofit/OkHttp, Coil, WorkManager, Glance/RemoteViews, Play Billing, Health Connect, Weather API, cloud backup, AI provider | — | Deferred (not installed) |

**Kotlin 2.2.10 constraint:** any new library must have been compiled with Kotlin ≤ 2.3 (check `kotlin-stdlib` in its Gradle module metadata) — e.g. Hilt ≥ 2.60 and kotlinx-serialization ≥ 1.10 are incompatible.

---

## 10. Architecture Decision Register (summary)

Full records with context and consequences: `docs/DECISIONS.md` (canonical).

| ID | Decision | Status | Date |
|---|---|---|---|
| ADR-001 | Five-file documentation/memory system | Approved | 2026-12-14 |
| ADR-002 | Leave template untouched in SESSION-001 | Superseded by ADR-005 | 2026-12-14 |
| ADR-003 | Core stack: Kotlin, Compose, M3, ViewModel, Coroutines/Flow, Hilt+KSP, version catalog; infra deferred | Approved | 2026-12-14 |
| ADR-004 | Identity `com.glassy.widgets`, "Glassy Widgets", 0.1.0 | Approved (user) | 2026-12-14 |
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
| ADR-015 | Single `:app` module; layers as packages under `com.glassy.widgets` | Approved (user) | 2026-12-15 |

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
| Splash and onboarding | Proposed | — |
| Home and discovery | Proposed | — |
| Widget library and details | Proposed | — |
| Glass Studio | Proposed | Feasibility: RISK-001, RISK-002 |
| Widget creation and customization | Proposed | Validation contract exists |
| Widget data configuration | Proposed | — |
| Widget installation (pinning) | Proposed | Feasibility: RISK-005 |
| Home screen simulator | Proposed | — |
| 20 widget categories | Proposed | Enum exists; no widgets. Risks: RISK-003, 008, 009 |
| Themes | Proposed | — |
| Wallpapers | Proposed | — |
| Icon packs | Proposed | Feasibility: RISK-006 |
| My Studio | Proposed | — |
| Community | Proposed | Requires backend decision |
| Premium membership | Proposed | Requires monetization decision |
| Account management | Proposed | Requires backend decision |
| Settings and support | Proposed | — |

---

## 12. Project Structure (Actual, after SESSION-002)

Single Gradle module (`:app`); layers are packages (ADR-015). Full tree: `docs/PROJECT_STRUCTURE.md`.

```
app/src/main/kotlin/com/glassy/widgets/
├── GlassyApplication.kt · MainActivity.kt · MainViewModel.kt
├── di/                  CoroutinesModule
├── ui/                  GlassyApp (Navigation 3 host)
├── core/common/         dispatcher/, error/
├── core/model/          appearance/ThemeMode, widget/ (category, size, material, IDs)
├── core/designsystem/   theme/ (GlassyTheme, Color, Typography, Shape), tokens/
├── domain/repository/   ThemePreferenceRepository
├── data/                repository/InMemoryThemePreferenceRepository, di/DataModule
├── feature/home/        navigation/HomeNavigation, presentation/HomeScreen
└── widget/engine/       template/, configuration/
app/src/test/…           mirrors main packages (16 tests)
app/src/androidTest/…    feature/home/presentation/HomeScreenTest
```

Root: `app/`, `docs/`, `gradle/`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, wrapper scripts, and the documentation files.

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
- No analytics, ads, or backend SDKs without approval.

**Process constraints (user preferences)**
- No unrequested features; no fabricated results.
- No commits or pushes without explicit authorization (local Git exists since SESSION-002).
- No dependency installs or architecture changes without approval.

---

## 14. Known Issues

See `audit.md` for details.

- AUD-007 — Backup configuration not reviewed (Low)
- AUD-008 — Dependencies behind latest due to Kotlin 2.2.10 (Low, accepted)
- AUD-009 — Theme preference not persisted (Medium)
- AUD-010 — Instrumentation tests blocked: no device/emulator (Medium, Blocked)
- AUD-011 — Colour roles not contrast-audited (Low)
- AUD-012 — Temporary smoke-test screen and default launcher icon (Low)
- AUD-014 — Release build not verified at runtime (Medium, Pending Verification)
- AUD-015 — Package boundaries not compiler-enforced (Low, accepted by ADR-015)
- RISK-001 – RISK-010 — Technical feasibility risks pending investigation
- Resolved in SESSION-002: AUD-001 – AUD-006, AUD-013

---

## 15. Pending Decisions

| # | Decision | Notes |
|---|---|---|
| 1 | Backend requirements | Firebase vs. Supabase vs. none for MVP |
| 2 | Weather provider | Cost, licensing, rate limits |
| 3 | Monetization model | Subscription, one-time premium, ads, or hybrid |
| 4 | Final MVP scope | Subset of the 50 screens / 20 categories |
| 5 | Final branding and design-system approval | Tokens implemented provisionally; fonts; launcher icon |
| 6 | Material You dynamic colour | Provisionally disabled (ADR-012) |
| 7 | Kotlin upgrade timing | Currently 2.2.10 by choice (ADR-007, AUD-008) |
| 8 | Git remote hosting and CI | Local repo only |
| 9 | Screenshot-testing tool | Deferred |

Resolved in SESSION-002: technology stack (ADR-003), minimum SDK (ADR-006), package name (ADR-004), architecture pattern (ADR-011, ADR-015), Git initialization (ADR-010).

---

## 16. Current Development State

**Exists and verified**
- Single-module Android foundation (`:app`, layered packages under `com.glassy.widgets`); clean `assembleDebug` and unsigned `assembleRelease` succeed.
- 16 unit tests pass; lint reviewed (only `NewerVersionAvailable` advisories).
- Temporary smoke-test screen ("Glassy Widgets / Architecture foundation ready.").
- Local Git repository with baseline commit `b335494`.

**Not verified**
- App has never been launched on a device or emulator; instrumentation test never run (AUD-010, AUD-014).

**Not started**
- All product features, real widgets, persistence, networking, billing, backend.

**Uncommitted**
- All Phase 01 changes are in the working tree, awaiting the user's commit authorization.

---

## 17. Next Recommended Task

1. With authorization: commit the Phase 01 foundation.
2. Create an emulator (installed API 36 image) or connect a device; run `connectedDebugAndroidTest` and launch debug + release builds (AUD-010, AUD-014).
3. Then Phase 02 options (user to choose):
   - **Widget feasibility spike** — prove a glass-style Glance widget with a pre-rendered background on real launchers (RISK-001/002/004). Recommended first: it de-risks the core product.
   - **App shell** — 5-tab navigation, `core.ui` package, DataStore-backed preferences (AUD-009).
   - **Product requirements / MVP scope** document.
