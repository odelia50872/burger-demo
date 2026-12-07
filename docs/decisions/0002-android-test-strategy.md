Status: Accepted
Accepted-by: owner, 2026-12-07, relayed by ceo: "ADRs 0001 and 0002 accepted."

# 0002 Android test strategy

Date: 2026-12-07
Spec: none yet (project bootstrap; applies to every Android spec)
Related: ADR 0001 (Android stack and build)

## Context
This ADR ports template ADR 0011 (Android test strategy), accepted in the template project, without its feature-specific acceptance criteria. The owner approved carrying the template Android decisions over to this project (2026-12-07).

Each acceptance criterion needs a test. The project's spirit: test real behaviour where it matters, stub only the boundary, no end-to-end UI automation tool, and one command runs the tests without manual steps. For Android the boundary is HTTP: the app's correctness depends on the exact requests it sends (method, path, body) and on how it reacts to status codes. Instrumented tests (`connectedAndroidTest`) need a running emulator or device, which is slow, manual to start and not available to a headless agent.

## Decision
1. **All automated tests are local JVM tests** in `android/app/src/test`, run by one Gradle task: `:app:testDebugUnitTest`. No emulator is needed.
2. **ViewModel and API tests (behaviour and HTTP boundary).** JUnit 4 + `kotlinx-coroutines-test`. Code under test gets a real generated `DefaultApi` built by the production `ApiFactory` against an OkHttp **MockWebServer** (`mockwebserver3`). Tests enqueue responses (success and error status codes, malformed bodies, and a closed server for "unreachable") and assert both the resulting state and the recorded request (method, path, body). Retrofit and serialization are not mocked.
3. **Compose UI tests (rendering).** Compose `ui-test-junit4` (`androidx.compose.ui.test.junit4.v2.createComposeRule`) run on the JVM under **Robolectric**, rendering stateless screens with fixed UI state. Robolectric runs at SDK 36 (`src/test/resources/robolectric.properties`: `sdk=36`), the newest level supported by the pinned Robolectric release (ADR 0001).
4. **No instrumented tests** (`androidTest`, `connectedDebugAndroidTest`) and no UI automation on the emulator.
5. **Criteria that need the emulator** (an end-to-end run against the local backend) are demonstrated manually by qa: backend running locally, `installDebug` on the emulator, the criteria shown end to end, with the commands and observed results recorded in the qa REPORT. This is not an automated test. Each spec names such criteria explicitly.
6. **Contract conformance** is enforced by compilation: the HTTP interface and models are generated from `contracts/openapi.yaml` on every build (ADR 0001), so a contract change that breaks the client fails `assembleDebug` and `testDebugUnitTest`.

## Alternatives Considered
- **A. JVM tests only: MockWebServer for ViewModels/API, Robolectric for Compose (chosen).**
  Pros: one command, no emulator, runs headless for agents; exercises real Retrofit, OkHttp and kotlinx.serialization against the generated interface. Verified in the template project (MockWebServer test and Robolectric Compose tests passed on JDK 25).
  Cons: Robolectric is not a real device (SDK 36 runtime while `targetSdk` is 37); the first run downloads the Robolectric Android runtime jar.
- **B. Tests with a hand-written fake `DefaultApi`.**
  Pros: fastest; no HTTP.
  Cons: does not test the request body, path or status mapping produced by the generated Retrofit interface, which is where client and contract meet.
- **C. Compose UI tests as instrumented tests on the emulator (`connectedDebugAndroidTest`).**
  Pros: real Android runtime.
  Cons: needs an emulator started and booted before every run; slow; not runnable by a headless agent; adds `androidTest` dependencies and runner setup.
- **D. Full end-to-end UI automation against the real backend on the emulator.**
  Pros: highest fidelity.
  Cons: needs backend, MongoDB and emulator orchestration; out of proportion for this project.

## Consequences
- `android/app/build.gradle.kts` has test dependencies: JUnit 4, `kotlinx-coroutines-test`, `mockwebserver3`, Robolectric, Compose `ui-test-junit4` (from the Compose BOM), and `debugImplementation` of Compose `ui-test-manifest`; `testOptions.unitTests.isIncludeAndroidResources = true`.
- On JDK 25 Robolectric prints a "restricted method in java.lang.System" warning; it does not fail the build. It can be silenced later with `--enable-native-access=ALL-UNNAMED` in the unit test JVM args.
- The qa REPORT for an Android card includes the real output of `:app:testDebugUnitTest` and `:app:assembleDebug` (ADR 0001 commands), plus the manual emulator demonstration when the spec requires one.
- Exact test library versions are in ADR 0001.

## Recommendation
Adopt alternative A, with emulator-only criteria demonstrated manually by qa.

## Questions for the owner
1. Accept ADR 0002 as written (no instrumented or emulator UI tests; emulator-only criteria checked by hand)?
