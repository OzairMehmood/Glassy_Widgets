# Glassy — Architecture Decision Records

> Canonical decision register. `ai doc/memory.md` §10 keeps a one-line summary of each. IDs are sequential and never reused. Never silently change an approved decision — add a new record that supersedes it.

Status values: **Proposed · Approved · Superseded · Rejected · Provisional** (in use, pending a later approval).

---

### ADR-001 — Five-file documentation and memory system
- **Context:** Development spans many Claude Code sessions with no shared conversation memory.
- **Decision:** Maintain `CLAUDE.md`, `ai doc/memory.md`, `ai doc/audit.md`, `ai doc/session log.md`, `ai doc/session starter.md` (the last four in `ai doc/`) as the source of truth.
- **Alternatives:** Single README; external wiki; issue tracker only.
- **Consequences:** Every session must read and update these files.
- **Status:** Approved (user request) · **Date:** 2026-12-14

### ADR-002 — Leave the Android Studio template untouched during documentation setup
- **Context:** SESSION-001 was documentation-only.
- **Decision:** Do not modify the generated template.
- **Alternatives:** Restructure immediately.
- **Consequences:** Template issues logged as AUD-002–AUD-006.
- **Status:** Superseded by ADR-005 · **Date:** 2026-12-14

### ADR-003 — Core technology stack
- **Context:** Native, premium Android app with ~50 screens and a widget subsystem.
- **Decision:** Kotlin, Jetpack Compose, Material 3, single-activity, edge-to-edge, AndroidX ViewModel, Coroutines/Flow/StateFlow, Hilt + KSP, Gradle Kotlin DSL with version catalog (convention plugins later removed by ADR-015). Infrastructure libraries (Room, DataStore, Retrofit, Glance, Billing, …) are deferred until needed.
- **Alternatives:** Views/XML; Koin; KMP/Flutter (rejected: widget subsystem needs native RemoteViews/Glance).
- **Consequences:** Exact versions in `docs/TECH_STACK.md`.
- **Status:** Approved (Phase 01 brief + Stage A plan) · **Date:** 2026-12-14

### ADR-004 — Application identity
- **Context:** The template applicationId `com.ozair.glassy_widgets_muhammad_faizyaab` was off-brand and permanent once published (AUD-002).
- **Decision:** Namespace and applicationId `com.lumina.glasswidgets.app`; app name "Glassy Widgets: Widget & Icons"; versionName 0.1.0, versionCode 1. Updated 2026-12-16 at the user's request (new name and ID); Google Play availability of this ID not checked.
- **Alternatives:** Reverse-domain of an owned domain; keeping template ID.
- **Consequences:** ID is permanent after first Play release. `com.lumina` does not imply domain ownership; Play does not require it.
- **Status:** Approved (user, 2026-12-14) · **Date:** 2026-12-14

### ADR-005 — Replace the template with a modular foundation
- **Context:** Phase 01 requires a scalable modular structure.
- **Decision:** Delete template sources/tests and template colours; create 8 modules: `:app`, `:core:common`, `:core:model`, `:core:designsystem`, `:domain`, `:data`, `:feature:home`, `:widget:engine`. Defer all other modules (documented in `PROJECT_STRUCTURE.md`).
- **Alternatives:** Single module with packages (doesn't enforce boundaries); full target structure now (dozens of empty modules).
- **Consequences:** Boundaries enforced by Gradle; modules added incrementally.
- **Status:** Superseded by ADR-015 (template replacement stands; module split replaced by packages) · **Date:** 2026-12-14

### ADR-006 — SDK levels
- **Context:** Need broad reach, widget pinning (API 26+), Play compliance, and compatibility with current AndroidX.
- **Decision:** `minSdk 26`, `targetSdk 37`, `compileSdk 37.1`. 37.1 is required by Compose BOM 2026.12.00 AAR metadata.
- **Alternatives:** minSdk 24 (template), minSdk 31 (simpler widget code, smaller reach); targetSdk 36 (minimum Play requirement).
- **Consequences:** API 31+ widget features (rounded corners, responsive layouts) need version checks.
- **Status:** Approved (user, 2026-12-14; 37.1 minor level required by dependency) · **Date:** 2026-12-14

### ADR-007 — Kotlin 2.2.10 (AGP built-in default)
- **Context:** User chose to keep the Kotlin version already in the project rather than 2.4.21 or 2.5.0.
- **Decision:** Kotlin 2.2.10 with AGP 9 built-in Kotlin; library versions constrained accordingly: Hilt 2.59.2, kotlinx-serialization 1.9.0, kotlinx-coroutines 1.10.2; KSP 2.3.15.
- **Alternatives:** Kotlin 2.4.21 (recommended in Stage A); 2.5.0.
- **Consequences:** Several dependencies lag their latest releases (AUD-008). Future library additions must be checked for stdlib ≤ 2.3 metadata. Upgrading Kotlin is a deliberate, separate task.
- **Status:** Approved (user) · **Date:** 2026-12-14

### ADR-008 — Navigation 3
- **Context:** Need type-safe, single-activity navigation with future deep links and widget-configuration entry points.
- **Decision:** `androidx.navigation3` 1.2.2; app-owned back stack; `@Serializable NavKey`s with stable IDs; features expose entry-provider extensions; only implemented destinations are registered.
- **Alternatives:** Navigation Compose 2.10 type-safe routes.
- **Consequences:** Requires kotlinx-serialization in feature modules.
- **Status:** Approved (user) · **Date:** 2026-12-14

### ADR-009 — Convention plugins in `build-logic`
- **Context:** 8 modules share SDK, JVM, Compose, and Hilt configuration.
- **Decision:** Included build `build-logic` with plugins `glassy.android.application`, `.library`, `.compose`, `.feature`, `.hilt`, `glassy.jvm.library`.
- **Alternatives:** `subprojects {}` blocks; copy-pasted module scripts.
- **Consequences:** One place to change SDK/JVM settings; module scripts stay a few lines.
- **Status:** Superseded by ADR-015 (`build-logic` removed; configuration lives in `app/build.gradle.kts`) · **Date:** 2026-12-14

### ADR-010 — Local Git repository
- **Context:** AUD-001; a large restructure needed to be reversible.
- **Decision:** `git init` on branch `main`, baseline commit `b335494` before restructuring. No remote; nothing pushed.
- **Status:** Approved (user) · **Date:** 2026-12-14

### ADR-011 — Pure Kotlin core and domain; design system independent of domain
- **Context:** Business rules and widget contracts must be testable without Android and reusable by widget adapters.
- **Decision:** `core.common`, `core.model`, `domain`, `widget.engine` contain no Android/Compose code. `GlassyTheme` takes `darkTheme` / `amoled` flags; the app maps `ThemeMode` to them.
- **Consequences:** Android-specific types require mapping at the `data` / app boundary.
- **Status:** Approved; amended by ADR-015 (originally enforced by the `kotlin-jvm` plugin in separate modules; now enforced by convention and review) · **Date:** 2026-12-14 (amended 2026-12-15)

### ADR-012 — Material You dynamic colour disabled
- **Context:** Dynamic colour would replace the brand palette on Android 12+.
- **Decision:** `GlassyTheme` does not use dynamic colour.
- **Status:** Provisional — revisit at design-system approval · **Date:** 2026-12-14

### ADR-013 — Temporary in-memory theme preference repository
- **Context:** `domain`/`data`/Hilt wiring needed a real, end-to-end contract; DataStore is not yet approved.
- **Decision:** `InMemoryThemePreferenceRepository` implements `ThemePreferenceRepository`; clearly labelled temporary.
- **Consequences:** Preference resets on process death (AUD-009). Replace with DataStore implementation.
- **Status:** Superseded (SESSION-022): `DataStoreThemePreferenceRepository` persists theme, accent and the animation switch in the existing Preferences DataStore · **Date:** 2026-12-14

### ADR-014 — JUnit 4 for all tests
- **Context:** Android instrumentation and Compose UI tests use JUnit 4; mixing JUnit 5/6 for JVM modules adds configuration.
- **Decision:** JUnit 4.13.2 everywhere; `kotlinx-coroutines-test` for coroutine/Flow tests.
- **Alternatives:** JUnit 5/6 for pure modules.
- **Status:** Approved (Stage A plan) · **Date:** 2026-12-14

### ADR-015 — Single Gradle module with layered packages
- **Context:** After the multi-module foundation was built, the user asked for the whole structure to live inside the app's `com.lumina.glasswidgets.app` package rather than as separate root-level folders (`core/`, `data/`, `feature/`, …).
- **Decision:** One Gradle module (`:app`). Layers are packages: `com.lumina.glasswidgets.app.core.{common,model,designsystem}`, `.domain`, `.data`, `.feature.<name>`, `.widget.engine`, plus root/`di`/`ui` for app wiring. `build-logic` convention plugins removed; configuration in `app/build.gradle.kts`. Package names were kept identical to the former module namespaces.
- **Alternatives:** Keep the 8-module structure (ADR-005) — stronger compile-time boundary enforcement and build parallelism, but more Gradle files.
- **Consequences:** Simpler project tree and build. Layer boundaries (no Android in pure layers, no feature→feature, no domain→data) are no longer compiler-enforced; they are enforced by review and the import check in `PROJECT_STRUCTURE.md` §4. Extraction to modules later is mechanical because package names match. `TYPESAFE_PROJECT_ACCESSORS` no longer used.
- **Status:** Approved (user, 2026-12-15) · **Date:** 2026-12-15

## ADR-016 - Weather: Open-Meteo, platform JobScheduler, no HTTP library
- **Status:** Provisional (implemented SESSION-018), 2026-12-16
- **Decision:** Open-Meteo forecast and geocoding behind a `WeatherProvider` interface; `HttpURLConnection` plus `kotlinx-serialization-json` 1.9.0 for parsing; `JobScheduler` instead of WorkManager.
- **Consequences:** No API key or new runtime library beyond the JSON parser. The free tier is non-commercial only, so a commercial release needs a paid plan or another provider. Jobs are not persisted across reboot; the widget update after boot re-arms them.

## ADR-017 — Music widget uses media sessions through a notification listener

- **Status:** Provisional (2026-12-16, SESSION-019; requested by the Screen 27 specification)
- **Context:** Android exposes other apps' media sessions (`MediaSessionManager.getActiveSessions`) only to holders of notification access or a privileged permission.
- **Decision:** Declare a `NotificationListenerService` that processes no notifications (delivery disabled by manifest meta-data on Android 12+), request access only from Music Studio after an explanation, and read sessions, metadata and artwork in memory only. Widget buttons go through a non-exported receiver. No foreground service, polling or alarms.
- **Consequences:** Broad permission with Play review exposure; player compatibility varies; updates stop if the system unbinds the listener. See audit RISK-020.

## ADR-018 — Fusion is a flat component list in design extras, drawn as nested RemoteViews

- **Status:** Provisional (2026-12-16, SESSION-020; requested by the Screen 28 specification)
- **Context:** A Fusion widget must show real data from several categories with separate tap targets, without breaking saved designs or duplicating providers.
- **Decision:** Store components as versioned `f.*` keys in `WidgetDesign.extras`; treat each component as an ordinary `WidgetDesign` of its category (`asComponent`, `parts()`) so specs, panels, painters and scheduling are reused. Render with two fixed weighted layouts and one nested RemoteViews per component; one geometry function serves preview and widget.
- **Consequences:** No codec or schema change; no freeform placement or nesting of Fusion; nested weights (lint warnings); launcher behaviour unverified. See audit RISK-021.

## ADR-019 — AdMob ads with Firebase (approved by owner request, 2026-12-16)

Ads (banner, native, interstitial, app open) and Firebase Analytics, Crashlytics and Remote Config live in `core/ads`.
Switches and unit IDs come from the Remote Config value `ads_config_json`; missing IDs fall back to Google test units.
Firebase plugins apply only when `app/google-services.json` exists. Library versions are held back to stay on Kotlin 2.2.10.
Holographic, Neon and Luxury materials unlock for the app session after a watched rewarded ad; no subscriptions or purchases.
