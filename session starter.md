# session starter.md — Session Startup and Handoff Guide

> Reusable guide for starting and ending every Claude Code session on **Glassy — Widgets & Themes**. The Active Session Handoff section is updated at the end of each session; everything else changes only if the procedure changes.

---

## 1. Session Startup Instructions

Whenever a new Claude Code session begins:

1. Read `CLAUDE.md`.
2. Read `session starter.md`.
3. Read `memory.md`.
4. Read the latest relevant entries in `session log.md` (at minimum the most recent entry).
5. Read `audit.md`.
6. Inspect the project directory.
7. Check Git status if Git exists (currently not initialized — `audit.md` AUD-001).
8. Identify the current project phase.
9. Identify completed work.
10. Identify pending work and blockers.
11. Understand the user's current request.
12. Continue from the actual project state, not from assumptions.

---

## 2. Startup Response Format

At the beginning of each session, reply concisely with:

```
Project:            Glassy — Widgets & Themes
Current phase:      <from memory.md>
Last completed task:<from latest session log entry>
Implementation:     <what actually exists / is tested>
Pending tasks:      <top 3–5>
Known blockers:     <pending decisions or open High/Critical issues>
Proposed next action: <one recommended step>
```

---

## 3. Active Session Handoff

**Last updated:** 2026-12-14, end of SESSION-001

| Field | Value |
|---|---|
| Current phase | Documentation and planning |
| Last completed session | SESSION-001 — Documentation and persistent memory initialization (Completed) |
| Current task | None in progress. Awaiting the user's next instruction. |
| Implementation status | Unmodified Android Studio Compose template present (never built). No product features. Git not initialized. |

**Pending tasks**
- Product requirements document and MVP scope.
- Screen specifications.
- Feasibility research: glass rendering and wallpaper blur in real widgets (RISK-001, RISK-002).
- Architecture plan and implementation roadmap.
- Optional, with authorization: `git init` (AUD-001); verify template build (AUD-006).

**Blockers / pending decisions** (see `memory.md` §15)
- Final package name / applicationId — High priority, permanent once published (AUD-002).
- Minimum SDK, technology stack, architecture pattern.
- Backend, weather provider, monetization model.
- MVP scope; branding and design-system approval.

**Relevant files**
- `memory.md` — scope, design system, decisions, pending decisions
- `audit.md` — AUD-001 – AUD-007, RISK-001 – RISK-010
- `app/build.gradle.kts`, `gradle/libs.versions.toml` — current template configuration

**Recommended next action:** Begin product requirements and MVP scoping, starting with feasibility research on liquid glass rendering in Android home screen widgets, and ask the user to decide the final package name.

---

## 4. Before Coding Checklist

- [ ] Understand the requested feature and its acceptance criteria.
- [ ] Inspect relevant existing files.
- [ ] Confirm applicable project requirements in `memory.md`.
- [ ] Check the decision register for approved/pending decisions.
- [ ] Identify dependencies (libraries, permissions, APIs).
- [ ] Check architectural and design consistency (design tokens, components).
- [ ] Check `audit.md` for related issues or feasibility risks.
- [ ] Identify potential risks.
- [ ] Present a plan for substantial changes and obtain approval.
- [ ] Avoid unrelated modifications.

---

## 5. End of Session Checklist

- [ ] Review completed work.
- [ ] Run applicable verification checks (build, tests, lint).
- [ ] Record actual test results — including failures and checks not performed.
- [ ] Update `memory.md` where needed.
- [ ] Update `audit.md` where needed.
- [ ] Append a new entry to `session log.md`.
- [ ] Update the Active Session Handoff above.
- [ ] Report remaining tasks and blockers to the user.
- [ ] Do not automatically commit or push without authorization.

---

## 6. Session Continuity Rules

- Treat project files as the source of truth for persistent project context.
- Do not assume previous conversation context is available.
- Distinguish proposed, approved, implemented, and tested functionality.
- Never mark incomplete work as complete.
- If documentation conflicts with source code, investigate and report the discrepancy before acting.
- Follow the user's latest explicit instructions; if they conflict with documented rules, point out the conflict and confirm.
