Status: Accepted
Accepted-by: owner, 2026-12-07, relayed by ceo: "ADRs 0003, 0004, 0005, 0006, 0007 and 0008 accepted."
Amended: owner, 2026-12-08, relayed by ceo: "Keep Total and Status labels, record them in the ADRs"
Amended: section 1 (structure: `ui.theme` package, image URL helper) by ADR 0012 sections 2 and 3, and section 3 (disabled controls and "Sending…" while sending) by ADR 0013; owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."

# 0004 Android app architecture and navigation

Date: 2026-12-07
Spec: docs/specs/0001-burger-ordering-mvp.md (AC-M6 to AC-M10, AC-O1 to AC-O11, AC-R2 to AC-R7, AC-N1, AC-E1)
Related: ADR 0001 (stack; navigation libraries deferred), ADR 0002 (test strategy), ADR 0003 (server address), ADR 0008 (web client, same behaviour)

## Context
ADR 0001 deferred the Android screen architecture and navigation to the first Android spec. Spec 0001 needs exactly two screens, Menu (with order composition and placement) and My orders, with loading, error (single message "Something went wrong" + Retry) and empty states. ADR 0002 requires ViewModels to be testable on the JVM against the real generated `DefaultApi` built by `ApiFactory` with MockWebServer, and Compose screens to be testable under Robolectric as stateless composables with fixed UI state. The client contains no business logic (ADR 0001): the server computes the total.

User story 5 requires web and Android to behave the same, so the behavioural rules below are mirrored in ADR 0008.

## Decision

### 1. Structure (package `com.burgerdemo.app`)
- Single activity (`MainActivity`), Jetpack Compose only, Material 3.
- Packages: `api` (generated, ADR 0001) plus hand-written `ApiFactory`; `ui.menu` (`MenuViewModel`, `MenuScreen`, `MenuUiState`); `ui.orders` (`OrdersViewModel`, `OrdersScreen`, `OrdersUiState`); `ui` (`BurgerApp` root composable with navigation); `ui.format` (`formatPrice`).
- **No repository layer.** ViewModels take the generated `DefaultApi` directly; the API has three operations and no caching, so a repository would only forward calls.
- **Manual dependency injection.** `MainActivity` creates one `DefaultApi` with `ApiFactory.create(BuildConfig.API_BASE_URL)` (ADR 0003) and passes it to ViewModel initializers (`viewModel { MenuViewModel(api) }`, lifecycle-viewmodel-compose 2.11.1, already pinned). No Hilt/Koin.

### 2. State
- Each ViewModel exposes one `StateFlow<…UiState>`; UI state classes are immutable Kotlin data/sealed classes.
- `MenuUiState`: load state (`Loading` | `Error` | `Empty` | `Loaded(items)`), `quantities: Map<String, Int>` (burger id to 0..10), `placing: Boolean`, `placeError: Boolean`, `confirmationTotal: Int?`.
- `OrdersUiState`: `Loading` | `Error` | `Empty` | `Loaded(orders)`.
- Screens are split into a stateful route (collects the ViewModel state with `collectAsStateWithLifecycle`) and a **stateless** `MenuScreen(state, callbacks)` / `OrdersScreen(state, callbacks)` used by Robolectric tests (ADR 0002).
- Any non-2xx `Response`, an `IOException`, or a serialization error maps to the single error state; the server's error body is not shown. All UI strings ("Something went wrong", "Retry", "Menu is unavailable", "No orders yet", tab labels, confirmation text) are in `res/values/strings.xml`.

### 3. Behaviour rules (shared with web, ADR 0008)
- **Menu** loads once when `MenuViewModel` is created, and again only on Retry.
- **Quantity control**: per burger a minus / value / plus stepper, range 0..10; plus is disabled at 10, minus at 0 (AC-O1, AC-O2). No total is shown while composing (AC-O7).
- **Place order** button is disabled when all quantities are 0 or while a request is in flight (`placing`), which covers AC-O3 and AC-O11. The request body contains only `burgerId` and `quantity` for items with quantity > 0 (AC-O4).
- **On success**: quantities reset to 0 and a confirmation with the server's `total` is shown on the Menu screen (AC-O9), worded "Order placed. Total: ₪142" (the spec does not fix the wording; proposed identical on both clients). The confirmation disappears when the composition changes or a new order is placed.
- **Labels**: tabs "Menu" and "My orders", button "Place order", error "Something went wrong" with button "Retry", empty texts "Menu is unavailable" and "No orders yet"; an order line reads "<name> x <quantity>"; on My orders an order total reads "Total: ₪<total>" (e.g. "Total: ₪142") and an order status reads "Status: <status>" (e.g. "Status: received").
- **On failure**: the error message with Retry is shown and the composition is kept; Retry re-sends the same composition (AC-O10). No automatic retry.
- **Composition survives switching tabs**: both ViewModels are scoped to the activity, so going to My orders and back keeps the quantities.
- **My orders** reloads every time the tab is opened (a `LaunchedEffect` keyed on entering the screen calls `load()`), so an order placed on the same client appears at the top (AC-R3, AC-R7). No pull-to-refresh, no polling. Each order shows items (name x quantity), total and status; no date, no id (AC-R2).
- **Price format**: `formatPrice(agorot: Int) = "₪" + agorot / 100` (whole shekels, AC-M7).

### 4. Navigation
- A Material 3 `NavigationBar` (bottom bar) with two items, "Menu" and "My orders", inside a `Scaffold` in `BurgerApp`. The selected tab is an enum held in `rememberSaveable`; the body shows the route for the selected tab. Start tab: Menu.
- **No navigation library.** Navigation 3 (template ADR 0010) and Navigation Compose are not added.

### 5. Testing (per ADR 0002)
- ViewModel tests (JUnit + coroutines-test + MockWebServer through the real `ApiFactory`): load success/empty/error/retry, quantity bounds, request body of POST (ids and quantities only), confirmation total from the response, composition kept on failure, no second request while `placing`, orders reload on open.
- Compose tests (Robolectric): each stateless screen state renders the required texts, price format, disabled buttons, absence of a total while composing; `BurgerApp` switches between the two tabs.

## Alternatives Considered
- **A. Bottom `NavigationBar` with tab state in `rememberSaveable`, activity-scoped ViewModels, no navigation library (chosen).** Pros: no new dependency or version verification; two fixed top-level screens map naturally to tabs; trivially testable; composition kept across tabs. Cons: no back stack or deep links (not needed); adding nested screens later would need a library.
- **B. Navigation 3 1.2.2 + `lifecycle-viewmodel-navigation3` (template ADR 0010).** Pros: verified in the template; back stack, per-destination ViewModel scoping. Cons: two extra dependencies to verify in this repository for a two-tab app; per-destination ViewModel scoping would drop the composition when switching tabs unless state is hoisted anyway.
- **C. Navigation Compose 2.x (`NavHost`).** Pros: widely known. Cons: extra dependency and route strings for two tabs; same scoping concern as B.
- **D. Hilt or Koin for DI.** Pros: standard at scale. Cons: annotation processing/plugins and extra versions for a single dependency (`DefaultApi`).
- **E. Repository layer between ViewModels and `DefaultApi`.** Pros: conventional layering. Cons: pure forwarding code here; ADR 0002 already tests through the real API boundary.

## Consequences
- No new Android dependencies; all libraries used are already pinned in `android/gradle/libs.versions.toml`.
- The existing placeholder `AppScreen` is replaced by `BurgerApp`; `AppScreenTest` is replaced accordingly.
- Android and web follow the same behaviour rules (section 3); a change to one requires the same change in ADR 0008.
- Process death loses the composition (ViewModel state is not saved to `SavedStateHandle`); acceptable for the demo.

## Decision requested from owner
1. Accept a bottom navigation bar with two tabs and no navigation library?
2. Accept the shared behaviour rules in section 3, in particular: the order composition is kept when switching tabs, the menu loads once per app start (plus Retry), and My orders reloads each time it is opened?
3. Accept the UI wording in section 3 that the spec leaves open: confirmation "Order placed. Total: ₪142", button "Place order", order line "<name> x <quantity>"?
