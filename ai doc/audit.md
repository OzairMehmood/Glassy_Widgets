# audit.md — Living Project Audit

> Living audit register for **Glassy — Widgets & Themes**. Record only verified findings. Feasibility concerns are tracked separately as risks, not bugs. Never delete issues — move resolved ones to the Resolved Issues section.

---

## 1. Audit Overview

| Field | Value |
|---|---|
| Project name | Glassy — Widgets & Themes |
| Current project phase | Phase 01 complete — architecture foundation |
| Last audit date | 2026-12-15 |
| Last audit session | SESSION-002 |
| Audit scope | Gradle configuration, package structure, manifest, build/test/lint results, release build, documentation |
| Overall project status | Single-module foundation (`:app`, layered packages) builds (debug + unsigned release), 16/16 unit tests pass, lint reviewed. Instrumentation tests blocked (no device). No product features. |

---

## 2. Current Project Assessment (SESSION-002, 2026-12-14)

| Area | Finding | Evidence |
|---|---|---|
| Version control | Local Git repo on `main`; baseline commit `b335494`; foundation changes uncommitted (awaiting authorization) | `git log` |
| Identity | `com.glassy.widgets`, versionName 0.1.0, versionCode 1, label "Glassy Widgets", targetSdk 37 | `aapt2 dump badging app-debug.apk` |
| Structure | One Gradle module `:app`; layers as packages under `com.glassy.widgets` (ADR-015). Imports match docs/ARCHITECTURE.md §5; no Android imports in core.model/core.common/domain/widget.engine | Source tree and imports inspected (2026-12-15) |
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
| Medium-priority issues | 3 | AUD-009, AUD-010, AUD-014 |
| Low-priority issues | 5 | AUD-007, AUD-008, AUD-011, AUD-012, AUD-015 |
| Resolved issues | 7 | AUD-001 – AUD-006, AUD-013 (follow-up work from AUD-004/005 tracked as AUD-011/012) |
| Pending verification / blocked | 2 | AUD-010 (blocked: no device), AUD-014 (release runtime) |
| Technical feasibility risks (pending investigation) | 10 | RISK-001 – RISK-010 |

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
- **Status:** Open
- **Affected file or module:** `app/src/main/AndroidManifest.xml` (`allowBackup="true"`), `res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`
- **Description:** Template backup rules retained. Future data (tokens, photo URIs, location) may need explicit exclusion.
- **Expected behaviour:** Backup rules deliberately include/exclude each data store.
- **Actual behaviour:** Template defaults (no app data stored yet).
- **Root cause:** Template generation.
- **Recommended solution:** Define rules when Room/DataStore are introduced.
- **Resolution:** —
- **Verification status:** Not verified
- **Date discovered:** 2026-12-14
- **Date resolved:** —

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
- **Status:** Open
- **Affected file or module:** `app/.../widgets/data/repository/InMemoryThemePreferenceRepository.kt`
- **Description:** The foundation's theme repository is in-memory (ADR-013) and labelled temporary.
- **Expected behaviour:** Appearance preference survives process death and restarts.
- **Actual behaviour:** Resets to `ThemeMode.SYSTEM` on process death. No UI changes it yet, so no user-visible impact today.
- **Root cause:** DataStore not yet approved.
- **Recommended solution:** Add a `core.datastore` package with a DataStore-backed implementation; rebind in `DataModule`.
- **Resolution:** —
- **Verification status:** Behaviour covered by `InMemoryThemePreferenceRepositoryTest`
- **Date discovered:** 2026-12-14
- **Date resolved:** —

### AUD-010 — Instrumentation tests cannot run (no device or emulator)
- **Category:** Testing
- **Severity:** Medium
- **Status:** Blocked (environment)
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
- **Status:** Open
- **Affected file or module:** `app/.../widgets/feature/home/presentation/HomeScreen.kt`, `app/src/main/res/mipmap-*`, `drawable/ic_launcher_*`
- **Description:** Home shows only "Glassy Widgets / Architecture foundation ready." (technical smoke test). Launcher icon is the Android Studio default.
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

### AUD-015 — Package boundaries are not compiler-enforced
- **Category:** Architecture
- **Severity:** Low
- **Status:** Open (accepted by ADR-015)
- **Affected file or module:** `app/src/main/kotlin/com/glassy/widgets/**`
- **Description:** With a single Gradle module, layer rules (no Android in `core.model`/`core.common`/`domain`/`widget.engine`, no feature→feature, no domain→data) are conventions only.
- **Expected behaviour:** Violations are caught before merge.
- **Actual behaviour:** No automated check; currently no violations (imports inspected 2026-12-15).
- **Root cause:** User decision to use one module with packages (ADR-015).
- **Recommended solution:** Run the import check in `docs/PROJECT_STRUCTURE.md` §4 during review; add an architecture test (e.g. Konsist) if the codebase grows, or extract packages into modules.
- **Resolution:** —
- **Verification status:** Manual inspection only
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
| Permissions | — | None declared |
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
| RISK-008 | Media session compatibility | Needs notification-listener access; varies by player | Pending investigation |
| RISK-009 | Weather API reliability | Provider, cost, limits, licensing, offline fallback, location handling undecided | Pending investigation |
| RISK-010 | Advanced widget layout limitations | Responsive layouts/rounded corners API 31+; complex Fusion layouts may exceed RemoteViews limits | Pending investigation |

---

## 8. Resolved Issues

| ID | Title | Severity | Resolution | Verification result | Date resolved |
|---|---|---|---|---|---|
| AUD-001 | Git repository not initialized | Medium | `git init -b main`; baseline commit `b335494`; `.gitignore` extended (build/, .kotlin/, keystores, secrets); `.gitattributes` added | `git log` shows baseline; `git ls-files` contains no `local.properties` or `.gradle` | 2026-12-14 |
| AUD-002 | Template package name / applicationId | High | Namespace & applicationId `com.glassy.widgets` (ADR-004); template package directories removed | `aapt2 dump badging`: `package: name='com.glassy.widgets'` | 2026-12-14 |
| AUD-003 | App name and theme identifiers off-brand | Low | Label "Glassy Widgets"; XML theme `Theme.Glassy`; Compose `GlassyTheme`; root project `GlassyWidgets` | `aapt2`: `application-label:'Glassy Widgets'`; build succeeds | 2026-12-14 |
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
