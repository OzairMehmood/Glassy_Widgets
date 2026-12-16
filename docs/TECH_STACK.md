# Glassy — Technology Stack

> Configured and verified on 2026-12-14/15 (SESSION-002). Versions are defined only in `gradle/libs.versions.toml`; SDK levels and build settings in `app/build.gradle.kts` (single module, ADR-015).

## 1. Selected Technologies and Exact Versions

### Build toolchain

| Component | Version | Notes |
|---|---|---|
| Gradle Wrapper | 9.6.0 | Kotlin DSL, version catalog, configuration cache, build cache; single `:app` module |
| Gradle daemon JVM | Java 25 (`gradle/gradle-daemon-jvm.properties`) | Matched by the installed JDK 25.0.4.1 |
| Android Gradle Plugin | 9.5.3 | Latest stable on Google Maven (2026-11-25); **built-in Kotlin** |
| Kotlin | 2.2.10 | AGP 9.5.3's bundled default — kept per user decision (ADR-007) |
| Compose Compiler plugin | 2.2.10 | Must equal the Kotlin version |
| Kotlin Serialization plugin | 2.2.10 | Must equal the Kotlin version |
| KSP | 2.3.15 | KSP2 (versioned independently of Kotlin); supports AGP 9 built-in Kotlin |
| JVM bytecode target | 17 | Java and Kotlin |

### SDK levels

| Setting | Value |
|---|---|
| `compileSdk` | **37.1** (`compileSdk = 37`, `compileSdkMinor = 1`) |
| `targetSdk` | 37 |
| `minSdk` | 26 |

### Libraries

| Library | Version | Used by |
|---|---|---|
| Compose BOM | 2026.12.00 (UI 1.13.1, Material 3 1.5.0) | `core.designsystem`, `feature`, app |
| AndroidX Core KTX | 1.19.1 | app |
| AndroidX Activity Compose | 1.13.0 | app |
| AndroidX Core SplashScreen | 1.2.0 | app (launch theme, `installSplashScreen`) |
| AndroidX DataStore Preferences | 1.3.0 | `data` (onboarding flag; approved SESSION-005) |
| AndroidX Lifecycle (runtime-compose, viewmodel) | 2.11.1 | app |
| Navigation 3 (runtime, ui) | 1.2.2 | `ui`, `feature` |
| Hilt (android, compiler) | 2.59.2 | app, `data`, `di` |
| javax.inject | 1 (transitive via Dagger) | `core.common` qualifier |
| kotlinx-coroutines (core, test) | 1.10.2 | `domain`, `data`, app |
| kotlinx-serialization-core | 1.9.0 | `feature` NavKeys |
| JUnit | 4.13.2 | all unit tests |
| AndroidX Test ext JUnit | 1.3.0 | instrumentation tests |

## 2. Compatibility Reasoning

1. **Kotlin 2.2.10 constrains libraries.** A Kotlin 2.2 compiler reads library metadata only up to Kotlin 2.3. Each library's required `kotlin-stdlib` was checked in its published Gradle module metadata:
   - Hilt 2.60.1 / 2.61 require stdlib 2.3.21 → **Hilt 2.59.2** (stdlib 2.2.20; first line with AGP 9 support is 2.59).
   - kotlinx-serialization 1.10+ require 2.3–2.4 → **1.9.0** (the release paired with Kotlin 2.2).
   - kotlinx-coroutines 1.11.0 requires 2.2.20 (acceptable) but **1.10.2** (2.1.0) was chosen as the conservative pairing.
   - Compose BOM 2026.12.00, Navigation 3 1.2.2, Lifecycle 2.11.1, Activity 1.13.0, Core 1.19.1 require ≤ 2.2.20 → compatible.
   - Resolved runtime stdlib: **2.2.20** (verified with `:app:dependencies`).
2. **KSP.** `2.2.10-2.0.2` failed: *"Using kotlin.sourceSets DSL to add Kotlin sources is not allowed with built-in Kotlin."* Rather than suppressing the check (`android.disallowKotlinSourceSets=false`), KSP was upgraded to **2.3.15**, which builds successfully with Kotlin 2.2.10 and Hilt.
3. **compileSdk 37.1.** Compose Foundation/Animation 1.13.1 AAR metadata requires compiling against 37.1+. Platform `android-37.1` is installed and stable; `targetSdk` stays 37.
4. **targetSdk 37.** Google Play requires new apps and updates to target API 36+ from 2026-08-31 ([Play target API policy](https://support.google.com/googleplay/android-developer/answer/11926878)). 37 satisfies this.
5. **JDK.** Gradle 9.6.0 runs on JDK 25; AGP 9.5.3 and Kotlin 2.2.10 build successfully on it with JVM target 17.

## 3. Required Development Environment

| Requirement | Verified on this machine |
|---|---|
| Windows 10/11 (macOS/Linux also supported by the wrapper) | Windows 11 Pro |
| JDK 25 (`JAVA_HOME`) — or let Gradle provision it via the Foojay resolver | JDK 25.0.4.1 LTS |
| Android SDK with Platform **37.1** and Build-Tools 37.0.0 | Installed (`ANDROID_SDK_ROOT`) |
| `local.properties` with `sdk.dir` (machine-specific, never committed) | Present |
| Android Studio with AGP 9.5 support (optional) | Installed |
| Emulator or device for instrumentation tests | **Not available** (API 36 image installed, no AVD) |

## 4. Deferred Dependencies

Not installed. Each requires approval and its own compatibility check against Kotlin 2.2.10.

| Dependency | Purpose | Planned package |
|---|---|---|
| Room | Widget configurations, user creations | `core.database` |
| DataStore | Preferences (replaces in-memory theme repo) | `core.datastore` |
| Retrofit + OkHttp + Kotlin Serialization converter | Weather / backend APIs | `core.network` |
| Coil | Image loading (wallpapers, photos) | `core.ui` / features |
| WorkManager | Widget refresh scheduling | `widget.scheduler` |
| Jetpack Glance / RemoteViews | Home screen widget rendering | `widget.renderer` |
| Google Play Billing | Premium membership | `feature.premium` + `data` |
| Health Connect | Fitness widgets | `data` |
| Weather provider SDK/API | Weather widgets | `data` |
| Cloud backup provider (Firebase / Supabase) | Sync and backup | `data` |
| AI generation provider | AI-assisted creation | `data` |
| `androidx.hilt:hilt-lifecycle-viewmodel-compose` | `hiltViewModel()` in feature Routes | first feature ViewModel (verify Kotlin compatibility first) |
| Turbine | Flow assertions | when tests need multi-emission assertions |

## 5. Known Limitations

- **Kotlin 2.2.10** keeps 8 libraries/plugins behind their latest versions (lint `NewerVersionAvailable`; audit AUD-008). Upgrading Kotlin requires bumping the compose/serialization plugins together and re-checking Hilt, KSP, and serialization.
- No instrumentation tests have run (no device/emulator; AUD-010).
- The release build (R8) compiles but has not been launched on a device (AUD-014).
- Fonts: platform default fallback until licensed font assets are approved.

## SESSION-018 addition
- `org.jetbrains.kotlinx:kotlinx-serialization-json` 1.9.0 (same version ref as `-core`, Kotlin 2.2 compatible): parses weather responses via the JSON tree API.

## Ads and Firebase (2026-12-16)

play-services-ads 25.5.0, Firebase BoM 34.19.0, google-services 4.6.0, firebase-crashlytics-gradle 3.0.8.
play-services-ads 25.6.0 and BoM 35.x need a newer Kotlin than 2.2.10 (metadata 2.4).
