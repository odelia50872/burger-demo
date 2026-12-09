Status: Accepted
Accepted-by: owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."
Amended (Amendment A, square uncropped image box, Accepted): owner, 2026-12-09, see the section "Amendment A" and its Accepted-by line.
Amended (Amendment B, responsive menu grid and header padding, Accepted): owner, 2026-12-09, see the section "Amendment B" and its Accepted-by line. WB1 to WB4 replace WA1's centered, capped image box and add the grid, the column width and the header padding; sections 1 to 4 otherwise stay in force.

# 0011 Web: theme stylesheet, tab icons, burger images and placeholder

Date: 2026-12-08
Spec: docs/specs/0002-visual-polish.md (AC-V1, AC-V3 to AC-V6, AC-T1 to AC-T3, AC-S1 to AC-S8, AC-X2, AC-X3, AC-X5)
Related: ADR 0008 (web architecture and tests), ADR 0009 (image route), ADR 0010 (design reference), ADR 0013 (disabled controls while sending)
Amends (only if accepted): ADR 0008 section 1 (structure: theme stylesheet, icons, image component, proxy rule). The amendment line is added to ADR 0008 only after the owner accepts this ADR.

## Context
The web client (Vite 8, React 19, TypeScript, ADR 0008) has no stylesheet and no icons. It calls the API with the relative base `/api/v1`, served through the Vite dev proxy rule `/api` -> `http://localhost:3000`. Spec 0002 adds images built from the page's own base address plus `imagePath` (AC-V1), a placeholder (AC-V3), alt text = name (AC-V6), Material icons on the tabs (AC-T1), a header and cards (AC-S1, AC-S4), and one central definition of colors, spacing and typography with no literals in screen code (AC-S2). Tests run with Vitest + jsdom + Testing Library, `fetch` stubbed (ADR 0008); jsdom applies no CSS and loads no images.

## Decision

### 1. Styling: one plain CSS file
- `web/src/theme.css`, imported once in `main.tsx`, holds (a) the design tokens of ADR 0010 as CSS custom properties on `:root` (`--color-brand`, `--color-brand-dark`, ..., `--space-xs` ... `--space-xxl`, `--radius-card`, `--font-family`, `--font-size-item-title`, ...) and (b) the component classes (`.app-header`, `.tabs`, `.tab`, `.card`, `.burger-image`, `.button-primary`, `.button-quantity`, `.message-error`, ...) that use only those properties.
- Components reference class names only: no `style={...}` props and no color, size or font literals in `.tsx` files (AC-S2, checked in review). No `transition` or `animation` declarations (AC-S8).
- No CSS framework, CSS-in-JS or CSS Modules.

### 2. Header and tabs
- `App` renders `<header className="app-header"><h1>Burger Demo</h1></header>` above the existing `<nav>`; the rest of the structure and the tab behaviour are unchanged (AC-S5, AC-T3).
- Icons: `web/src/ui/icons.tsx` exports `RestaurantIcon` and `ReceiptIcon`, each an inline `<svg viewBox="0 -960 960 960" aria-hidden="true" focusable="false" data-icon="restaurant|receipt">` with the Material Symbols path from ADR 0010 section 6 and `fill="currentColor"`, so the tab color tokens apply. Each tab button renders its icon followed by its text label; the button's accessible name stays "Menu" / "My orders" (AC-T2).
- **No icon package.**

### 3. Burger images
- `web/src/api/client.ts` exports `imageUrl(imagePath: string): string`, the only place that turns an `imagePath` into a URL. It returns the path unchanged: like `/api/v1`, it is resolved by the browser against the page's own origin (AC-V1), so the client has no host name and no burger-to-image mapping.
- `web/vite.config.ts` gets a second proxy rule `"/images": "http://localhost:3000"` next to `/api` (Vite's `preview` uses the same proxy). `web/` has no `public/images` folder, so nothing shadows the rule.
- `web/src/api/types.ts`: `MenuItem` gets `imagePath?: string` (optional, mirrors the contract, ADR 0009).
- `web/src/menu/BurgerImage.tsx`: a `<div className="burger-image">` (the `placeholder` box, fixed height from the tokens) containing `<img src={imageUrl(item.imagePath)} alt={item.name}>` when `item.imagePath` is present. When `imagePath` is missing, only the box is rendered (no `img`, no request), with `role="img"` and `aria-label` = burger name so the name is still announced (AC-V6). The `img` has class `is-loading` until its `load` event, which removes it; after an `error` event it keeps `is-loading`. `.burger-image img.is-loading { opacity: 0 }`, so the box is what shows while loading and on failure, and the browser's broken-image icon never shows (AC-V3). Name, description, price and quantity controls do not depend on the image state.
- `MenuPage` renders `BurgerImage` as the first element of each burger card (`<li className="card">`); `OrdersPage` renders each order as `<li className="card">` without images (AC-V5).

### 4. Tests (Vitest + jsdom + Testing Library, ADR 0008)
- `imageUrl` returns `/images/classic.jpg` for `/images/classic.jpg`.
- Menu: each burger has an `img` with `alt` = name and `src` ending in its `imagePath` (AC-V1, AC-V6); no image on My orders (AC-V5).
- Placeholder (AC-V3): before `load`, after `fireEvent.load` and after `fireEvent.error`, the `.burger-image` box is present, the `img` has / does not have / has `is-loading`, and name, description, price and the +/- buttons are present and work after an error; for an item without `imagePath`, the `.burger-image` box is present, no `img` element is rendered, and name, description, price and the +/- buttons are present and work.
- Tabs: each tab button contains an `svg[data-icon]` with `restaurant` / `receipt`, the two differ, labels are exactly "Menu" and "My orders", switching works (AC-T1 to AC-T3).
- Header "Burger Demo" is present on both screens (AC-S1); each burger and each order is an element with class `card` (AC-S4).
- Existing fixtures in `web/src/test/fixtures.ts` get `imagePath` (one fixture item may omit it for the missing case); all existing tests keep passing (AC-X2).
- jsdom does not apply CSS, so colors, sizes and disabled appearance are checked by cto review against the design reference and by qa in Chrome (AC-S3, AC-S5, AC-Q5).

## Amendment A (2026-12-09): square box, whole image visible
Status: Accepted
Accepted-by: owner, 2026-12-09, relayed by ceo: "5. Yes, code review plus my check by eye in Chrome." "ADR 0009, 0010, 0011 and 0012 amendments accepted."

Follows ADR 0010 Amendment A (Accepted) and the owner's request of 2026-12-09 quoted in ADR 0009 Amendment C ("show each image in a square box (aspect ratio 1:1), so the whole image is visible, with nothing cut off. The same on web and Android.").

Facts in `web/` on `main` @ ae56d6c: `web/src/theme.css` defines `--size-image-height: 160px`; `.burger-image` has `width: 100%; height: var(--size-image-height)`; `.burger-image img` has `width: 100%; height: 100%; object-fit: cover`. No `.tsx` file and no test references the height, `object-fit` or `--size-image-height` (jsdom applies no CSS).

WA1. `web/src/theme.css` only:
- `--size-image-height: 160px` is replaced by `--size-image-max-size: 320px` (token `imageMaxSize`).
- `.burger-image`: `width: 100%; max-width: var(--size-image-max-size); aspect-ratio: 1 / 1;` and `margin: 0 auto var(--space-m);` (centered, margin below `m`); the `height` declaration is removed; `position`, `box-sizing`, `overflow: hidden`, `border-radius` and `background` stay. `aspect-ratio` is supported by the target browser (latest desktop Chrome, AC-X3).
- `.burger-image img`: `object-fit: contain` instead of `cover` (`width: 100%; height: 100%; display: block` stay; `contain` centers the image by default).
- `.burger-image img.is-loading { opacity: 0 }` is unchanged.

WA2. No change to `BurgerImage.tsx`, `MenuPage.tsx`, `client.ts`, `types.ts`, `vite.config.ts` or any test file. The box element, its class, the `is-loading` behaviour, the missing-`imagePath` branch and the alt text stay as in section 3.

WA3. Tests: **no existing web test changes**, and none needs to: `web/src/visualPolish.test.tsx` checks only the presence of `.burger-image`, the `img`, its `alt`/`src` and the `is-loading` class. No new automated test: jsdom does not apply CSS, so the square box, the 320 cap and `contain` are checked by cto review of `theme.css` against the design reference and by the owner's check by eye in Chrome (owner, 2026-12-09: "5. Yes, code review plus my check by eye in Chrome.").

## Amendment B (2026-12-09): responsive menu grid, full-width image, header padding
Status: Accepted
Accepted-by: owner, 2026-12-09, relayed by ceo: "All recommended, and for decision 4: the cart and Place order bar widen with the new 1200 px column, so they line up with the grid. Summary of my choices: 1. Breakpoints: 1 per row below 600 px, 2 from 600 to 1023 px, 3 from 1024 px. 2. Drop the 320 px cap on web; keep it on Android. 3. The grid stops growing at 1200 px, centred. 4. The cart and Place order bar widen with the 1200 px column. 5. My orders stays one card per row, 720 px, centred. 6. 16 px gap; cards in a row have the same height, with + / − along the bottom. 7. The "Burger Demo" title lines up with the left edge of the cards. 8. Tests as proposed; a test that breaks only because of the new layout may be changed and must be listed in the report. 9. A no-title-bar theme in the Android manifest; no enableEdgeToEdge(). 10. Yes, 2 more cards, BRG-018 and BRG-019, in parallel. Spec 0002 amendment, ADR 0010 Amendment B, ADR 0011 Amendment B, ADR 0012 Amendment B and design reference change P2 accepted."
Correction 2026-12-09: quote corrected to the owner's exact wording (the ceo had relayed "and" instead of the comma between "ADR 0011 Amendment B" and "ADR 0012 Amendment B").

Implements ADR 0010 Amendment B (Accepted) for the owner's request of 2026-12-09 quoted there, with the values the owner chose (all as recommended): breakpoints 600 / 1024, no image cap on web, column max 1200 px centered, cart and Place order area widening with the 1200 px column (ADR 0010 B2a), My orders list 720 px centered, gap 16 px, equal-height cards with the quantity row at the bottom, header title aligned with the cards.

Facts in `web/` on `main` @ cb68c94: `MenuPage.tsx:15` and `OrdersPage.tsx:13` both render `<ul className="card-list">` (flex column, gap and padding `l`, `theme.css:119-126`); `.content` is capped at 720 px (`theme.css:83-86`); `.burger-image` has `max-width: var(--size-image-max-size)` and `margin: 0 auto var(--space-m)` (`theme.css:162-172`); `.app-header` has `padding: 0 var(--space-l)` (`theme.css:72`). No web test refers to `card-list`, `content`, the header padding or any layout value.

WB1. `web/src/theme.css`:
- `:root`: add `--size-grid-max-width: 1200px`; remove `--size-image-max-size` (no longer used on web); `--size-content-max-width: 720px` stays.
- `.content`: `max-width: var(--size-grid-max-width)` (still `margin: 0 auto`). This one change widens everything inside `<main className="content">` to the 1200 px column: the tabs, the menu grid, and the cart and Place order area (owner's decision 4, ADR 0010 B2a).
- Cart and Place order area: `.actions` (Place order button and confirmation, `MenuPage.tsx:49-58`) and `.message-error` (Retry after a failed placement, `MenuPage.tsx:59`) are **not changed**: they are direct children of `.content` below the grid, so they now span the 1200 px column, and their horizontal padding `var(--space-l)` (`theme.css:229`, `theme.css:235`) equals the grid's `.card-list` padding, so their left edge lines up with the first grid column. `.actions` keeps `align-items: flex-start`, so the Place order button keeps its own width and sits left-aligned under the first column. The cart itself is the `.quantity-row` in each card (no separate cart element exists on web).
- New `.menu-grid`: `display: grid; grid-template-columns: minmax(0, 1fr);` (gap and padding come from `.card-list`, `display: grid` overrides its flex); `@media (min-width: 600px) { .menu-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }` and `@media (min-width: 1024px) { ... repeat(3, minmax(0, 1fr)) ... }`. The two `@media` literals are the breakpoint tokens (CSS variables do not work in media queries).
- Equal-height cards with the stepper at the bottom: `.menu-grid .card { display: flex; flex-direction: column; }` and `.menu-grid .quantity-row { margin-top: auto; }`.
- My orders keeps 720: `.card-list:not(.menu-grid) { max-width: var(--size-content-max-width); margin: 0 auto; box-sizing: border-box; }` (or an equivalent selector on the orders list only). The My orders messages (loading, "No orders yet", error with Retry) are not in the list and follow the 1200 px column like the other `.message` / `.message-error` blocks; they are never shown together with the order list.
- `.burger-image`: remove `max-width`; margin becomes `0 0 var(--space-m)`; `width: 100%`, `aspect-ratio: 1 / 1`, `overflow`, radius and background stay. `.burger-image img` (`object-fit: contain`) and `.is-loading` are unchanged.
- `.app-header`: `padding: 0 max(var(--space-l), calc((100% - var(--size-grid-max-width)) / 2 + var(--space-l)));` so the title lines up with the cards' left edge (both the header and `.content` are measured against the body width). Height, color, full-width background and the `h1` rule stay.
- No `transition` or `animation` (AC-S8).

WB2. `web/src/menu/MenuPage.tsx`: the list becomes `<ul className="card-list menu-grid">`; nothing else changes. No change to `App.tsx`, `BurgerImage.tsx`, `OrdersPage.tsx`, `client.ts`, `types.ts`, `vite.config.ts` or `index.html` (it already has `<meta name="viewport" content="width=device-width, initial-scale=1.0">`, needed for the mobile layout).

WB3. Tests (Vitest + jsdom, ADR 0008):
- jsdom applies no CSS and has no layout, so column counts, widths, the square box and header padding cannot be measured. **No existing test change is expected.** Rule (owner's decision 8, verbatim: "a test that breaks only because of the new layout may be changed and must be listed in the report."): an existing test that fails only because of the new layout (for example the extra `menu-grid` class on the Menu list) may be changed, only as far as needed for that cause; every changed and every new test is listed in the dev REPORT by file and test name, with the reason. A test that fails for any other reason is a defect, not a test change.
- One new test in `web/src/visualPolish.test.tsx`: the Menu list (the `ul` that contains the burger cards) has class `menu-grid`, and the My orders list does not (the structural hook the CSS relies on).
- Column counts at each breakpoint, the full-width square image, the 1200 px cap, the Place order area lining up with the grid and the header alignment are checked by cto review of `theme.css` against the design reference and by the owner by eye in Chrome at three window widths (for example 390, 800 and 1280 px, with DevTools device mode).
- No browser test tool (Playwright, Cypress) is added: it would be a new dependency and a new ADR for one CSS change.

WB4. No new dependency; `package-lock.json` unchanged; no backend or contract change.

## Alternatives Considered
- **Icons**
  - **Inline SVG with the vendored Material Symbols path (chosen).** Pros: no dependency; same glyph as Android; `currentColor` theming; trivial to test. Cons: two path strings copied by hand (provenance recorded in `docs/assets/LICENSES.md`).
  - **`@material-symbols/svg-400` 0.50.0 (Apache-2.0) as a dependency.** Pros: icons from a versioned package. Cons: 23 679 files / 13 MB unpacked for two icons; importing an SVG as a component needs an extra Vite plugin (`vite-plugin-svgr`) or `?raw` + `dangerouslySetInnerHTML`.
  - **`@mui/icons-material` 9.6.0 (MIT).** Pros: React components. Cons: peer dependency on `@mui/material` and its styling engine.
  - **`material-symbols` icon font (Apache-2.0).** Cons: a bundled font, which AC-S7 forbids.
- **Styling**
  - **One plain CSS file with custom properties (chosen).** Pros: no dependency; tokens map 1:1 to the design reference; Vite supports CSS imports. Cons: global class names (acceptable for a two-screen app).
  - **CSS Modules.** Pros: scoped names. Cons: tokens still need a global file; more files.
  - **Tailwind CSS or CSS-in-JS.** Pros: popular. Cons: new dependencies and build configuration; Tailwind spreads literals through the markup, against AC-S2.
- **Image URL**
  - **Same-origin relative path through a new `/images` proxy rule (chosen).** Pros: identical to how the API is reached today; no host in the code. Cons: one more proxy line.
  - **Absolute `http://localhost:3000` + `imagePath`.** Pros: no proxy. Cons: a hard-coded host in the client; differs from the API approach.
- **Placeholder**
  - **Box always behind the image, image transparent until loaded (chosen).** Pros: one element tree for all states; no layout shift; no broken-image icon. Cons: none significant.
  - **Render the placeholder only while loading/failed and swap in the image.** Pros: explicit states. Cons: the `img` must still be in the DOM to load, so it needs hiding anyway.

## Consequences
- New files `web/src/theme.css`, `web/src/ui/icons.tsx`, `web/src/menu/BurgerImage.tsx`; changes to `App.tsx`, `MenuPage.tsx`, `OrdersPage.tsx`, `ui/ErrorMessage.tsx`, `api/types.ts`, `api/client.ts`, `vite.config.ts`, `main.tsx` and test fixtures.
- No new npm dependency; `package-lock.json` is not changed by the web card.
- Running the web client against the backend now needs the backend card's `/images/` route for images; without it the placeholders show and everything else works.

## Recommendation
Accept: one `theme.css` with ADR 0010 tokens and classes, inline SVG Material Symbols icons without a package, `imageUrl()` returning the same-origin path with a new `/images` proxy rule, and a placeholder box behind a transparent-until-loaded image.

## Decision requested from owner
1. Accept no icon package on web (vendored Apache-2.0 SVG paths) instead of an npm icon package?
2. Accept a plain CSS file with custom properties (no CSS framework)?

Owner's answers (2026-12-08, relayed by ceo, verbatim):
- "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009." (answers 1 and 2: accepted).
- "imagePath: optional, so main never has broken Android tests. Clients show the placeholder when it's missing." Section 3 and the tests in section 4 were changed accordingly before acceptance.
- "Web content column centered, up to 720 px, header full width: OK." (ADR 0010 section 5, implemented in `theme.css`).

## Decision requested from owner (Amendment A, 2026-12-09)
1. Accept the web change in `theme.css` only (`--size-image-max-size: 320px`, `aspect-ratio: 1 / 1`, centered, `object-fit: contain`), with no change to components or tests and the square box verified by review and qa in Chrome?

Owner's answer (2026-12-09, relayed by ceo, verbatim): "5. Yes, code review plus my check by eye in Chrome." and "ADR 0009, 0010, 0011 and 0012 amendments accepted."

## Decision requested from owner (Amendment B, 2026-12-09)
1. Accept the web implementation: CSS grid with `@media` breakpoints in `theme.css`, one extra class `menu-grid` in `MenuPage.tsx`, the image box at 100% of the card content width (no cap, square, `object-fit: contain`), the header padding rule, and My orders kept at 720 px (values follow the owner's answers to ADR 0010 Amendment B decisions 1 to 7)?
2. Tests: accept no change to existing web tests, one new structural test (`menu-grid` on the Menu list only), and verification of the layout by cto review plus the owner's check by eye in Chrome at three window widths (no browser test tool added)?

Owner's answers (2026-12-09, relayed by ceo, verbatim; full text in the Accepted-by line of Amendment B):
- On 1: "All recommended, and for decision 4: the cart and Place order bar widen with the new 1200 px column, so they line up with the grid." (WB1: `.content` at 1200 px; `.actions` and `.message-error` unchanged and aligned with the grid).
- On 2: "8. Tests as proposed; a test that breaks only because of the new layout may be changed and must be listed in the report." (WB3).
- "Spec 0002 amendment, ADR 0010 Amendment B, ADR 0011 Amendment B, ADR 0012 Amendment B and design reference change P2 accepted."
