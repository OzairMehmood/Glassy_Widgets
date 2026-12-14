# memory.md — Persistent Project Knowledge Base

> Persistent knowledge for **Glassy — Widgets & Themes**. A new session must be able to understand the project from this file without any previous conversation history. Distinguish clearly between **Proposed**, **Approved**, **Implemented**, and **Tested**.

**Last updated:** 2026-12-14 (SESSION-001)

---

## 1. Project Identity

| Field | Value |
|---|---|
| Project name | Glassy — Widgets & Themes |
| Platform | Android-first |
| Product category | Personalization |
| Tagline | Your screen. Your style. |
| Current phase | Documentation and planning |
| Project root | `D:\Muhammad_Faizyaab\Glassy_Widgets\Code` |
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

**Status: PROPOSED — not yet approved.** Not applied to any code. The existing code uses the Android Studio template theme (`audit.md` AUD-004).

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

Open question: whether Material You dynamic colour is used at all (template currently enables it).

---

## 9. Proposed Technology Stack (Candidates — Not Finalized)

| Area | Candidate | Status |
|---|---|---|
| Language | Kotlin | Proposed (present in template) |
| UI | Jetpack Compose | Proposed (present in template) |
| Widgets | Jetpack Glance / RemoteViews | Proposed (not installed) |
| Local database | Room | Proposed (not installed) |
| Preferences | DataStore | Proposed (not installed) |
| Background work | WorkManager | Proposed (not installed) |
| Billing | Google Play Billing | Proposed (not installed) |
| Backend | Firebase or Supabase | Proposed (undecided, not installed) |
| Weather | Weather API (provider undecided) | Proposed |
| Health data | Health Connect where applicable | Proposed |

Kotlin and Compose exist only because Android Studio's template generated them; they are not yet formally approved as decisions.

### Toolchain found in the template (unverified build)

Gradle 9.6.0 · AGP 9.5.3 · Kotlin Compose plugin 2.2.10 · Compose BOM 2026.02.01 · compileSdk/targetSdk 37 · minSdk 24 · Java 11. See `audit.md` AUD-006.

---

## 10. Architecture Decision Register

| Decision ID | Decision | Reason | Alternatives considered | Approval status | Date |
|---|---|---|---|---|---|
| ADR-001 | Maintain five root documentation files (`CLAUDE.md`, `audit.md`, `memory.md`, `session log.md`, `session starter.md`) as the persistent project memory system | Sessions must resume without conversation history | Single README; wiki; issue tracker | Approved (requested by user) | 2026-12-14 |
| ADR-002 | Keep the existing Android Studio Compose template untouched during documentation initialization | Scope was documentation-only; no approval to modify or delete existing files | Delete template; restructure immediately | Approved (follows task instructions) | 2026-12-14 |
| ADR-003 | Final technology stack | — | See section 9 | Pending | — |
| ADR-004 | Final package name / applicationId | Permanent once published | Template default vs. brand domain | Pending (`audit.md` AUD-002) | — |

Add new decisions with the next sequential ID. Never silently change an approved decision.

---

## 11. Feature Implementation Status

Status values: **Proposed · Approved · Not Started · In Progress · Implemented · Tested · Blocked**

| Feature / module | Status | Notes |
|---|---|---|
| Project documentation system | Implemented | Created SESSION-001; verified by file inspection |
| App shell / navigation (5 tabs) | Proposed | — |
| Splash and onboarding | Proposed | — |
| Home and discovery | Proposed | — |
| Widget library and details | Proposed | — |
| Glass Studio | Proposed | Feasibility: RISK-001, RISK-002 |
| Widget creation and customization | Proposed | — |
| Widget data configuration | Proposed | — |
| Widget installation (pinning) | Proposed | Feasibility: RISK-005 |
| Home screen simulator | Proposed | — |
| 20 widget categories | Proposed | Various risks: RISK-003, 008, 009 |
| Themes | Proposed | — |
| Wallpapers | Proposed | — |
| Icon packs | Proposed | Feasibility: RISK-006 |
| My Studio | Proposed | — |
| Community | Proposed | Requires backend decision |
| Premium membership | Proposed | Requires monetization decision |
| Account management | Proposed | Requires backend decision |
| Settings and support | Proposed | — |
| Design system implementation | Proposed | Design system not approved |

---

## 12. Project Structure (Actual, after SESSION-001)

```
Code/
├── CLAUDE.md                  # Documentation (SESSION-001)
├── audit.md                   # Documentation (SESSION-001)
├── memory.md                  # Documentation (SESSION-001)
├── session log.md             # Documentation (SESSION-001)
├── session starter.md         # Documentation (SESSION-001)
├── .gitignore                 # Template
├── .gradle/                   # Gradle cache (gitignored)
├── .idea/workspace.xml        # IDE state (gitignored)
├── build.gradle.kts           # Template root build script
├── settings.gradle.kts        # rootProject "Glassy_Widgets_Muhammad_Faizyaab", includes :app
├── gradle.properties          # Template (config cache, build cache, parallel on)
├── local.properties           # sdk.dir only (gitignored, machine-specific)
├── gradlew, gradlew.bat
├── gradle/
│   ├── libs.versions.toml     # Version catalog
│   ├── gradle-daemon-jvm.properties
│   └── wrapper/ (gradle-wrapper.jar, gradle-wrapper.properties → Gradle 9.6.0)
└── app/
    ├── .gitignore
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── keepRules/rules.keep
        │   ├── java/com/ozair/glassy_widgets_muhammad_faizyaab/
        │   │   ├── MainActivity.kt
        │   │   └── ui/theme/ (Color.kt, Theme.kt, Type.kt)
        │   └── res/ (drawable, mipmap-*, values, xml)
        ├── test/…/ExampleUnitTest.kt
        └── androidTest/…/ExampleInstrumentedTest.kt
```

---

## 13. Important Constraints

**Platform constraints**
- Home screen widgets are rendered by the launcher via RemoteViews/Glance; capabilities are far narrower than in-app Compose (RISK-001, RISK-010).
- Widgets cannot blur live content behind them (RISK-002).
- Widget update frequency and background work are restricted by the OS and OEMs (RISK-003, RISK-007).
- Widget pinning requires launcher support and user confirmation (RISK-005).
- System-wide icon replacement is not possible for a normal app (RISK-006).
- Reading other apps' media sessions requires notification-listener access (RISK-008).

**Product / legal constraints**
- Original branding and assets only; no copying from competitors.
- No hardcoded secrets; `local.properties` and credentials never committed.

**Privacy requirements**
- Request only necessary permissions, at the moment of need, with clear rationale.
- Handle permission-denied states gracefully.
- Location, photos, contacts, calendar, and health data must be treated as sensitive; backup rules must be reviewed (AUD-007).

**Process constraints (user preferences)**
- No unrequested features; no fabricated results.
- No Git init, commits, or pushes without explicit authorization.
- No dependency installs or architecture changes without approval.

---

## 14. Known Issues

See `audit.md` for full details.

- AUD-001 — Git not initialized (Medium)
- AUD-002 — Package name / applicationId not finalized (High)
- AUD-003 — App name and theme identifiers off-brand (Low)
- AUD-004 — Template theme conflicts with proposed design system (Low)
- AUD-005 — Template placeholder code and tests (Low)
- AUD-006 — Build never verified (Medium, pending verification)
- AUD-007 — Backup configuration not reviewed (Low)
- RISK-001 – RISK-010 — Technical feasibility risks pending investigation

---

## 15. Pending Decisions

| # | Decision | Notes |
|---|---|---|
| 1 | Final technology stack | Kotlin + Compose present via template but not formally approved |
| 2 | Minimum Android SDK | Template default is 24; widget features (rounded corners, responsive layouts) improve at 31+ |
| 3 | Application package name | Currently `com.ozair.glassy_widgets_muhammad_faizyaab` (AUD-002) |
| 4 | Architecture pattern | e.g. MVVM/MVI, single- vs. multi-module |
| 5 | Backend requirements | Firebase vs. Supabase vs. none for MVP |
| 6 | Weather provider | Cost, licensing, rate limits |
| 7 | Monetization model | Subscription, one-time premium, ads, or hybrid |
| 8 | Final MVP scope | Subset of the 50 screens / 20 categories |
| 9 | Final branding and design approval | Design system currently proposed |
| 10 | Git initialization and remote hosting | AUD-001 |
| 11 | Use of Material You dynamic colour | AUD-004 |

---

## 16. Current Development State

**Exists**
- Unmodified Android Studio Compose template (single `:app` module, "Hello Android" screen).
- Five documentation files (created SESSION-001).

**Completed**
- Documentation and persistent memory system (SESSION-001).

**Not started**
- All product features, design system implementation, widgets, backend, billing, tests.
- No build has been run; build health is unknown (AUD-006).
- Git not initialized.

---

## 17. Next Recommended Task

Prepare detailed product requirements before development:

1. Product requirements document (PRD) with a defined MVP scope.
2. Screen specifications for MVP screens and dialogs.
3. Feasibility spikes for RISK-001 / RISK-002 (glass rendering in real widgets) — these shape the whole product.
4. Architecture plan and resolution of pending decisions (package name, min SDK, stack, architecture pattern).
5. Phased implementation roadmap.

Optionally, with authorization: initialize Git (AUD-001) and verify the template builds (AUD-006).
