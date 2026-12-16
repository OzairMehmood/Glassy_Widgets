# session starter.md — Session Startup and Handoff Guide

> Reusable guide for starting and ending every Claude Code session on **Glassy Widgets: Widget & Icons**. The Active Session Handoff (§4) is updated at the end of each session; everything else changes only if the procedure changes.

**Last updated:** 2026-12-16 (handoff in §4)

---

## 1. Session Startup Instructions

Whenever a new Claude Code session begins:

1. Read `CLAUDE.md` — especially §5 Development Rules and §5a Architecture Rules.
2. Read `session starter.md` (this file), including the Active Session Handoff (§4).
3. Read `memory.md`.
4. Read the latest relevant entries in `session log.md` (at minimum the most recent entry and its addenda).
5. Read `audit.md`.
6. Read the `docs/` file relevant to the task:
   - Architecture / layering → `docs/ARCHITECTURE.md`
   - Where code goes, naming, adding a feature or widget template → `docs/PROJECT_STRUCTURE.md`
   - Adding or changing a dependency → `docs/TECH_STACK.md` (Kotlin 2.2.10 constraint)
   - Any decision change → `docs/DECISIONS.md`
7. Inspect the project directory (`app/src/main/kotlin/com/lumina/glasswidgets/app/`).
8. Check Git: `git status` and `git log --oneline -5` (branch `main`).
9. Identify the current project phase.
10. Identify completed work.
11. Identify pending work and blockers.
12. Understand the user's current request.
13. Continue from the actual project state, not from assumptions. If docs and code disagree, report it before acting.

---

## 2. Startup Response Format

At the beginning of each session, reply concisely with:

```
Project:              Glassy Widgets: Widget & Icons
Current phase:        <from memory.md §1 / §16>
Last completed task:  <from latest session log entry>
Implementation:       <what actually exists / is tested>
Git:                  <branch, last commit, uncommitted changes yes/no>
Pending tasks:        <top 3–5>
Known blockers:       <pending decisions, open Medium+ issues, environment limits>
Proposed next action: <one recommended step>
```

---

## 3. Quick Reference

| Item | Value |
|---|---|
| Project root | `D:\Muhammad_Faizyaab\Glassy_Widgets\Code` |
| Gradle structure | **Single module `:app`** (ADR-015) |
| Package root | `com.lumina.glasswidgets.app` (= namespace = applicationId, permanent) |
| Source root | `app/src/main/kotlin/com/lumina/glasswidgets/app/` |
| Tests | `app/src/test/kotlin/...` (unit), `app/src/androidTest/kotlin/...` (instrumented) — mirror main packages |
| SDK | minSdk 26 · targetSdk 37 · compileSdk 37.1 |
| Toolchain | Gradle 9.6.0 · AGP 9.5.3 · Kotlin 2.2.10 · KSP 2.3.15 · Hilt 2.59.2 · Compose BOM 2026.12.00 · Navigation 3 1.2.2 |
| JDK | 25 (`JAVA_HOME`) |
| Versions | only in `gradle/libs.versions.toml` |
| Build config | only in `app/build.gradle.kts` |

**Where code goes**

| Package | Put here |
|---|---|
| root, `di`, `ui` | Application, MainActivity, app-level ViewModel, navigation host, app-wide Hilt modules |
| `core.common` | Dispatchers, typed errors, small shared utilities (no Android) |
| `core.model` | Shared models, enums, IDs (no Android) |
| `core.designsystem` | Tokens, theme, shared visual foundations |
| `core.ads` | AdMob, Remote Config ad switches, rewarded unlock gate (ADR-019) |
| `domain` | Repository interfaces, business rules, justified use cases (no Android) |
| `data` | Repository implementations, mapping, caching, Hilt bindings |
| `feature.<name>` | `navigation/` + `presentation/` (Route, Screen, ViewModel, UiState, UiAction) |
| `widget.engine` | Widget template/configuration contracts and validation (no Android, no ViewModels) |

**Verification commands (Windows)**

```bat
gradlew.bat :app:assembleDebug
gradlew.bat :app:testDebugUnitTest
gradlew.bat :app:lintDebug
gradlew.bat :app:assembleRelease
gradlew.bat connectedDebugAndroidTest   :: only with an emulator/device
```

**Package boundary check** (must print nothing; see `docs/PROJECT_STRUCTURE.md` §4):

```bash
grep -rn "^import android\|^import androidx\|^import dagger" app/src/main/kotlin/com/lumina/glasswidgets/app/{core/model,core/common,domain,widget/engine}
grep -rn "^import com.lumina.glasswidgets.app.data" app/src/main/kotlin/com/lumina/glasswidgets/app/{domain,core}
grep -rn "^import com.lumina.glasswidgets.app.feature" app/src/main/kotlin/com/lumina/glasswidgets/app/{core,domain,data,widget}
```

**Android Studio:** after structural or Gradle changes, use *File → Sync Project with Gradle Files*; if errors persist, *File → Invalidate Caches → Invalidate and Restart*. Use the **Android** project view.

---

## 4. Active Session Handoff

**Last updated:** 2026-12-16. Earlier handoffs are in `session log.md`.

| Field | Value |
|---|---|
| Current phase | All 33 planned screens built; ads and Firebase added; device testing and release preparation |
| Last completed work | Rewarded unlock fixed, `AD` tag on premium materials, banner above bottom nav removed, new app name in all text (see the last log entries) |
| Verification | 2026-12-16: `assembleDebug`, unit tests (314, 0 failures), `lintDebug` (0 errors, 57 warnings), `compileDebugAndroidTestKotlin` pass; package boundary greps clean |
| Device checks | Partial, on a temporary API 36 emulator. The user also tests on their own phone |
| Git | Branch `main`, remote `origin` (GitHub, public) |

**Pending tasks**
1. User: test the latest build on the phone; send logcat for any crash (crashes reported in SESSION-026 without a trace are still open).
2. User: decide whether `app/google-services.json` goes into the public repository (AUD-020); it is not committed.
3. Before release: real AdMob app ID and unit IDs, UMP consent form, published privacy policy, Play declarations.
4. Before release: resolve Open-Meteo's non-commercial terms (RISK-019), dependency licence audit, release signing, launcher icon.
5. Not yet seen on screen: `AD` tags on Start design and Glass Studio, the new splash title, the offline "ad not available" message.

**Working rules learned**
- Reply to the user in Roman Urdu.
- Ask before installing on, or running commands against, the user's phone.
- `adb logcat` hangs with `-d` while a wireless phone is attached: pass `-s <serial>`.
- If `:app:kspDebugKotlin` reports "snapshots differs", delete `app/build/kspCaches`.

**Relevant files**
- `CLAUDE.md` §5a (architecture rules), `docs/DECISIONS.md` (ADR-019 ads)
- `app/src/main/kotlin/com/lumina/glasswidgets/app/core/ads/`
- `docs/ads_config.json` (value of the Firebase `ads_config_json` parameter)
- `app/src/main/kotlin/com/lumina/glasswidgets/app/ui/GlassyApp.kt` (destinations)

---

## 5. Before Coding Checklist

- [ ] Understand the requested feature and its acceptance criteria.
- [ ] Confirm the feature is requested/approved (`memory.md` §11) — never build unrequested features.
- [ ] Inspect the relevant existing files.
- [ ] Check `docs/DECISIONS.md` for approved and pending decisions.
- [ ] Decide which package the code belongs in (§3 "Where code goes").
- [ ] Identify dependencies (libraries, permissions, APIs). New libraries need approval and a Kotlin 2.2 compatibility check (`docs/TECH_STACK.md`).
- [ ] Check design consistency: use `core.designsystem` tokens, no hardcoded colours/sizes/strings.
- [ ] Check `audit.md` for related issues or feasibility risks.
- [ ] Identify risks; present a plan for substantial changes and obtain approval.
- [ ] Avoid unrelated modifications.

---

## 6. End of Session Checklist

- [ ] Review completed work.
- [ ] Run the verification commands (§3): build, unit tests, lint; instrumented tests if a device is available.
- [ ] Run the package boundary check (§3).
- [ ] Record actual results — including failures and checks not performed.
- [ ] Update `memory.md` where needed.
- [ ] Update `audit.md` where needed.
- [ ] Update `docs/` if architecture, structure, versions, or decisions changed.
- [ ] Append a new entry to `session log.md` (append-only; corrections as dated addenda).
- [ ] Update the Active Session Handoff (§4) and the "Last updated" lines.
- [ ] Report remaining tasks and blockers to the user.
- [ ] Do not commit or push without authorization.

---

## 7. Session Continuity Rules

- Treat project files as the source of truth for persistent project context.
- Do not assume previous conversation context is available.
- Distinguish proposed, approved, implemented, and tested functionality.
- Never mark incomplete work as complete; never claim the app runs on a device until it has.
- If documentation conflicts with source code, investigate and report the discrepancy before acting.
- Follow the user's latest explicit instructions; if they conflict with documented rules, point out the conflict and confirm.
