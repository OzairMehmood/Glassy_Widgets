# Glassy — Widgets & Themes

*Your screen. Your style.*

A premium Android personalisation app for liquid-glass home screen widgets, wallpapers, themes, and matching icon packs.

> **Status (2026-12-15):** Phase 01 — architecture foundation complete and verified (single `:app` module, layered packages). The only screen is a temporary technical smoke-test screen; the app has not yet been run on a device or emulator. **No product features are implemented yet.**

## Prerequisites

- **JDK 25** (`JAVA_HOME`), or let Gradle provision it (Foojay toolchain resolver).
- **Android SDK** with Platform **37.1** (Android 17) and Build-Tools 37.0.0.
- `local.properties` in the project root containing `sdk.dir=<path to your Android SDK>` (Android Studio creates it; never commit it).
- Optional: Android Studio with AGP 9.5 support; an emulator or device for instrumentation tests.

## Setup

```bat
git clone <repository-url>
cd <project-folder>
gradlew.bat --version
```

Open the folder in Android Studio, or build from the command line.

## Build (Windows)

```bat
gradlew.bat :app:assembleDebug        :: debug APK → app\build\outputs\apk\debug\
gradlew.bat :app:assembleRelease      :: unsigned R8 release APK (no signing configured)
```

## Test and Lint (Windows)

```bat
gradlew.bat :app:testDebugUnitTest
gradlew.bat :app:lintDebug
gradlew.bat connectedDebugAndroidTest   :: requires a running emulator or connected device
```

On macOS/Linux use `./gradlew` with the same tasks.

## Project Structure

One Gradle module (`:app`). All code lives under the package `com.glassy.widgets`, organised by layer:

| Package | Purpose |
|---|---|
| `com.glassy.widgets` (root), `.di`, `.ui` | Application, single Activity, app-level ViewModel, Navigation 3 host, app-wide DI |
| `.core.common` | Dispatcher qualifiers, typed errors |
| `.core.model` | Shared models: widget categories, sizes, glass materials, IDs, theme mode |
| `.core.designsystem` | Design tokens and Light / Dark / AMOLED themes |
| `.domain` | Repository contracts and business rules |
| `.data` | Repository implementations and DI bindings |
| `.feature.home` | Home feature (currently a smoke-test screen) |
| `.widget.engine` | Widget template / configuration contracts and validation |

In Android Studio, open the **Android** project view and expand `app › kotlin+java › com.glassy.widgets`.

## Documentation

| Document | Contents |
|---|---|
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Layers, package rules, MVVM/UDF, DI, widget subsystem, security, testing |
| [docs/PROJECT_STRUCTURE.md](docs/PROJECT_STRUCTURE.md) | Directory tree, package rules, conventions, how to add features and templates |
| [docs/TECH_STACK.md](docs/TECH_STACK.md) | Exact versions and compatibility reasoning |
| [docs/DECISIONS.md](docs/DECISIONS.md) | Architecture decision records |
| [CLAUDE.md](CLAUDE.md) | Project rules for development sessions |
| [memory.md](ai%20doc/memory.md) · [audit.md](ai%20doc/audit.md) | Project knowledge base · issue and risk register |
| [session log.md](session%20log.md) · [session starter.md](session%20starter.md) | Session history · startup and handoff guide |
