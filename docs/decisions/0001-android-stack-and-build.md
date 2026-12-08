Status: Accepted
Accepted-by: owner, 2026-12-07, relayed by ceo: "ADRs 0001 and 0002 accepted."
Amended: section 2 (version table: Coil 3.6.3) by ADR 0012 section 1; owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."

# 0001 Android client stack, model generation and build

Date: 2026-12-07
Spec: none yet (project bootstrap; the owner approved the plan "Android stack = the same decisions as the template project", 2026-12-07)
Related: ADR 0002 (Android test strategy)

## Context
Burger Demo is bootstrapped from a template project whose Android client stack was decided, verified with a real build on JDK 25 and accepted there in two ADRs: template ADR 0008 (Android client stack, model generation and build) and template ADR 0012 (Android build environment per machine), which superseded section 6 and the command prefix line of section 7 of template ADR 0008. The owner approved carrying the same Android decisions over to this project, with application id `com.burgerdemo.app`.

This ADR ports template ADRs 0008 + 0012 into one document for this repository. Only project-specific items change: the application id and namespace, the removal of template feature references, and the generation output for this project's contract, which at bootstrap contains only `GET /health`. Versions, SDK levels, the HTTP library, the generation approach and the build environment rules are unchanged.

Not ported here, and deferred to the first Android spec of this project:
- template ADR 0009 (server address per build type and cleartext HTTP for the local backend);
- template ADR 0010 (app architecture and navigation).
Until those ADRs exist, the Android client has no decided way to reach the backend from the emulator and no decided screen architecture.

The client contains no business logic; it renders what the API returns. The contract is OpenAPI 3.1.0 in `contracts/openapi.yaml`.

## Decision

### 1. Folder and relation to npm
- The Android project lives in `android/` at the repository root, as a standalone Gradle build with its own Gradle wrapper (`android/gradlew`, `android/gradlew.bat`, `android/gradle/wrapper/`). One application module `:app`.
- `android/` is **not** an npm workspace. Root `npm install`, `npm test` and `npm run build` do not build or test Android, so backend and web work never needs a JDK or the Android SDK. Android has its own commands (section 7).
- `android/.gitignore` ignores `.gradle/`, `build/`, `app/build/`, `local.properties`, `.idea/`, `.kotlin/` and `*.iml`. The wrapper jar `android/gradle/wrapper/gradle-wrapper.jar` is committed.
- Application id and namespace: `com.burgerdemo.app`.

### 2. Versions (as decided and verified in template ADR 0008)
| Component | Version | Notes |
|-----------|---------|-------|
| JDK (runs Gradle and compiles) | 25 (Android Studio `jbr` recommended) | taken from `JAVA_HOME` (section 6) |
| Gradle wrapper | 9.9.3 (`-bin`, `distributionSha256Sum=4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b`) | |
| Android Gradle Plugin `com.android.application` | 9.5.3 | built-in Kotlin support (no `org.jetbrains.kotlin.android` plugin applied in `:app`) |
| Kotlin Gradle plugin | 2.5.0 | declared `apply false` in the root build so it replaces AGP's default KGP 2.2.10 |
| Compose compiler plugin `org.jetbrains.kotlin.plugin.compose` | 2.5.0 | same version as Kotlin |
| Serialization plugin `org.jetbrains.kotlin.plugin.serialization` | 2.5.0 | same version as Kotlin |
| Java source/target compatibility | 17 | bytecode level; compiled by JDK 25 |
| `compileSdk` / `targetSdk` | 37 / 37 | `platforms/android-37.0` (Android 17) |
| `minSdk` | 26 (Android 8.0) | see section 4 |
| Compose BOM | 2026.09.00 (Compose UI/Foundation 1.12.1, Material 3 1.4.0) | newest BOM that compiles against `android-37.0` |
| `androidx.activity:activity-compose` | 1.13.0 | |
| `androidx.lifecycle:lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` | 2.11.1 | |
| `com.squareup.retrofit2:retrofit`, `converter-kotlinx-serialization` | 3.0.0 | HTTP interface |
| `com.squareup.okhttp3:okhttp` | 5.5.1 | HTTP transport |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.13.0 | JSON |
| OpenAPI Generator Gradle plugin `org.openapi.generator` | 7.28.0 | model and interface generation |
| Test: `junit:junit` | 4.13.2 | ADR 0002 |
| Test: `org.jetbrains.kotlinx:kotlinx-coroutines-test` | 1.11.0 | ADR 0002 |
| Test: `com.squareup.okhttp3:mockwebserver` | 5.5.1 | package `mockwebserver3`; ADR 0002 |
| Test: `org.robolectric:robolectric` | 4.18.1 | runs at `sdk=36`; ADR 0002 |
| Test: Compose `ui-test-junit4`, `ui-test-manifest` | from the Compose BOM | ADR 0002 |

Navigation libraries (template ADR 0010: Navigation 3 1.2.2, `lifecycle-viewmodel-navigation3` 2.11.1) are not adopted by this ADR; they are decided together with the deferred architecture ADR.

All versions are kept in `android/gradle/libs.versions.toml` (Gradle version catalog). Repositories: `google()`, `mavenCentral()`, and `gradlePluginPortal()` for plugins only; `RepositoriesMode.FAIL_ON_PROJECT_REPOS`.

### 3. HTTP and JSON
- Retrofit 3 over OkHttp 5, with kotlinx.serialization as the converter (`Json { ignoreUnknownKeys = true }`, one shared instance). Suspend functions returning `retrofit2.Response<T>`, so the app reads the HTTP status code directly without exceptions for non-2xx.
- One `ApiFactory.create(baseUrl)` builds the client; the app passes its base URL (how it is set per build type is decided in the deferred server-address ADR) and tests pass a MockWebServer URL.

### 4. Minimum Android version
`minSdk = 26` (Android 8.0). It is accepted by every chosen library (verified in the template spike), covers practically all devices in use, and is far below API 37.

### 5. Model generation from `contracts/openapi.yaml`
- The OpenAPI Generator Gradle plugin, generator `kotlin`, library `jvm-retrofit2`, runs as task `:app:openApiGenerate` with input `../contracts/openapi.yaml` (relative to `android/`), so the contract file in the repository is the only source.
- Options: `serializationLibrary=kotlinx_serialization`, `useCoroutines=true`, `dateLibrary=string`, `sourceFolder=src/main/kotlin`; packages `com.burgerdemo.app.api` (interface) and `com.burgerdemo.app.api.model` (models). Global properties limit output to models, APIs and the one supporting file the interface imports: `models=""`, `apis=""`, `supportingFiles=CollectionFormats.kt`, `modelDocs=false`, `apiDocs=false`, `modelTests=false`, `apiTests=false`.
- Expected output for the bootstrap contract (only `GET /health`): `DefaultApi` with `getHealth(): Response<Health>`, model `Health(status: Health.Status)` with enum value `ok`, and `infrastructure/CollectionFormats.kt`. A contract with a single operation and a single schema is valid input; no placeholder operations are added to the contract for Android. New operations and schemas appear in the generated code on the next build after the contract changes.
- Generated code is written to `android/app/build/generated/openapi` and is **not committed**. It is added to the variant sources with the AGP Variant API (`androidComponents.onVariants { it.sources.kotlin?.addStaticSourceDirectory(...) }`; AGP 9 rejects Provider-based `sourceSets` directories), and `preBuild` depends on `openApiGenerate`, so every build regenerates from the current contract.
- **Contract drift:** because generation runs on every build, the client never silently uses an older contract. A breaking contract change (renamed or removed field or operation) fails compilation. Additive server fields do not break parsing (`ignoreUnknownKeys = true`).

### 6. Build environment per machine (ported from template ADR 0012)
- Every machine that runs Android commands needs:
  - `JAVA_HOME`: a JDK 25. The JDK bundled with Android Studio (`<Android Studio>/jbr`) is recommended.
  - `ANDROID_HOME`: an Android SDK that contains at least `platforms/android-37.0` and `build-tools/36.0.0`, plus `platform-tools` and `emulator` for manual runs.
- The owner sets both on her machine. Agent shells get them from the git-ignored `.claude/settings.local.json`:
  ```json
  { "env": { "JAVA_HOME": "<path to JDK 25>", "ANDROID_HOME": "<path to Android SDK>" } }
  ```
  The shape above is the only part written in tracked documents.
- `android/local.properties` with `sdk.dir=<path to Android SDK>` is an optional per-machine fallback for Android Studio and plain Gradle runs. It is git-ignored and never committed.
- No machine-specific path appears in any tracked file (CLAUDE.md, agent files, ADRs, build files, scripts).
- If `JAVA_HOME` or `ANDROID_HOME` is unset in the agent shell, the agent stops and reports `BLOCKED`; it never guesses a path.
- `android/gradle/gradle-daemon-jvm.properties` is committed, generated with `android/gradlew -p android updateDaemonJvm`, pinning the Gradle daemon to Java 25, any vendor (`toolchainVersion=25`, no vendor line). It is changed only together with an ADR that changes the JDK version. On a machine without a matching JDK 25, Gradle may download one through the foojay URLs in that file (network required once).
- The emulator AVD name in the commands is an example; any AVD with API 37 or a compatible image may be used.
- The first build downloads the Gradle distribution and dependencies to `~/.gradle` (network required once).

### 7. Commands (run from the repository root, Git Bash, no export prefix)
| Purpose | Command |
|---------|---------|
| Gradle and JVM versions | `android/gradlew -p android --version` |
| Generate models and API interface | `android/gradlew -p android :app:openApiGenerate` |
| Build (debug APK) | `android/gradlew -p android :app:assembleDebug` |
| Unit and Compose tests (JVM) | `android/gradlew -p android :app:testDebugUnitTest` |
| Instrumented tests | none (ADR 0002) |
| Start emulator (manual) | `"$ANDROID_HOME/emulator/emulator" -avd Medium_Phone_API_37.0` |
| Install on running emulator | `android/gradlew -p android :app:installDebug` |
| Launch app | `"$ANDROID_HOME/platform-tools/adb" shell am start -n com.burgerdemo.app/.MainActivity` |

PowerShell equivalent: `android\gradlew.bat -p android <task>` with `$env:JAVA_HOME` and `$env:ANDROID_HOME` set.
These commands match Project Config > Commands in `CLAUDE.md`; this ADR does not change `CLAUDE.md`.

## Alternatives Considered
- **Port the template decisions unchanged except for project-specific names (chosen).** Pros: the stack was already verified on JDK 25 with a real build and tests; no new research; consistent with the owner-approved plan. Cons: inherits the template's pinned versions, including Compose BOM 2026.09.00 limited by SDK Platform 37.0.
- **Re-evaluate versions for this project (for example the latest Compose BOM 2026.12.00 with SDK Platform 37.1+).** Pros: newest libraries. Cons: needs a different installed SDK and a new verification build; the template already rejected it for the installed SDK. Not chosen.
- **Port template ADRs 0009 and 0010 now as well.** Pros: complete Android setup up front. Cons: server address, cleartext policy and screen architecture depend on what the first Android feature needs; deciding them without a spec is premature. Deferred to the first Android spec.
- **Keep two separate ADRs (stack, and build environment) as in the template.** Pros: mirrors the template history. Cons: in a new project there is nothing to supersede; one ADR is simpler to read. Not chosen.
- Template alternatives that remain rejected for the same reasons: committing generated models; hand-written models or interface; generating models only; OpenAPI Generator `jvm-ktor`; Moshi or Gson; making `android/` part of root `npm test` / `npm run build`; minSdk 21/24 or 30+; export prefixes or committed paths for `JAVA_HOME` / `ANDROID_HOME`; Gradle toolchain auto-download as the primary JDK source; pinning a JDK vendor.

## Consequences
- New top-level folder `android/` owned by android-dev; the cto keeps `contracts/openapi.yaml` as the single source and Android picks up contract changes on the next build.
- The Android skeleton can be built against a contract that contains only `/health`.
- Until the deferred server-address and architecture ADRs are Accepted, no Android card may call the local backend from the emulator or add screens beyond what an Accepted ADR allows.
- The owner must create `.claude/settings.local.json` with `JAVA_HOME` and `ANDROID_HOME` before any Android command runs.
- `android/gradle/gradle-daemon-jvm.properties` is a tracked file.
- Known non-fatal warnings (from the template verification): the OpenAPI Generator prints `OpenAPI 3.1 support is still in beta`; plugin 7.28.0 calls the deprecated `Configuration.setVisible`; Robolectric prints a JDK 25 "restricted method" warning (ADR 0002).
- The first build on a machine downloads the Gradle distribution, AGP, all dependencies and the Robolectric Android runtime (several hundred MB, cached in `~/.gradle` and `~/.m2`).

## Verification
Not yet run in this repository. The versions and generation settings were verified in the template project (template ADR 0008 Verification, JDK 25, `openApiGenerate`, `assembleDebug` and `testDebugUnitTest` all `BUILD SUCCESSFUL`). For this repository, the owner's machine is verified once the Android skeleton exists:
1. `android/gradlew -p android --version` shows `Launcher JVM: 25...` and a Java 25 Daemon JVM.
2. `android/gradlew -p android :app:openApiGenerate` generates `DefaultApi.kt` and `model/Health.kt` under `com/burgerdemo/app/api`.
3. `android/gradlew -p android :app:testDebugUnitTest` ends with `BUILD SUCCESSFUL`.
The real output is recorded in the pull request that introduces the Android skeleton, identifying the machine by GitHub user, not by local paths.

## Recommendation
Accept this ADR: the template Android stack and per-machine build environment, with application id `com.burgerdemo.app`, generation valid for a `/health`-only contract, and server address and architecture deferred to the first Android spec.

## Questions for the owner
1. Accept ADR 0001 as written?
2. Confirm that server address/cleartext (template ADR 0009) and architecture/navigation (template ADR 0010) are deferred to the first Android spec.
