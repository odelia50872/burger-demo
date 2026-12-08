Status: Accepted
Accepted-by: owner, 2026-12-07, relayed by ceo: "ADRs 0003, 0004, 0005, 0006, 0007 and 0008 accepted."
Amended: owner, 2026-12-08, relayed by ceo: "Keep Total and Status labels, record them in the ADRs"
Amended: section 1 (structure: theme stylesheet, icons, image component, `/images` proxy rule) by ADR 0011 sections 1 to 3, and section 3 (disabled controls and "Sending…" while sending) by ADR 0013; owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."

# 0008 Web client architecture, navigation and tests

Date: 2026-12-07
Spec: docs/specs/0001-burger-ordering-mvp.md (AC-M6 to AC-M10, AC-O1 to AC-O11, AC-R2 to AC-R5, AC-R7, AC-N1, AC-E1, AC-X1, AC-X4, AC-X5)
Related: ADR 0004 (Android architecture; shared behaviour rules), ADR 0006 (API shape)

## Context
The web client (`web/`) is a Vite 8.4.1 + React 19.3.1 + TypeScript 5.9.3 skeleton (`App` renders an empty `<main />`). It has **no test script and no test libraries**, so root `npm test` (`--if-present`) currently skips web silently, while AC-X4 requires web tests for the client criteria. `web/vite.config.ts` proxies `/api` to `http://localhost:3000`.

Spec 0001 needs two screens (Menu with composition and placement, My orders) on the latest desktop Chrome, with the same behaviour as Android (user story 5).

## Decision

### 1. Structure (`web/src/`)
- `api/types.ts`: hand-written TypeScript types `MenuItem`, `CreateOrderRequest`, `Order`, `OrderItem` that mirror the contract schemas (ADR 0006). The cto checks them against `contracts/openapi.yaml` in review.
- `api/client.ts`: three functions `listMenu()`, `createOrder(items)`, `listOrders()` using the browser `fetch` with the relative base path `/api/v1` (served through the Vite proxy; no CORS). Any non-2xx status or network/JSON failure throws one `ApiError`; the error body is not parsed. Default browser timeout, no automatic retry (AC-E1).
- `menu/` (`MenuPage`, `useMenu`, `useOrderComposition`), `orders/` (`OrdersPage`, `useOrders`), `ui/` (shared `Loading`, `ErrorMessage` with "Something went wrong" + "Retry"), `format.ts` (`formatPrice(agorot) = "₪" + agorot / 100`), `App.tsx` (navigation).
- **State management: React built-ins only** (`useState`, `useReducer`, `useEffect`) in small custom hooks. No Redux, Zustand, React Query or similar.

### 2. Navigation
- `App` renders a `<nav>` with two buttons, "Menu" and "My orders" (`aria-current` on the active one), and shows the selected page. The selected tab is component state; start tab Menu. **No router library**; screens have no separate URLs.

### 3. Behaviour (identical to ADR 0004 section 3)
- The menu is loaded once when `App` mounts and again only on Retry; the menu data and the composition (quantities) are held in `App`, so they survive switching tabs.
- Per burger a minus / value / plus control, range 0..10 (AC-O1, AC-O2). No total while composing (AC-O7).
- "Place order" is disabled when all quantities are 0 or while the request is in flight (AC-O3, AC-O11). The body contains only `burgerId` and `quantity` for quantities > 0 (AC-O4).
- On success: quantities reset to 0 and "Order placed. Total: ₪142" (server total) is shown on the Menu screen (AC-O9). On failure: the error message with Retry, composition kept; Retry re-sends (AC-O10).
- `OrdersPage` loads orders on every mount, i.e. every time My orders is opened (AC-R3, AC-R7); items as "<name> x <quantity>", total and status; no date and no id (AC-R2).
- Same texts as Android: "Something went wrong", "Retry", "Menu is unavailable", "No orders yet"; on My orders an order total reads "Total: ₪<total>" (e.g. "Total: ₪142") and an order status reads "Status: <status>" (e.g. "Status: received").

### 4. Tests
- `web/package.json` gets `"test": "vitest run"` so root `npm test` runs web tests, and devDependencies (latest on npm, checked with `npm view` on 2026-12-07; peer ranges match the installed React 19 and Vitest 5.1.2):
  | Package | Version |
  |---|---|
  | `vitest` | 5.1.2 (same as backend) |
  | `jsdom` | 31.0.1 (engines include Node >= 26; installed Node v26.14.0) |
  | `@testing-library/react` | 16.3.3 |
  | `@testing-library/dom` | 10.4.2 (peer of `@testing-library/react`) |
  | `@testing-library/user-event` | 14.6.14 |
- Vitest runs with `environment: "jsdom"` (in `web/vite.config.ts` `test` section or a `web/vitest.config.ts`).
- The HTTP boundary is stubbed by replacing `fetch` with `vi.stubGlobal("fetch", ...)` returning fixed responses; tests assert both the rendered UI and the recorded request (method, URL `/api/v1/...`, body). No MSW.
- Component tests render `App` or individual pages with Testing Library and interact via `user-event`, covering every web client criterion listed under Spec above.

## Alternatives Considered
- **State and navigation**
  - **Built-in React state, tab buttons, no router (chosen).** Pros: no new runtime dependency; mirrors Android tabs (ADR 0004); simple tests. Cons: no URL per screen, browser back does not switch screens (not required).
  - **`react-router` 8.5.3 with `/` and `/orders`.** Pros: URLs and back button. Cons: new dependency and test setup (memory router) for two screens; per-route unmounting would need lifted state anyway.
  - **React Query / Zustand.** Pros: caching, devtools. Cons: caching is unwanted (My orders must reload on open); extra dependencies.
- **API types**
  - **Hand-written types (chosen).** Pros: no generator or build step; four small types. Cons: can drift from the contract; mitigated by cto review and tests asserting request shape.
  - **Generated with `openapi-typescript` (not version-checked, not chosen).** Pros: contract is the single source, like Android. Cons: new dev dependency and generation step in the web build for four types.
- **Test environment**
  - **jsdom (chosen).** Pros: most complete DOM emulation for Testing Library. Cons: slower than happy-dom.
  - **happy-dom.** Pros: faster. Cons: less complete; not needed for speed at this size.
- **HTTP stubbing**
  - **`vi.stubGlobal("fetch")` (chosen).** Pros: no dependency; the client uses only `fetch`. Cons: hand-built `Response` objects in tests.
  - **MSW.** Pros: realistic request interception. Cons: extra dependency and setup.
- **Browser end-to-end tests (Playwright)** — not chosen: out of proportion for the MVP; the cross-client consistency criterion AC-R6 is demonstrated manually by qa.

## Consequences
- The first web card adds the test script and the devDependencies above, so `package-lock.json` changes in that card.
- Root `npm test` starts running web tests.
- Behaviour changes must be applied to ADR 0004 and this ADR together.

## Decision requested from owner
1. Accept React built-in state with two tab buttons and no router?
2. Accept the web test stack: Vitest 5.1.2 + jsdom 31.0.1 + Testing Library (react 16.3.3, dom 10.4.2, user-event 14.6.14), with `fetch` stubbed?
3. Accept hand-written API types in the web client (instead of generating them from the contract)?
