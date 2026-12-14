# audit.md — Living Project Audit

> Living audit register for **Glassy — Widgets & Themes**. Record only verified findings. Feasibility concerns are tracked separately as risks, not bugs. Never delete issues — move resolved ones to the Resolved Issues section.

---

## 1. Audit Overview

| Field | Value |
|---|---|
| Project name | Glassy — Widgets & Themes |
| Current project phase | Documentation and planning |
| Last audit date | 2026-12-14 |
| Last audit session | SESSION-001 |
| Audit scope | Initial directory inspection: file inventory, Git status, Gradle/build configuration, manifest, source files, resources |
| Overall project status | Unmodified Android Studio Compose template present; no product features implemented; not built or tested; Git not initialized |

---

## 2. Current Project Assessment (SESSION-001, 2026-12-14)

Findings from the actual directory inspection. Nothing below was modified during SESSION-001.

**Git:** Not a Git repository (`git status` → "fatal: not a git repository"). No `.git` in the project root or parent folders.

**Existing content:** The directory was **not empty**. It contains an Android Studio "Empty Activity (Jetpack Compose)" template, generated 2026-12-14 (timestamp in `gradle/wrapper/gradle-wrapper.properties`).

| Item | Actual value |
|---|---|
| Root project name | `Glassy_Widgets_Muhammad_Faizyaab` (`settings.gradle.kts`) |
| Modules | `:app` only |
| Namespace / applicationId | `com.ozair.glassy_widgets_muhammad_faizyaab` |
| compileSdk / targetSdk / minSdk | 37 / 37 / 24 |
| versionCode / versionName | 1 / "1.0" |
| Java compatibility | 11 |
| Gradle wrapper | 9.6.0 |
| Android Gradle Plugin | 9.5.3 |
| Kotlin (Compose compiler plugin) | 2.2.10 |
| Compose BOM | 2026.02.01 |
| Other dependencies | core-ktx 1.19.1, lifecycle-runtime-ktx 2.11.1, activity-compose 1.13.0, Material 3 (via BOM) |
| Test dependencies | JUnit 4.13.2, AndroidX JUnit 1.3.0, Espresso 3.7.0, Compose UI test |
| Build script DSL | Kotlin DSL with version catalog (`gradle/libs.versions.toml`) |
| Release optimization | R8 optimization enabled for release (`optimization { enable = true }`), keep rules in `app/src/main/keepRules/rules.keep` |
| Source code | `MainActivity.kt` (template "Hello Android" Greeting), `ui/theme/Color.kt`, `Theme.kt`, `Type.kt` (template Material 3 purple palette, dynamic colour on) |
| Tests | Template `ExampleUnitTest.kt` and `ExampleInstrumentedTest.kt` only |
| Resources | Default launcher icons, template `colors.xml`, `strings.xml` (`app_name = Glassy_Widgets_Muhammad_Faizyaab`), `themes.xml`, backup/data-extraction rules |
| Manifest | One launcher activity; no permissions; no widget receivers; `allowBackup="true"` |
| Build outputs | No `app/build` or root `build` directory — the project has **never been built** |
| IDE/Gradle state | `.idea/workspace.xml` and `.gradle/9.6.0/` caches exist (IDE opened/synced the project); both are gitignored |
| `local.properties` | Present; contains only `sdk.dir` (machine-specific, gitignored). No secrets found |
| Product features | **None implemented** |

---

## 3. Audit Summary

| Category | Count | Issue IDs |
|---|---|---|
| Critical issues | 0 | — |
| High-priority issues | 1 | AUD-002 |
| Medium-priority issues | 2 | AUD-001, AUD-006 |
| Low-priority issues | 4 | AUD-003, AUD-004, AUD-005, AUD-007 |
| Resolved issues | 0 | — |
| Pending verification | 1 | AUD-006 (build health unverified) |
| Technical feasibility risks (pending investigation) | 10 | RISK-001 – RISK-010 |

---

## 4. Issue Tracking Format

Every issue uses this template:

```
### AUD-XXX — <Title>
- Category:
- Severity: Critical | High | Medium | Low
- Status: Open | In Progress | Resolved | Won't Fix | Pending Verification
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

IDs are sequential and never reused (AUD-001, AUD-002, AUD-003, …). Risks use RISK-XXX.

---

## 5. Open Issues

### AUD-001 — Git repository not initialized
- **Category:** Build and deployment / Dependency management
- **Severity:** Medium
- **Status:** Open
- **Affected file or module:** Project root
- **Description:** The project has no version control. Changes cannot be tracked, reviewed, or reverted.
- **Expected behaviour:** Project under Git with a sensible `.gitignore` before application development begins.
- **Actual behaviour:** `git status` reports "not a git repository".
- **Root cause:** Project was created in Android Studio without enabling VCS.
- **Recommended solution:** With user authorization, run `git init`, confirm `.gitignore` excludes `local.properties`, `.gradle`, `build/`, and IDE caches, then make an initial commit. Decide on a remote (e.g. private GitHub repo).
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-002 — Template-generated package name / applicationId not finalized
- **Category:** Architecture / Build and deployment
- **Severity:** High
- **Status:** Open (awaiting decision — see `memory.md` Pending Decisions)
- **Affected file or module:** `app/build.gradle.kts` (`namespace`, `applicationId`), Kotlin package directories under `app/src/*/java/com/ozair/glassy_widgets_muhammad_faizyaab/`
- **Description:** The applicationId `com.ozair.glassy_widgets_muhammad_faizyaab` was auto-generated from the project name. It contains underscores and a personal name and does not reflect the product brand. Once published to Google Play, the applicationId can never be changed.
- **Expected behaviour:** A deliberate, brand-appropriate, permanent applicationId (e.g. reverse-domain of an owned domain) approved before any release or Play Console setup.
- **Actual behaviour:** Template default in place.
- **Root cause:** Android Studio derived it from the project name.
- **Recommended solution:** Decide the final package name early (before significant code exists), then rename namespace, applicationId, and package directories in one controlled change.
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-003 — App display name and theme identifiers do not match branding
- **Category:** UI/UX consistency
- **Severity:** Low
- **Status:** Open
- **Affected file or module:** `app/src/main/res/values/strings.xml`, `app/src/main/res/values/themes.xml`, `settings.gradle.kts`, `ui/theme/Theme.kt`
- **Description:** `app_name` is `Glassy_Widgets_Muhammad_Faizyaab`; the XML theme is `Theme.Glassy_Widgets_Muhammad_Faizyaab`; the Compose theme function is `Glassy_Widgets_Muhammad_FaizyaabTheme` (non-idiomatic Kotlin naming).
- **Expected behaviour:** Launcher label "Glassy" (or approved variant); idiomatic names such as `GlassyTheme`.
- **Actual behaviour:** Template-derived names.
- **Root cause:** Template generation.
- **Recommended solution:** Rename alongside the AUD-002 package change once branding is approved.
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-004 — Template theme conflicts with proposed design system
- **Category:** UI/UX consistency / Technical debt
- **Severity:** Low
- **Status:** Open
- **Affected file or module:** `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/theme/Type.kt`, `res/values/colors.xml`
- **Description:** Template Material 3 purple palette, default font family, and `dynamicColor = true` (Material You) are in place. Dynamic colour would override a branded glass palette on Android 12+. No Light/Dark/AMOLED mode structure exists.
- **Expected behaviour:** Centralized design tokens matching the approved design system (see `memory.md`), with an explicit decision on dynamic colour.
- **Actual behaviour:** Template defaults.
- **Root cause:** Template generation; design system not yet approved.
- **Recommended solution:** Replace once the design system is approved; record the dynamic-colour decision in the decision register.
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-005 — Template placeholder code and tests present
- **Category:** Code quality / Testing
- **Severity:** Low
- **Status:** Open
- **Affected file or module:** `MainActivity.kt` (`Greeting`, `GreetingPreview`), `ExampleUnitTest.kt`, `ExampleInstrumentedTest.kt`
- **Description:** "Hello Android" placeholder UI and example tests exist. They must not be counted as product functionality or meaningful test coverage.
- **Expected behaviour:** Placeholders replaced by real app shell and real tests as development begins.
- **Actual behaviour:** Template placeholders.
- **Root cause:** Template generation.
- **Recommended solution:** Remove/replace during app-shell implementation.
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-006 — Build health unverified (never built)
- **Category:** Build and deployment / Android compatibility
- **Severity:** Medium
- **Status:** Pending Verification
- **Affected file or module:** Gradle configuration (`build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, wrapper)
- **Description:** No build output exists. Toolchain compatibility (Gradle 9.6.0, AGP 9.5.3, Kotlin 2.2.10 Compose plugin, compileSdk 37, Compose BOM 2026.02.01) has not been confirmed. Building was intentionally not attempted in SESSION-001 (documentation-only scope).
- **Expected behaviour:** `gradlew assembleDebug` and `gradlew test` succeed.
- **Actual behaviour:** Unknown.
- **Root cause:** Not yet attempted.
- **Recommended solution:** With approval, run a debug build and unit tests; record results here and in `session log.md`.
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-007 — Backup configuration not reviewed for privacy
- **Category:** Privacy / Security
- **Severity:** Low
- **Status:** Open
- **Affected file or module:** `AndroidManifest.xml` (`android:allowBackup="true"`), `res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`
- **Description:** Template backup settings are enabled with default rules. Future data (account tokens, photos chosen for widgets, location for weather) may require explicit exclusion.
- **Expected behaviour:** Backup rules deliberately define what is and is not backed up.
- **Actual behaviour:** Template defaults.
- **Root cause:** Template generation.
- **Recommended solution:** Review once data storage design exists.
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

---

## 6. Audit Categories

Each category lists linked issues and the current state. "No findings" means not yet applicable or nothing found, not that the area has passed an audit.

| Category | Linked issues / risks | Current state |
|---|---|---|
| Architecture | AUD-002 | No architecture defined; single template module |
| Code quality | AUD-005 | Template code only |
| UI/UX consistency | AUD-003, AUD-004 | Design system proposed, not applied |
| Widget functionality | RISK-001, 003, 005, 010 | No widgets exist |
| Android compatibility | AUD-006, RISK-004 | minSdk 24 (template default, not decided) |
| Performance | RISK-002 | Not assessable |
| Battery consumption | RISK-003, RISK-007 | Not assessable |
| Security | AUD-007 | No secrets found; `local.properties` gitignored |
| Privacy | AUD-007 | No data collection exists yet |
| Accessibility | — | Not assessable |
| Permissions | — | Manifest declares no permissions |
| Dependency management | AUD-001, AUD-006 | Version catalog in use; versions unverified |
| Testing | AUD-005 | Example tests only; never run |
| Build and deployment | AUD-001, AUD-002, AUD-006 | Never built; no CI; no signing config |
| Documentation | — | Five documentation files created in SESSION-001 |
| Technical debt | AUD-003, AUD-004, AUD-005 | Template naming and placeholders |

---

## 7. Technical Feasibility Risks (Pending Investigation)

These are **not confirmed bugs**. Each must be investigated and resolved into a design decision before the related feature is approved.

| ID | Risk | Concern to investigate | Status |
|---|---|---|---|
| RISK-001 | Home screen widget rendering limitations | App widgets render via RemoteViews/Glance with a restricted set of views; no arbitrary Compose drawing, shaders, or custom views. True "liquid glass" may need pre-rendered bitmaps or layered drawables. | Pending investigation |
| RISK-002 | Real-time wallpaper blur limitations | Widgets cannot read or blur the content behind them in real time. Likely requires sampling the wallpaper (permissions vary by Android version) and pre-rendering blurred backgrounds per widget position. | Pending investigation |
| RISK-003 | Widget refresh restrictions | `updatePeriodMillis` minimum is 30 min; frequent updates need WorkManager/alarms and are subject to Doze and battery limits. Live clocks need `TextClock`/`Chronometer`. | Pending investigation |
| RISK-004 | Launcher compatibility | Widget sizing, corner radii, resizing, and rendering vary across launchers (Pixel, Samsung One UI, MIUI, third-party). | Pending investigation |
| RISK-005 | Automatic widget pinning | `requestPinAppWidget` requires launcher support and user confirmation; cannot silently place widgets. | Pending investigation |
| RISK-006 | Icon pack application restrictions | Apps cannot change other apps' launcher icons system-wide; icon packs work only through supporting third-party launchers or via shortcut-based workarounds. | Pending investigation |
| RISK-007 | Background execution and battery optimization | OEM battery killers and background limits may stop widget updates; data widgets need efficient scheduling. | Pending investigation |
| RISK-008 | Media session compatibility | Music widgets need notification-listener access to read other apps' media sessions; behaviour varies by player app. | Pending investigation |
| RISK-009 | Weather API reliability | Provider choice, cost, rate limits, licensing, offline fallback, and location permission handling are undecided. | Pending investigation |
| RISK-010 | Advanced widget layout limitations | Responsive sizes, rounded corners (API 31+), nested layouts, and per-size layouts differ by API level; complex "Widget Fusion" layouts may exceed RemoteViews limits. | Pending investigation |

---

## 8. Resolved Issues

No issues have been resolved yet.

| ID | Title | Resolution | Verification result | Date resolved |
|---|---|---|---|---|
| — | — | — | — | — |

---

## 9. Pending Audit Tasks

Perform once the architecture and source code exist (or when authorized):

- [ ] Verify the template builds and unit tests pass (AUD-006).
- [ ] Confirm Gradle / AGP / Kotlin / compileSdk version compatibility.
- [ ] Review the final package name and rename change (AUD-002, AUD-003).
- [ ] Review module structure against the approved architecture.
- [ ] Audit design token centralization and theme modes (Light / Dark / AMOLED).
- [ ] Prototype and audit glass rendering in a real home screen widget (RISK-001, RISK-002).
- [ ] Measure widget update frequency and battery impact (RISK-003, RISK-007).
- [ ] Test widgets on at least Pixel Launcher and Samsung One UI (RISK-004).
- [ ] Audit permissions requested vs. permissions needed.
- [ ] Privacy review of stored data and backup rules (AUD-007).
- [ ] Accessibility audit: contrast on glass, TalkBack labels, font scaling, touch targets.
- [ ] Dependency audit: unused libraries, licences, vulnerabilities.
- [ ] Release build audit: R8 rules, signing, versioning.
- [ ] Verify Git setup and `.gitignore` coverage once Git is initialized (AUD-001).
