Status: Accepted
Accepted-by: owner, 2026-12-07, relayed by ceo: "ADRs 0003, 0004, 0005, 0006, 0007 and 0008 accepted."

# 0003 Android server address per build type and cleartext HTTP for the local backend

Date: 2026-12-07
Spec: docs/specs/0001-burger-ordering-mvp.md (AC-X1, AC-X6)
Related: ADR 0001 (Android stack and build, section 3 `ApiFactory.create(baseUrl)`), ADR 0002 (Android test strategy)

## Context
ADR 0001 deferred how the Android app gets its server address and whether it may use cleartext HTTP. Spec 0001 (AC-X6, owner-confirmed 2026-12-07) requires the emulator to reach the local backend at `http://10.0.2.2:3000` (the emulator's alias for the host loopback). The backend listens on `0.0.0.0:${PORT}` with `PORT=3000` (`.env.example`) and serves the API under `/api/v1`. The system is local only; there is no hosted deployment.

Facts in the current repository that this decision has to cover:
- Android blocks cleartext HTTP by default for `targetSdk` 28+ (here 37), so `http://` fails without an explicit network security configuration.
- `android/app/src/main/AndroidManifest.xml` has no `android.permission.INTERNET`; without it every request fails.
- AGP 9 does not generate `BuildConfig` unless `buildFeatures.buildConfig = true`.
- Retrofit requires a base URL ending in `/`. The contract's server is the relative URL `/api/v1`, and the OpenAPI `kotlin` / `jvm-retrofit2` generator emits operation paths relative to the base URL, so the base URL must contain `/api/v1/`.

## Decision
1. **Base URL per build type via `BuildConfig`.** `android/app/build.gradle.kts` sets `buildFeatures.buildConfig = true` and a `String` field `API_BASE_URL`:
   - `debug`: `"http://10.0.2.2:3000/api/v1/"`.
   - `release`: `"https://api.invalid/api/v1/"` (reserved `.invalid` domain). Release is not a supported runtime build in this project (no hosted backend); it compiles, but has no reachable server until a future ADR adds a hosted deployment.
2. **One place reads it.** The app builds its API with `ApiFactory.create(BuildConfig.API_BASE_URL)` in the composition root (ADR 0004). No other code references the URL. Tests pass a MockWebServer URL to `ApiFactory.create` (ADR 0002) and never read `BuildConfig.API_BASE_URL`.
3. **Cleartext only in debug and only for `10.0.2.2`.** `android/app/src/debug/res/xml/network_security_config.xml` permits cleartext for the domain `10.0.2.2` only (`<domain-config cleartextTrafficPermitted="true"><domain includeSubdomains="false">10.0.2.2</domain></domain-config>`), and `android/app/src/debug/AndroidManifest.xml` sets `android:networkSecurityConfig="@xml/network_security_config"` on `<application>` (merged into the main manifest for debug). The `main` and `release` sources contain no cleartext permission, so the platform default (cleartext blocked) applies to release. `android:usesCleartextTraffic="true"` is not used.
4. **Permission.** `android/app/src/main/AndroidManifest.xml` declares `<uses-permission android:name="android.permission.INTERNET" />`.
5. **Scope.** The emulator is the only supported runtime target (AC-X6). A physical device on the same network is out of scope; supporting it later means a new ADR (different host address and cleartext domain).
6. **Verification by the Android card.** A JVM test asserts that a request made through `ApiFactory.create(mockServer.url("/api/v1/"))` reaches `/api/v1/menu` (proves the relative-path assumption for the generated interface). The emulator run against the local backend is demonstrated manually by qa (ADR 0002, AC-X6).

## Alternatives Considered
- **A. `BuildConfig` field per build type + debug-only network security config for `10.0.2.2` (chosen).** Pros: standard Android mechanism; the URL is visible in one build file; cleartext is limited to one host and one build type; release stays secure by default. Cons: requires enabling `buildConfig`; release has a placeholder URL.
- **B. Hard-code the URL in Kotlin and set `android:usesCleartextTraffic="true"` in the main manifest.** Pros: fewest lines. Cons: cleartext allowed to every host in every build type, including release; URL hidden in code; no per-build-type control.
- **C. Gradle property / `local.properties` override (e.g. `-PapiBaseUrl=...`) with the debug value as default.** Pros: allows physical devices or other ports without a code change. Cons: extra configuration surface not required by the spec; `local.properties` is per-machine and git-ignored, which makes runs less reproducible. Can be added later on top of A.
- **D. `adb reverse tcp:3000 tcp:3000` and `http://localhost:3000`.** Pros: same URL for emulator and USB device. Cons: an extra manual step before every run; contradicts the owner-confirmed address `10.0.2.2` in AC-X6.
- **E. HTTPS on the local backend (self-signed certificate).** Pros: no cleartext at all. Cons: certificate generation and trust on the emulator; heavy for a local demo; contradicts AC-X6 (`http://`).

## Consequences
- The first Android feature card changes `android/app/build.gradle.kts` (buildConfig + field), `android/app/src/main/AndroidManifest.xml` (INTERNET) and adds `android/app/src/debug/AndroidManifest.xml` and `android/app/src/debug/res/xml/network_security_config.xml`.
- The backend must be running on the host on port 3000 (`npm run dev -w backend`) before the manual emulator demonstration.
- A release APK cannot talk to any backend; this is intentional until a hosted deployment exists.
- Changing the port or host means changing this ADR's values in `build.gradle.kts` and the network security config together.

## Decision requested from owner
1. Accept: debug base URL `http://10.0.2.2:3000/api/v1/` via `BuildConfig.API_BASE_URL`, cleartext allowed only in debug and only for `10.0.2.2`?
2. Accept that release builds get a non-functional placeholder URL (`https://api.invalid/api/v1/`) because there is no hosted backend?
