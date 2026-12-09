Status: Accepted
Accepted-by: owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."
Amended (Amendment A, square uncropped image box, Accepted): owner, 2026-12-09, see the section "Amendment A" and its Accepted-by line.

# 0012 Android: theme, image loading with Coil, tab icons and placeholder

Date: 2026-12-08
Spec: docs/specs/0002-visual-polish.md (AC-V1, AC-V3 to AC-V6, AC-T1 to AC-T3, AC-S1 to AC-S8, AC-X2, AC-X3, AC-X5)
Related: ADR 0001 (stack and versions), ADR 0002 (test strategy), ADR 0003 (server address, cleartext, local network permission), ADR 0004 (architecture), ADR 0009 (image route), ADR 0010 (design reference), ADR 0013 (disabled controls while sending)
Amends (only if accepted): ADR 0001 section 2 (version table: Coil) and ADR 0004 section 1 (structure: `ui.theme` package, image URL helper). The amendment lines are added to those ADRs only after the owner accepts this ADR.

## Context
The Android client (ADR 0001: AGP 9.5.3, Kotlin 2.5.0, Compose BOM 2026.09.00 = Compose UI/Foundation 1.12.1, Material 3 1.4.0, `compileSdk` 37 on `platforms/android-37.0`, OkHttp 5.5.1, JDK 25) uses the default `MaterialTheme`, has empty tab icons (`icon = {}` in `BurgerApp`) and `dp` literals in screens. Compose has no built-in image loading from a URL. The app's base URL is `BuildConfig.API_BASE_URL` = `http://10.0.2.2:3000/api/v1/` in debug, read only in `MainActivity` (ADR 0003 Decision 2). Cleartext to `10.0.2.2` is allowed app-wide in debug and `ACCESS_LOCAL_NETWORK` is granted per install (ADR 0003); both apply to every connection the app makes, not only Retrofit's.

Version checks on 2026-12-08 (Maven Central and Google Maven POMs / AAR metadata):
- Coil 3.7.0 (latest) depends on `org.jetbrains.compose.foundation:foundation-android` 1.13.0 -> `androidx.compose.foundation:foundation-android` 1.13.0, whose AAR metadata requires `minCompileSdk=37`, `minCompileMinorSdk=1`. It would raise Foundation above the BOM's 1.12.1 and fail `checkDebugAarMetadata` on `android-37.0` (the same limit that fixed the BOM in ADR 0001).
- Coil **3.6.3** depends on JetBrains Compose Foundation 1.12.0 -> AndroidX Foundation 1.12.0 (resolved up to the BOM's 1.12.1, `minCompileSdk=37`, minor 0), Kotlin stdlib 2.4.10, `core-ktx` 1.16.0, `lifecycle-runtime` 2.9.4 (resolved up to the pinned 2.11.1), and `coil-network-okhttp` on OkHttp 4.12.0 (resolved up to the pinned 5.5.1).
- `androidx.compose.material:material-icons-core` / `-extended` are frozen at 1.7.8 in the BOM; `restaurant` and `receipt` are only in `-extended`.

## Decision

### 1. Image loading: Coil 3.6.3
- Add to `android/gradle/libs.versions.toml` (`coil = "3.6.3"`): `io.coil-kt.coil3:coil-compose` and `io.coil-kt.coil3:coil-network-okhttp` (`implementation`), `io.coil-kt.coil3:coil-test` (`testImplementation`). Coil 3.7.0 and later are not used while `compileSdk` stays on `android-37.0` (Context).
- Coil's network fetcher uses OkHttp; Gradle resolves OkHttp to the already pinned 5.5.1. The first Android build of the card verifies that `assembleDebug` and `testDebugUnitTest` succeed with this resolution, and qa's emulator run verifies real image loading; if either fails, the card reports `BLOCKED` (no version is changed without a new decision).
- Coil's default singleton `ImageLoader` is used (memory and disk cache defaults unchanged; no caching requirement).

### 2. Image URL (AC-V1, ADR 0003 unchanged)
- `com.burgerdemo.app.api.ImageUrls.resolve(baseUrl: String, imagePath: String): String` = `baseUrl.toHttpUrl().resolve(imagePath).toString()` (OkHttp `HttpUrl`). Because `imagePath` starts with `/`, `http://10.0.2.2:3000/api/v1/` + `/images/classic.jpg` gives `http://10.0.2.2:3000/images/classic.jpg`.
- `MainActivity` still is the only reader of `BuildConfig.API_BASE_URL`: it passes the same value to `ApiFactory.create` and to `BurgerApp(api, baseUrl)`, which hands an `imageUrl: (String) -> String` to the menu screen. The generated `MenuItem.imagePath` is nullable (`kotlin.String? = null`, ADR 0009); the screen calls `imageUrl` only when it is non-null and otherwise passes `url = null` to `BurgerImage`. The stateless `MenuScreen` gets the function as a parameter, so tests pass their own.
- No new `BuildConfig` field, no change to the network security config or permissions: ADR 0003 already allows the image requests. A release build (`https://api.invalid/...`) shows placeholders.

### 3. Theme (AC-S2, AC-S3, AC-S7)
- New package `com.burgerdemo.app.ui.theme`: `Color.kt` (`object BurgerColors` with the ADR 0010 token names and values), `Type.kt` (Material 3 `Typography` built from the ADR 0010 type tokens with `FontFamily.Default`), `Dimens.kt` (`object Spacing` `xs`..`xxl`, `object Sizes` with radii, `imageHeight`, `headerHeight`, `quantityButton`, `buttonHeight`, `iconSize`), `Theme.kt` (`BurgerTheme { }` = `MaterialTheme` with a `lightColorScheme` mapped from `BurgerColors`: `primary = brandDark`, `onPrimary = onBrand`, `background`, `surface`, `outline = border`, `error`, `secondaryContainer = brandSubtle` for the navigation indicator).
- `BurgerApp` uses `BurgerTheme` instead of `MaterialTheme`. Screens use `MaterialTheme.colorScheme`/`typography`, `BurgerColors`, `Spacing` and `Sizes` only: no `Color(...)`, `.dp` or `.sp` literals and no `FontFamily`/`TextStyle` construction outside `ui.theme` (AC-S2, checked in review). Disabled colors are set through the button color defaults from `disabledContainer`/`disabledContent` (AC-Q5). No dynamic color, no dark theme.

### 4. Header, cards, icons
- Header (AC-S1): the `Scaffold` `topBar` is a `Surface(color = brand)` with `Text(stringResource(R.string.app_name))` ("Burger Demo", existing resource) in the header style, height `headerHeight`, padded for the status bar inset. No `TopAppBar` (still `@ExperimentalMaterial3Api`).
- Cards (AC-S4): burger and order items are `OutlinedCard`s with `border` color, `radiusCard`, padding `l`, no elevation; burger card order: image, name, description, price, quantity row.
- Tab icons (AC-T1): `res/drawable/ic_restaurant.xml` and `res/drawable/ic_receipt.xml`, vector drawables (`viewportWidth=960`, `viewportHeight=960`, a `<group android:translateY="960">` around the path because the source viewBox starts at y = -960) with the Material Symbols paths from ADR 0010 section 6. `NavigationBarItem(icon = { Icon(painterResource(...), contentDescription = null, modifier = Modifier.testTag("tab-icon-restaurant" | "tab-icon-receipt")) })`, labels unchanged.
- No `material-icons-extended` dependency.

### 5. Burger image and placeholder (AC-V3, AC-V6)
- `ui.menu.BurgerImage(url: String?, name)`: a `Box` of full width x `imageHeight`, clipped to `radiusImage`, with background `placeholder` and `testTag("image-placeholder")`, containing Coil `AsyncImage(model = url, contentDescription = name, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())` without placeholder/error painters: while loading and on error nothing is drawn over the box (same rule as web). When `url` is `null` (no `imagePath`), no `AsyncImage` is composed and no request is made; the box alone is shown, with `Modifier.semantics { contentDescription = name }` so the name is still announced (AC-V6). Name, description, price and the stepper do not depend on the image state.
- My orders shows no images (AC-V5).

### 6. Tests (JVM only, ADR 0002)
- `ImageUrlsTest` (plain JUnit): `http://10.0.2.2:3000/api/v1/` + `/images/classic.jpg` -> `http://10.0.2.2:3000/images/classic.jpg`; also against a MockWebServer base URL.
- Compose tests under Robolectric with Coil's `coil-test` `FakeImageLoaderEngine` installed as the singleton `ImageLoader` for the test (`SingletonImageLoader.setUnsafe`, reset after each test), so no network is used:
  - each burger shows a node with content description = burger name and the placeholder box (AC-V1, AC-V6), and `MenuScreen` passes `imageUrl(imagePath)` to the loader (asserted through the fake engine's recorded requests: the URL ends with the item's `imagePath`, AC-V1);
  - with an engine that returns an error and with one that never completes, the placeholder box, name, description, price and working +/- buttons are shown (AC-V3);
  - for a `MenuItem` without `imagePath`: the placeholder box, name, description, price and working +/- buttons are shown, and the fake engine records no request for that item (AC-V3);
  - tab icons by test tag, different, labels exactly "Menu" and "My orders", switching works (AC-T1 to AC-T3); header "Burger Demo" on both tabs (AC-S1); burgers and orders rendered in cards (AC-S4, by test tag on the card).
- Fixtures that build `MenuItem` (e.g. `MenuScreenTest`, `FakeBackend` JSON) get `imagePath` where a test needs an image; because the field is optional, existing fixtures still compile without it. Existing tests keep passing (AC-X2).
- Same images and same colors on web and Android (AC-V2, AC-S3) and the unchanged layout (AC-S5) are checked manually by qa on the API 37 emulator (after `installDebug` and the ADR 0003 `pm grant`) and in Chrome.

## Amendment A (2026-12-09): square box, whole image visible
Status: Accepted
Accepted-by: owner, 2026-12-09, relayed by ceo: "6. Accepted, with the new square-box test." "7. Approved as described. Every changed test is listed in the report." "ADR 0009, 0010, 0011 and 0012 amendments accepted."

Follows ADR 0010 Amendment A (Accepted) and the owner's request of 2026-12-09 quoted in ADR 0009 Amendment C ("show each image in a square box (aspect ratio 1:1), so the whole image is visible, with nothing cut off. The same on web and Android.").

Facts in `android/` on `main` @ ae56d6c: `ui/theme/Dimens.kt` has `Sizes.imageHeight = 160.dp`; `ui/menu/BurgerImage.kt` builds the box with `fillMaxWidth().height(Sizes.imageHeight).clip(Sizes.imageShape).background(BurgerColors.placeholder).testTag(IMAGE_PLACEHOLDER_TAG)` and draws `AsyncImage(..., contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())`; `MenuScreen` calls `BurgerImage(url, name, Modifier.padding(bottom = Spacing.m))`. Tests use `IMAGE_PLACEHOLDER_TAG` only for existence/display and count (`MenuImageTest`, `BurgerAppChromeTest`); no test asserts the height, the width or the `ContentScale`.

AA1. `ui/theme/Dimens.kt`: `Sizes.imageHeight` is replaced by `Sizes.imageMaxSize = 320.dp` (token `imageMaxSize`). No other token changes.

AA2. `ui/menu/BurgerImage.kt`: the composable gets an outer `Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter)` (the caller's modifier, e.g. the bottom padding, still applies to the whole element), and inside it the square box `Modifier.widthIn(max = Sizes.imageMaxSize).fillMaxWidth().aspectRatio(1f).clip(Sizes.imageShape).background(BurgerColors.placeholder).testTag(IMAGE_PLACEHOLDER_TAG)` (same tag, same semantics for the missing-`imagePath` case). `AsyncImage` uses **`contentScale = ContentScale.Fit`** (default `Alignment.Center`) instead of `ContentScale.Crop`; `matchParentSize()`, the content description and the no-painter rule stay. `MenuScreen` is unchanged. All modifiers are stable Compose Foundation 1.12 APIs; no new dependency, no version change.

AA3. Tests (JVM, ADR 0002):
- Existing tests: **no assertion changes needed** (`MenuImageTest`, `BurgerAppChromeTest`, `MenuScreenTest`, `MenuSendingScreenTest`, `BurgerAppTest` do not assert size or scale).
- Layout risk: the image box grows from 160 dp to the card width (256 dp on Robolectric's default 320x470 dp screen, `robolectric.properties` has no qualifiers). Tests without `@Config(qualifiers = "w411dp-h2400dp")` (in `MenuScreenTest`: `loadingShowsIndicator`, `errorShowsMessageAndRetryCallsBack`, `emptyShowsUnavailableTextWithoutCallToAction`, `stepperButtonsCallBackWithBurgerId`, `minusDisabledAtZeroAndPlusDisabledAtTen`, `placeOrderButtonDisabledWhenEmptyOrPlacingAndEnabledOtherwise`, `confirmationShowsServerTotalInWholeShekels`, `placeErrorShowsMessageAndRetryAndKeepsQuantities`, `noErrorOrRetryWhenNoPlaceError`; in `BurgerAppTest`: `startsOnMenuWithTwoLabelledTabsAndSwitchesBetweenThem`, `ordersReloadEachTimeTabOpensButMenuLoadsOnce`) may then find the first card's name or stepper outside the visible `LazyColumn` area. If such a test fails only for that reason, the one allowed change is to add `@Config(qualifiers = "w411dp-h2400dp")` (already used in these classes) to that test; no assertion is changed, and each such change is listed in the dev REPORT by file and test name.
- New test in `MenuImageTest`: the `IMAGE_PLACEHOLDER_TAG` node is square (its bounds have equal width and height) and not wider than `Sizes.imageMaxSize`, once with the class's existing `@Config(qualifiers = "w411dp-h2400dp")` (347 dp available, so capped: 320 x 320) and once with a method-level `@Config(qualifiers = "w320dp-h2400dp")` (256 dp available, so 256 x 256). The `ContentScale.Fit` choice is checked by cto review (it is not exposed in semantics); the whole image being visible is checked by qa on the API 37 emulator.

AA4. Platform: no change to permissions, network security config, `targetSdk` or `compileSdk`; the change is layout only, so no Android 37 behavior change applies.

Correction (2026-12-09): AA3 first gave the image box width as 254 dp at w320dp and the available width as 345 dp at w411dp, because it subtracted the 1 dp `OutlinedCard` border, which takes no layout space. The correct values are 256 x 256 dp at w320dp (320 dp minus 2 x 16 dp list padding and 2 x 16 dp card padding) and 347 dp available at w411dp (still capped at 320 x 320). Only these numbers change; the decision, AA1, AA2, AA4 and the Android behaviour do not change.
Owner's decision (2026-12-09, relayed by ceo, verbatim): "Yes: the cto corrects ADR 0012 Amendment A to 256 × 256 and 347 dp, with a short correction note, on a small design branch with its own PR. The pm fixes the BRG-017 card text and checklist."

## Alternatives Considered
- **Image loading**
  - **Coil 3.6.3 (chosen).** Pros: Kotlin/Compose-first, small API (`AsyncImage`), OkHttp-based, has a test artifact with a fake engine for Robolectric; compatible with the pinned Compose 1.12.x and `android-37.0`. Cons: one version behind latest; OkHttp resolved to a newer major than Coil compiled against (verified by the card's build and the emulator run).
  - **Coil 3.7.0 (latest).** Cons: pulls Compose Foundation 1.13.0, which needs `compileSdk` 37.1, i.e. a change to ADR 0001.
  - **Glide Compose integration.** Pros: mature. Cons: its Compose module has long been beta; annotation processing setup; heavier.
  - **Hand-written loader (OkHttp + `BitmapFactory` + `produceState`).** Pros: no dependency. Cons: decoding, sampling, caching and lifecycle by hand; more code to test.
- **Icons**
  - **Vector drawables from the vendored Material Symbols paths (chosen).** Pros: no dependency; same glyph as web; tiny. Cons: two hand-converted files.
  - **`material-icons-extended` 1.7.8 (from the BOM).** Pros: `Icons.Outlined.Restaurant`/`Receipt` in code. Cons: frozen library, very large artifact (slower debug builds), glyphs from the older Material Icons set, so they may differ from web's.
- **Server address for images**
  - **Derive from `API_BASE_URL` with `HttpUrl.resolve` (chosen).** Pros: no ADR 0003 change; one source for host and port. Cons: relies on `imagePath` being origin-absolute (guaranteed by the contract pattern, ADR 0009).
  - **New `BuildConfig.SERVER_BASE_URL` field.** Pros: explicit. Cons: amends ADR 0003; two values to keep in sync.
- **Header**
  - **`Surface` + `Text` in `topBar` (chosen).** Pros: stable API, exact token control. Cons: inset handling by hand.
  - **Material 3 `TopAppBar`.** Pros: standard. Cons: experimental opt-in; its own color and height defaults.

## Consequences
- `libs.versions.toml` and `app/build.gradle.kts` get three Coil artifacts; the first build downloads them. The dependency tree gains Coil's transitive libraries (`appcompat-resources`, `exifinterface`, `profileinstaller`, Accompanist drawable painter).
- ADR 0001's version table gains Coil 3.6.3 (amendment). Upgrading Coil to 3.7+ requires moving `compileSdk` to 37.1 (new ADR).
- `BurgerApp` signature changes to `BurgerApp(api, baseUrl)`; `MainActivity` passes `BuildConfig.API_BASE_URL` to both.
- Tests install and reset Coil's singleton loader; a test that forgets the reset could affect later tests in the same JVM (mitigated by a shared JUnit rule).

## Recommendation
Accept Coil 3.6.3 (`coil-compose`, `coil-network-okhttp`, `coil-test`), vector-drawable Material Symbols icons, image URLs resolved from `API_BASE_URL`, a `ui.theme` package as the single style definition, and JVM tests with Coil's fake engine.

## Decision requested from owner
1. Accept Coil 3.6.3 rather than the latest 3.7.0 (which would need `compileSdk` 37.1)?
2. Accept icons as vendored vector drawables instead of `material-icons-extended`?
3. Accept deriving the image host from `BuildConfig.API_BASE_URL` (no change to ADR 0003)?

Owner's answers (2026-12-08, relayed by ceo, verbatim):
- "Coil 3.6.3: confirmed."
- "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009." (answers 2 and 3: accepted).
- "imagePath: optional, so main never has broken Android tests. Clients show the placeholder when it's missing." Sections 2, 5 and 6 were changed accordingly before acceptance.

## Decision requested from owner (Amendment A, 2026-12-09)
1. Accept the Android change: `Sizes.imageMaxSize` 320 dp replacing `imageHeight`, a centered square box (`widthIn(max).fillMaxWidth().aspectRatio(1f)`), `ContentScale.Fit` instead of `Crop`, one new JVM test for the square, capped box, and no existing assertion changed?
2. Pre-approve the only allowed change to existing Android tests: adding `@Config(qualifiers = "w411dp-h2400dp")` to a test that fails only because the taller card pushes its nodes off Robolectric's default 320x470 dp screen (each listed in the dev REPORT)?

Owner's answers (2026-12-09, relayed by ceo, verbatim):
- On 1: "6. Accepted, with the new square-box test."
- On 2: "7. Approved as described. Every changed test is listed in the report."
- "ADR 0009, 0010, 0011 and 0012 amendments accepted."
