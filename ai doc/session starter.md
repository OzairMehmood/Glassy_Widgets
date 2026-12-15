# session starter.md — Session Startup and Handoff Guide

> Reusable guide for starting and ending every Claude Code session on **Glassy — Widgets & Themes**. The Active Session Handoff (§4) is updated at the end of each session; everything else changes only if the procedure changes.

**Last updated:** 2026-12-15, end of SESSION-003 (docs moved to `ai doc/`)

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
7. Inspect the project directory (`app/src/main/kotlin/com/glassy/widgets/`).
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
Project:              Glassy — Widgets & Themes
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
| Package root | `com.glassy.widgets` (= namespace = applicationId, permanent) |
| Source root | `app/src/main/kotlin/com/glassy/widgets/` |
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
grep -rn "^import android\|^import androidx\|^import dagger" app/src/main/kotlin/com/glassy/widgets/{core/model,core/common,domain,widget/engine}
grep -rn "^import com.glassy.widgets.data" app/src/main/kotlin/com/glassy/widgets/{domain,core}
grep -rn "^import com.glassy.widgets.feature" app/src/main/kotlin/com/glassy/widgets/{core,domain,data,widget}
```

**Android Studio:** after structural or Gradle changes, use *File → Sync Project with Gradle Files*; if errors persist, *File → Invalidate Caches → Invalidate and Restart*. Use the **Android** project view.

---

## 4. Active Session Handoff

**Last updated:** 2026-12-15, end of SESSION-003 (docs moved to `ai doc/`)

| Field | Value |
|---|---|
| Current phase | Phase 01 complete — architecture foundation |
| Last completed session | SESSION-002 — Phase 01 Android foundation (Completed; on-device verification blocked) |
| Current task | None in progress. Awaiting the user's next instruction. |
| Implementation status | Single Gradle module `:app`; layers as packages under `com.glassy.widgets`. Clean debug + unsigned R8 release builds succeed; 16/16 unit tests pass; lint 0 errors (8 version advisories, accepted); no compiler warnings. Only screen is a temporary smoke test. **App never run on a device or emulator.** No product features. |
| Git | Branch `main`, only commit is baseline `b335494`; **all Phase 01 work is uncommitted** (awaiting the user's authorization) |
| Documentation | All docs consistent with the single-module structure (consistency pass 2026-12-15) |

**Pending tasks**
1. Commit the Phase 01 foundation — ask the user first.
2. User to sync Android Studio (*File → Sync Project with Gradle Files*) — the IDE showed errors before syncing the new structure.
3. Create an emulator (installed API 36 Play Store x86_64 image) or connect a device; run `gradlew.bat connectedDebugAndroidTest`; launch debug and release builds (AUD-010, AUD-014).
4. User to choose Phase 02:
   - Widget feasibility spike — glass-style Glance widget with pre-rendered background on real launchers (RISK-001/002/004). **Recommended first.**
   - App shell — 5-tab navigation, `core.ui`, DataStore-backed preferences (AUD-009).
   - Product requirements / MVP scope document.

**Blockers / pending decisions** (see `memory.md` §15)
- No device/emulator available (AUD-010).
- Backend, weather provider, monetization model, MVP scope.
- Design-system approval (tokens provisional, AUD-011); fonts; launcher icon (AUD-012).
- Kotlin upgrade timing (kept at 2.2.10 by decision; AUD-008).

**Open audit items:** AUD-007, AUD-008, AUD-009, AUD-010, AUD-011, AUD-012, AUD-014, AUD-015; RISK-001 – RISK-010.

**Relevant files**
- `CLAUDE.md` §5a — approved architecture rules (single module, package boundaries)
- `docs/ARCHITECTURE.md`, `docs/PROJECT_STRUCTURE.md`, `docs/TECH_STACK.md`, `docs/DECISIONS.md`
- `app/build.gradle.kts`, `gradle/libs.versions.toml`
- `app/src/main/kotlin/com/glassy/widgets/ui/GlassyApp.kt` — where new destinations are registered

**Recommended next action:** Ask the user to authorize the Phase 01 commit, then help set up an emulator and run the app before starting Phase 02. Do not start Phase 02 until the user chooses it.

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
