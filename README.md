# Glassy Widgets: Widget & Icons

*Your screen. Your style.*

A premium Android personalisation app for liquid-glass home screen widgets, wallpapers, themes, and matching icon packs.

> **Status (2026-12-16):** the planned screens, 110 built-in widget templates, AdMob ads and Firebase are implemented. Debug build, unit tests and lint pass. Device testing is partial and the app is not release-ready (see [audit.md](ai%20doc/audit.md)).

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

## Ads and Firebase

`app/google-services.json` is not in the repository: add your own to enable Firebase. Without it the app builds and shows Google test ads. Put the real AdMob app ID in `gradle.properties` as `ADMOB_APP_ID`; [docs/ads_config.json](docs/ads_config.json) is the value of the Remote Config parameter `ads_config_json`.

## Test and Lint (Windows)

```bat
gradlew.bat :app:testDebugUnitTest
gradlew.bat :app:lintDebug
gradlew.bat connectedDebugAndroidTest   :: requires a running emulator or connected device
```

On macOS/Linux use `./gradlew` with the same tasks.

## Project Structure

One Gradle module (`:app`). All code lives under the package `com.lumina.glasswidgets.app`, organised by layer:

| Package | Purpose |
|---|---|
| `com.lumina.glasswidgets.app` (root), `.di`, `.ui` | Application, single Activity, app-level ViewModel, Navigation 3 host, app-wide DI |
| `.core.common` | Dispatcher qualifiers, typed errors |
| `.core.model` | Shared models: widget categories, sizes, glass materials, IDs, theme mode |
| `.core.designsystem` | Design tokens and Light / Dark / AMOLED themes |
| `.domain` | Repository contracts and business rules |
| `.data` | Repository implementations and DI bindings |
| `.core.ads` | AdMob and Remote Config ad switches |
| `.feature.*` | Screens: splash, onboarding, home, explore, categories, create, saved, mystudio, settings |
| `.widget.*` | Widget engine, renderer, provider, configuration and scheduling |

In Android Studio, open the **Android** project view and expand `app › kotlin+java › com.lumina.glasswidgets.app`.

## Documentation

| Document | Contents |
|---|---|
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Layers, package rules, MVVM/UDF, DI, widget subsystem, security, testing |
| [docs/PROJECT_STRUCTURE.md](docs/PROJECT_STRUCTURE.md) | Directory tree, package rules, conventions, how to add features and templates |
| [docs/TECH_STACK.md](docs/TECH_STACK.md) | Exact versions and compatibility reasoning |
| [docs/DECISIONS.md](docs/DECISIONS.md) | Architecture decision records |
| [CLAUDE.md](CLAUDE.md) | Project rules for development sessions |
| [memory.md](ai%20doc/memory.md) · [audit.md](ai%20doc/audit.md) | Project knowledge base · issue and risk register |
| [session log.md](ai%20doc/session%20log.md) · [session starter.md](ai%20doc/session%20starter.md) | Session history · startup and handoff guide |
