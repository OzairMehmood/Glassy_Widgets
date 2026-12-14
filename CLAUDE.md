# CLAUDE.md — Master Project Instructions

> This is the master instruction file for **Glassy — Widgets & Themes**. Every Claude Code session must read this file first. It holds permanent rules only; changing project state lives in `memory.md`, `audit.md`, `session log.md`, and `session starter.md`.

---

## 1. Project Identity

| Field | Value |
|---|---|
| Project name | Glassy — Widgets & Themes |
| Tagline | Your screen. Your style. |
| Platform | Android-first |
| Product category | Personalization and home screen widgets |
| Project status | Initial planning and documentation |
| Project root | `D:\Muhammad_Faizyaab\Glassy_Widgets\Code` |

**Note on existing code:** The project root already contains an unmodified Android Studio "Empty Activity (Compose)" template generated on 2026-12-14. It is a starting skeleton, not an implemented product. See `audit.md` (Current Project Assessment) and `memory.md` (Current Development State) for details.

---

## 2. Product Vision

Build a premium, visually exceptional, functional, and highly customizable Android personalization application focused on:

- Liquid glass home screen widgets
- Wallpapers
- Matching icon packs and themes
- Intelligent, assisted customization

**Primary competitor reference:** https://play.google.com/store/apps/details?id=com.glassywidgets.app

Glassy must have its **own original branding, design system, architecture, and implementation**. Competitor products may be studied for market positioning and feature expectations only. Never copy proprietary assets, artwork, icons, text, layouts, or source code from any competitor.

---

## 3. Project Documentation Map

| File | Purpose | Update frequency |
|---|---|---|
| `CLAUDE.md` | Permanent rules, protocols, and definition of done | Only when permanent rules change |
| `session starter.md` | Startup procedure, startup response format, active handoff | When the procedure or handoff changes |
| `memory.md` | Persistent knowledge base: scope, decisions, design system, state | When permanent knowledge or decisions change |
| `session log.md` | Append-only history of every session | Every meaningful session (append only) |
| `audit.md` | Living issue register, feasibility risks, audit tasks | When issues are found, resolved, or reclassified |

Project files are the source of truth. Never rely on previous conversation history.

---

## 4. Mandatory Session Startup Protocol

At the beginning of every development session:

1. Read `CLAUDE.md`.
2. Read `session starter.md`.
3. Read `memory.md`.
4. Read the latest relevant entries in `session log.md`.
5. Read `audit.md`.
6. Inspect the current project structure and Git status (Git is not yet initialized — see `audit.md` AUD-001).
7. Understand the current implementation before modifying anything.
8. Identify the current task and relevant dependencies.
9. Present a concise implementation plan for substantial changes and wait for approval where required.

Use the startup response format defined in `session starter.md`.

---

## 5. Development Rules

- Never implement features that have not been requested or approved.
- Never invent completed features or successful test results.
- Never make unnecessary changes to unrelated files.
- Never silently change approved architecture or design decisions (see the decision register in `memory.md`).
- Never overwrite existing working functionality without understanding it.
- Avoid duplicate code and unnecessary dependencies.
- Follow modular, maintainable, scalable architecture.
- Use reusable components and centralized design tokens — no scattered hardcoded colours, sizes, or strings.
- Handle loading, empty, success, error, offline, and permission-denied states for every user-facing flow.
- Do not hardcode secrets, API keys, or credentials. Never commit `local.properties` or any secrets file.
- Respect Android platform restrictions (widget rendering, background execution, permissions, battery optimization).
- Verify technical feasibility before promising functionality; log uncertain capabilities in `audit.md` under Technical Feasibility Risks.
- Ask for approval before destructive operations or major architectural changes.
- Do not use placeholder implementations as completed production features. Placeholders must be clearly labelled and tracked.
- Do not claim a feature works unless it has been appropriately verified (build, test, or on-device check), and record how it was verified.
- Do not initialize Git, commit, or push without explicit user authorization.
- Do not add dependencies, change SDK levels, or change the application ID without approval.

---

## 6. UI/UX Rules

- Maintain a consistent premium liquid glass design language.
- Prioritize readability, accessibility, usability, and performance over decoration.
- Avoid excessive visual effects and unnecessary clutter; glass effects must never compromise text contrast.
- Maintain consistent typography, spacing, colours, icons, and component styles via centralized tokens.
- Support responsive layouts and different Android screen sizes, densities, and font scales.
- Respect minimum touch targets (48dp) and WCAG contrast guidance.
- Reuse existing components instead of creating inconsistent alternatives.
- Do not change approved screen designs without authorization.
- The design system in `memory.md` is **proposed** until formally approved; do not treat it as final.

---

## 7. Documentation Maintenance Rules

After every meaningful development task:

- Update `memory.md` when permanent project knowledge or decisions change.
- Update `audit.md` when issues are discovered, resolved, or reclassified.
- Append a new entry to `session log.md` (never edit or delete past entries except to correct factual errors, noting the correction).
- Update `session starter.md` only when the startup procedure or active handoff needs revision.
- Update `CLAUDE.md` only when permanent project rules change.
- Never fabricate documentation updates.
- Never remove useful historical session records.

Status vocabulary must stay consistent across files: **Proposed → Approved → Not Started → In Progress → Implemented → Tested**, plus **Blocked**.

---

## 8. Definition of Done

A task is complete only when:

- Requested functionality is implemented.
- Relevant code has been reviewed.
- Applicable tests or checks have been executed, and results recorded truthfully.
- Errors and limitations have been documented.
- Existing functionality has not knowingly been broken.
- Relevant documentation has been updated.
- Remaining work is clearly identified.

If any item cannot be satisfied, the task is reported as incomplete with the reason.
