Status: Accepted
Accepted-by: owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."
Amended (Amendment A, square uncropped image box, Accepted): owner, 2026-12-09, see the section "Amendment A" and its Accepted-by line. Section 4 (`imageHeight`) and the "Burger image" item of section 5 are replaced by A1 and A2.
Amended (Amendment B, web responsive menu grid and header padding, Accepted): owner, 2026-12-09, see the section "Amendment B" and its Accepted-by line. On web, section 4 gains B1, section 5 gains B2, B2a and B4, and A2's width rule is replaced by B3; Android keeps sections 4 and 5 as amended by A1 and A2.
Amended (Amendment C, web price badge, Accepted): owner, 2026-12-10, see the section "Amendment C" and its Accepted-by line. On web, sections 2, 3 and 4 gain the tokens of C1 and section 5 gains the price badge of C2, which replaces the price line in the web burger card; Android keeps sections 2 to 5 as amended by A and B.

# 0010 Design reference: palette, typography, spacing, cards, header and tab icons

Date: 2026-12-08
Spec: docs/specs/0002-visual-polish.md (AC-S1 to AC-S9, AC-T1, AC-T2, AC-T4, AC-V3, AC-Q5)
Related: ADR 0004 (Android UI), ADR 0008 (web UI), ADR 0009 (provenance file), ADR 0011 (web implementation), ADR 0012 (Android implementation)

## Context
Spec 0002 asks for one design reference document that defines the palette, typography, spacing and card style for both clients (AC-S9), the same named colors with the same values on web and Android, with a warm orange brand color proposed by the cto (AC-S3), system fonts only (AC-S7), a text header "Burger Demo" on every screen (AC-S1), cards for burgers and orders (AC-S4), visibly disabled buttons (AC-Q5), Material restaurant and receipt icons on the tabs (AC-T1), a neutral image placeholder (AC-V3), static styling only (AC-S8), and an unchanged layout and order of elements (AC-S5).

Today neither client has a theme: web has no stylesheet; Android uses the default `MaterialTheme` and per-screen `dp` literals.

## Decision

### 1. The document
- The design reference is **`docs/design/design-reference.md`**, the only document that defines visual values. It contains exactly the tokens and rules in sections 2 to 7 below. It is written by the cto on branch `0002-visual-polish-design` together with the contract, after this ADR is accepted, and reaches `main` in the design PR.
- Later changes to the reference are material decisions for the owner (Ground Rule 3); the clients follow it.
- Each client maps the tokens to one central definition (web: ADR 0011; Android: ADR 0012) using the **same token names** in camelCase (web CSS custom properties use the kebab-case form, e.g. `brandDark` -> `--color-brand-dark`).

### 2. Palette (sRGB hex, identical on both clients)
| Token | Value | Used for |
|---|---|---|
| `brand` | `#E8590C` | header background; selected tab icon and label |
| `brandDark` | `#C2410C` | filled buttons (Place order, Retry); outlined quantity button border and symbol; selected tab indicator border on web |
| `brandSubtle` | `#FFE8D6` | Android selected tab indicator pill |
| `onBrand` | `#FFFFFF` | text and icons on `brand` and `brandDark` |
| `background` | `#FFF8F0` | screen background |
| `surface` | `#FFFFFF` | cards, bottom/tab bar |
| `border` | `#E7D9CC` | card border, dividers |
| `textPrimary` | `#2B2118` | names, prices, body text |
| `textSecondary` | `#6B5E53` | descriptions, unselected tab icon and label |
| `placeholder` | `#EDE4DA` | image placeholder box |
| `disabledContainer` | `#E5E0DB` | disabled button background and border |
| `disabledContent` | `#9A9088` | disabled button text |
| `error` | `#B3261E` | "Something went wrong" text |

Contrast (WCAG, informational only; accessibility beyond AC-V6 is out of scope): `onBrand` on `brandDark` 5.2:1 (button labels, normal text); `onBrand` on `brand` 3.6:1 (header title, large bold text only); `textPrimary` and `textSecondary` on `surface` both above 4.5:1.

### 3. Typography (system fonts only, nothing downloaded or bundled)
- Web font stack: `system-ui, -apple-system, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif`. Android: `FontFamily.Default` (the platform font).
| Token | Size (web px = Android sp) | Weight | Used for |
|---|---|---|---|
| `headerTitle` | 20 | 700 | "Burger Demo" |
| `itemTitle` | 18 | 600 | burger name |
| `body` | 16 | 400 | order lines, order status, quantity value, messages, confirmation |
| `bodySecondary` | 14 | 400 | burger description |
| `price` | 16 | 600 | price, order total |
| `label` | 16 | 600 | button labels |
| `tabLabel` | 12 | 500 | tab labels |
Line height 1.4 on web; Android uses the Material 3 defaults for the mapped styles (ADR 0012).

### 4. Spacing, shape and sizes (web px = Android dp)
- Spacing scale: `xs` 4, `s` 8, `m` 12, `l` 16, `xl` 24, `xxl` 32. No other spacing value is used.
- Corner radius: `radiusCard` 12, `radiusControl` 8, `radiusImage` 8.
- Sizes: `headerHeight` 56, `imageHeight` 160, `quantityButton` 40 (square), `buttonHeight` 48, `iconSize` 24, `contentMaxWidth` 720 (web only).
- Border width: 1.

### 5. Components
- **Header** (AC-S1): full-width bar at the top of every screen, height `headerHeight`, background `brand`, text "Burger Demo" in `headerTitle`, color `onBrand`, horizontal padding `l`, vertically centered. Text only, no logo, no actions.
- **Card** (AC-S4): background `surface`, 1 `border` border, radius `radiusCard`, padding `l`, no shadow or elevation; cards stacked with gap `l`; list padding `l`. A burger card shows, top to bottom: image, name, description, price, quantity row (image added above the existing elements, AC-S5). An order card shows its existing elements in their existing order.
- **Burger image**: full card width, height `imageHeight`, center-crop, radius `radiusImage`, margin below `m`. A `placeholder` box of the same size is always drawn behind the image; the image is shown over it only once loaded, so the box is what the user sees while loading, on failure and when the menu item has no `imagePath` (optional field, ADR 0009) (AC-V3). Alt text / content description = burger name (AC-V6).
- **Buttons**: filled buttons (Place order, Retry): background `brandDark`, text `onBrand`, `label`, height `buttonHeight`, radius `radiusControl`, horizontal padding `xl`. Quantity buttons (- and +): `quantityButton` square, `surface` background, 1 `brandDark` border, symbol `brandDark`, radius `radiusControl`; quantity value between them in `body`, gap `s`. **Disabled** (all buttons): background `disabledContainer`, border `disabledContainer`, text `disabledContent` (AC-Q5).
- **Tabs** (AC-T1, AC-T2): each tab shows its icon (`iconSize`) above or beside its text label "Menu" / "My orders"; selected: icon and label `brand`; unselected: `textSecondary`. Position of the tab bar is unchanged (Android: bottom navigation bar; web: tab buttons under the header, where they are today).
- **Messages**: error text in `error`, other messages in `textPrimary`, using `body`.
- **Screen**: background `background`. On web the content column (tabs and screen body) is centered with max width `contentMaxWidth`; the header spans the full width.
- **No animations or transitions** (AC-S8): web sets no CSS `transition`/`animation`; Android adds no animation APIs (Material 3 component defaults such as the ripple are left as they are).

### 6. Icons (AC-T1, AC-T4)
- Source: **Material Symbols, Outlined style, weight 400, fill 0, optical size 24** by Google, license **Apache-2.0**, taken from npm package `@material-symbols/svg-400` 0.50.0 (files `outlined/restaurant.svg` and `outlined/receipt.svg`, viewBox `0 -960 960 960`; checked on 2026-12-08), upstream https://github.com/google/material-design-icons.
- Menu tab: `restaurant`; My orders tab: `receipt` (two different icons, AC-T2).
- Both clients embed the same two path strings (web as inline SVG, Android as vector drawables; ADRs 0011 and 0012); no icon font is used (an icon font would be a downloaded or bundled font, AC-S7).
- The icons are decorative next to their text labels (no separate alt text).
- Rows in `docs/assets/LICENSES.md` (ADR 0009 section 5): source URL `https://github.com/google/material-design-icons`, author Google, license Apache-2.0.

### 7. Text
No UI text changes except the header "Burger Demo" (AC-S1) and the Place order button label while sending (ADR 0013). On Android the header reuses the existing `app_name` string resource.

## Amendment A (2026-12-09): square box, whole image visible
Status: Accepted
Accepted-by: owner, 2026-12-09, relayed by ceo: "4. Yes, as wide as the card, capped at 320, centred." "ADR 0009, 0010, 0011 and 0012 amendments accepted."

Owner's request, 2026-12-09, relayed by ceo, verbatim (full text in ADR 0009 Amendment C): "ADR 0010: show each image in a square box (aspect ratio 1:1), so the whole image is visible, with nothing cut off. The same on web and Android."

Facts (from the design reference and the merged clients, `main` @ ae56d6c):
- Web card content width in the 720 px column: 720 - 2 x 16 (list padding `l`) - 2 x 16 (card padding `l`) - 2 x 1 (border) = **654 px**.
- Android card content width: screen width - 66 dp. 360 dp phone: **294 dp**; the project emulator `Medium_Phone_API_37.0` (about 411 dp): **345 dp**; Robolectric's default test screen (320 dp): **254 dp**.
- Today: `imageHeight` 160, full card width, center-crop (web `object-fit: cover` in `web/src/theme.css` `.burger-image img`; Android `ContentScale.Crop` in `ui/menu/BurgerImage.kt`).

A1. Tokens (section 4): `imageHeight` 160 is **removed**; new size token **`imageMaxSize` 320** (web px = Android dp; web `--size-image-max-size`, Android `Sizes.imageMaxSize`). No other token changes; no new color.

A2. Burger image (replaces the "Burger image" item of section 5):
- The image box is **square (aspect ratio 1:1)**: its width is the card content width, capped at `imageMaxSize`; its height equals its width. It is **centered horizontally** in the card. Radius `radiusImage`, margin below `m`, background `placeholder` (unchanged).
- The image is scaled to **fit inside the box without cropping** (web `object-fit: contain`; Android `ContentScale.Fit`), centered. With the 800x800 files (ADR 0009 Amendment C) it fills the box exactly; an image that is not square would show the `placeholder` color in the free space, and nothing is ever cut off.
- Resulting box size: web 320 x 320 (654 px available, capped); 360 dp phone 294 x 294; 411 dp emulator 320 x 320 (345 available, capped). Burger cards become up to 160 px/dp taller than today.
- Everything else is unchanged: the placeholder box is always drawn behind the image and is what shows while loading, on failure and without `imagePath`; alt text / content description = burger name; name, description, price and quantity controls never depend on the image state; burger card order image, name, description, price, quantity row; no images on My orders; same rules on web and Android.

A3. `docs/design/design-reference.md` gets the same change in sections 4 and 5.4 (change P1, applied on 2026-12-09 after acceptance).

Alternatives for Amendment A (box size; the 1:1 ratio and "whole image visible" are the owner's):
- **Card content width capped at 320, centered (chosen by the owner).** Pros: fills a small phone (294 dp) edge to edge; on web and wider phones the image stays a reasonable size; one rule for both clients. Cons: on web the 320 px image leaves about 167 px of card on each side.
- **Capped at 320, aligned left.** Pros: lines up with the left-aligned text. Cons: unbalanced on web (334 px empty on the right).
- **Full card width, no cap.** Pros: simplest rule, biggest image. Cons: 654 x 654 px on web, so each burger card is about 900 px tall and only about one burger fits on a laptop screen.
- **Fixed 240 x 240.** Pros: compact menu. Cons: does not fill a 360 dp phone (54 dp gap), smaller pictures everywhere.
- **Square thumbnail left of the text.** Pros: compact. Cons: on a 360 dp phone the text and stepper share about 150 dp; changes the element order (AC-S5).

## Amendment B (2026-12-09): web responsive menu grid, image fills the card, header padding
Status: Accepted
Accepted-by: owner, 2026-12-09, relayed by ceo: "All recommended, and for decision 4: the cart and Place order bar widen with the new 1200 px column, so they line up with the grid. Summary of my choices: 1. Breakpoints: 1 per row below 600 px, 2 from 600 to 1023 px, 3 from 1024 px. 2. Drop the 320 px cap on web; keep it on Android. 3. The grid stops growing at 1200 px, centred. 4. The cart and Place order bar widen with the 1200 px column. 5. My orders stays one card per row, 720 px, centred. 6. 16 px gap; cards in a row have the same height, with + / − along the bottom. 7. The "Burger Demo" title lines up with the left edge of the cards. 8. Tests as proposed; a test that breaks only because of the new layout may be changed and must be listed in the report. 9. A no-title-bar theme in the Android manifest; no enableEdgeToEdge(). 10. Yes, 2 more cards, BRG-018 and BRG-019, in parallel. Spec 0002 amendment, ADR 0010 Amendment B, ADR 0011 Amendment B, ADR 0012 Amendment B and design reference change P2 accepted."
Correction 2026-12-09: quote corrected to the owner's exact wording (the ceo had relayed "and" instead of the comma between "ADR 0011 Amendment B" and "ADR 0012 Amendment B").

Owner's request, 2026-12-09, relayed by ceo, verbatim: "Web menu layout: the image is centred in a wide card with empty space on both sides, which I don't like. Change the web menu to a responsive grid of cards: 3 per row on desktop, 2 on tablet, 1 on mobile. Each card's square image fills the card's width, with nothing cut off. Android stays one card per row. Also add left and right padding to the "Burger Demo" header text on web; it currently touches the edge."

Facts (`main` @ cb68c94):
- Web content column: max width `contentMaxWidth` 720 (`web/src/theme.css:83-86`). With 3 cards per row inside 720 px, each image would be about (720 - 2 x 16 - 2 x 16) / 3 - 2 x 16 - 2 = **185 px**, smaller than today's 320; a 3-column grid needs a wider column.
- Web header: `.app-header` already has `padding: 0 var(--space-l)` = 16 px left and right (`web/src/theme.css:72`). In the code the text does not touch the window edge; it sits 16 px from the window edge while the cards start at the centered column, so on a wide screen the title looks stuck to the left edge, far from the content.
- Android: one card per row, image box square, capped at 320 dp, centered (Amendment A); not changed by this request.

Values marked (D n) answer the owner's decision n below (all chosen as recommended); the alternatives are listed there. The owner also decided the width of the web cart and Place order area (pm question 6), recorded in B2a.

B1. Tokens (section 4; all web only, Android unchanged):
- New `gridMaxWidth` **1200** (D3): max width of the web content column (header text alignment, tabs, menu grid, cart and Place order area, messages), centered. Web `--size-grid-max-width`.
- `contentMaxWidth` 720 stays, used only for the My orders list (D4).
- New `breakpointTablet` **600** and `breakpointDesktop` **1024** (D1), viewport widths in px. CSS custom properties cannot be used in `@media`, so these two values appear as literals only in the two `@media` rules of `web/src/theme.css` (still the one central definition).
- `imageMaxSize` 320 becomes **Android only** (D2).
- Grid gap: `l` 16 in both directions (D5); no new spacing value.

B2. Menu grid (new item in section 5, web only):
- The burger cards form a grid of equal-width columns: **1** column below `breakpointTablet`, **2** from `breakpointTablet` to below `breakpointDesktop`, **3** from `breakpointDesktop` up. Gap `l`, list padding `l` (unchanged). Five burgers fill rows 1 / 2+2+1 / 3+2; the last row is left-aligned, its cards keep the column width.
- Cards in one row have equal height; inside a card the order of elements is unchanged (image, name, description, price, quantity row) and the quantity row sits at the bottom of the card, so steppers line up across a row (D6).
- Android: one card per row, unchanged.

B2a. Cart and Place order area (web, owner's decision 4): on web the cart is the quantity row inside each burger card (there is no separate cart summary), and the Place order area is the block below the grid with the Place order button and the order confirmation, followed by the "Something went wrong" message with Retry when placing fails. This area **widens with the `gridMaxWidth` column** (1200 px max, centered), the same column as the grid, and keeps its horizontal padding `l`, equal to the grid's list padding, so its left edge lines up with the left edge of the first grid column at every window width. Its content keeps its current style and order: the Place order button keeps its own width (it is not stretched) and stays left-aligned, now directly under the first column. My orders is not affected (B1, D4).

B3. Burger image (web; replaces A2's width rule on web only):
- The square box is **as wide as the card content, with no cap**, height = width; radius `radiusImage`, margin below `m`, `placeholder` background, image scaled to fit (`object-fit: contain`), nothing cut off. All other A2 rules stay (placeholder behind the image, alt text, independence of name/price/controls).
- Resulting web box sizes (window width, scrollbar ignored): mobile 390 px about 324; tablet 600 to 1023 px about 242 to 453; desktop 1024 px about 286, 1200 px and wider about 344 (the column stops growing at `gridMaxWidth`).
- Android keeps A2 exactly (capped at `imageMaxSize` 320, centered).

B4. Header (section 5 "Header", web only): the orange bar stays full width and 56 px high; the title text is aligned with the left edge of the cards: horizontal padding = the larger of `l` and ((window width - `gridMaxWidth`) / 2 + `l`) (D7). Up to a 1200 px window this is 16 px, as today; at 1920 px it is 376 px. Android header unchanged.

B5. `docs/design/design-reference.md` gets the same change in sections 1, 4, 5.1, 5.2, 5.3 and 5.4 (change P2, applied on 2026-12-09 after acceptance, as with P1).

B6. Tests (owner's decision 8): as proposed in ADR 0011 Amendment B (web) and ADR 0012 Amendment B (Android); a test that breaks only because of the new layout may be changed, and every such change is listed in the dev REPORT.

Alternatives for Amendment B: see "Decision requested from owner (Amendment B)".

## Amendment C (2026-12-10): web price badge on the burger image
Status: Accepted
Accepted-by: owner, 2026-12-10, relayed by ceo: "Accepted, have the cto set both amendments to Accepted"
Spec: docs/specs/0003-web-price-badge.md (Approved; AC-B1 to AC-B8, assumptions A2, A6, A7, A9, A11)

Owner's words (spec 0003, 2026-12-10, verbatim): A2 "Follows the existing design reference; the cto updates it if a new style is needed." A3 "No animation, no hover effect." A6 (look, from the owner's idea): rounded pill, brand orange background, white bold text, e.g. "₪42"; same badge size on all cards; it never covers more than the corner of the photo; the price line under the description is removed.

Facts (`main` @ cde7a7c):
- The reference has the colors (`brand` `#E8590C`, `onBrand` `#FFFFFF`, section 2) but no pill radius, no badge size and no badge text style.
- `onBrand` on `brand` is 3.6:1; section 2 limits that pair to "large bold text only" (today the 20 px / 700 header title). WCAG "large" bold text starts at 14 pt bold = 18.67 px. The existing `price` style (16 / 600) on `brand` would break that rule.
- Seed prices are ₪42, ₪58, ₪48, ₪50, ₪44 (`backend/src/menu/seed-data.ts`); `formatPrice` gives "₪" + agorot / 100.
- Web image box sizes (B3): smallest about 242 px (600 px window, 2 columns), 254 px at a 320 px window, about 324 px at 390 px, 286 to 344 px on desktop.

C1. Tokens (all web only; Android unchanged, it keeps the price line):
- Typography: new **`priceBadge` 20 / 700** (`--font-size-price-badge`, `--font-weight-price-badge`). Same size and weight as `headerTitle`, so the badge is "large bold text" and the `onBrand` on `brand` pair stays within section 2's rule; digits are tabular so every two-digit price has the same width.
- Sizes: new **`priceBadgeHeight` 32** (`--size-price-badge-height`) and **`priceBadgeMinWidth` 72** (`--size-price-badge-min-width`). 72 fits any price up to three digits ("₪142") with padding `m` on each side, so with today's prices every badge is exactly 72 x 32. A longer price (for example "₪42.5") makes the badge wider, never cut off.
- Radius: new **`radiusPill` 16** (`--radius-pill`), half of `priceBadgeHeight`, giving round ends.
- Spacing: padding `0 m` (12) left and right; inset `s` (8) from the top and right edges of the image box. No new spacing value.
- Colors: none new. `brand` gains "web price badge background"; `onBrand` (text on `brand`) already covers the text. The contrast note becomes "`onBrand` on `brand` 3.6:1 (header title and web price badge, large bold text only)".
- `price` (16 / 600) stays for the order total (web and Android) and the Android burger price.

C2. Price badge (new component rule, web only):
- Each burger card on the Menu shows its price (`formatPrice(item.price)`, unchanged) once, in a pill in the top-right corner of the image box: background `brand`, text `onBrand` in `priceBadge`, height `priceBadgeHeight`, minimum width `priceBadgeMinWidth`, horizontal padding `m`, radius `radiusPill`, text centered and on one line, inset `s` from the box's top and right edges, no border, no shadow, no transition, animation or hover style (5.8).
- Its size comes only from the tokens, never from the card or image width, so all badges look the same at 1, 2 and 3 columns (AC-B4). It covers at most 80 x 40 px of the box (inset plus badge): about 33 % of the width and 17 % of the height of the smallest box (242 px), about 25 % / 12 % at 390 px (AC-B5).
- It is drawn above the image box in every image state (loading, loaded, failed, no `imagePath`), independent of the image (A9).
- Burger card on web, top to bottom: image box with the price badge on it, name, description, quantity row; the separate price line is removed (AC-B3). Android burger card unchanged (image, name, description, price, quantity row). Order cards unchanged on both clients.

C3. `docs/design/design-reference.md` gets the same change (change P3, applied on 2026-12-10 after acceptance, as with P1 and P2): Status line; section 2 (`brand` "Used for", contrast note); section 3 (`priceBadge`, and `price` "Used for": order total, Android burger price); section 4 (`radiusPill`, `priceBadgeHeight`, `priceBadgeMinWidth`, all web only); section 5.1 last bullet (the web price badge is an added element on web, and the web price line is removed); section 5.3 (web burger card order); new section 5.4a "Price badge (web)" with C2.

Alternatives for Amendment C (the color pair and the pill shape are fixed by the Approved spec, AC-B2):
- **Badge text 20 / 700, fixed height 32, min width 72 (chosen).** Pros: meets the reference's large-bold rule for `onBrand` on `brand`; equal size on every card; reuses the header's text size, so no new type scale value. Cons: the price text (20) is larger than the burger name (18), so the price stands out more than the name.
- **19 / 700 (just above 18.67).** Pros: closer to the name size. Cons: a new type size used only here; marginal over the threshold, so rounding in some fonts could make it look smaller than the header.
- **16 / 700 or the existing `price` 16 / 600 on `brand`.** Pros: matches today's price size; smaller badge (about 60 x 28). Cons: 3.6:1 for normal-size text, against the reference's rule "large bold text only"; would need the owner to relax that rule.
- **`brandDark` (`#C2410C`) background, 5.2:1, any size.** Cons: the spec fixes `brand` `#E8590C` (AC-B2, A7); would need a spec change.
- **Width from content only (no min width).** Pros: simplest CSS. Cons: badges can differ slightly in width between prices, against "same badge size on all cards" (AC-B4).
- **Badge size as a percentage of the image box.** Cons: depends on the card width, against AC-B4.
- **Pill radius 9999 (the usual CSS trick).** Pros: stays round if the height ever changes. Cons: a value that is not a real size; 16 = height / 2 is exact and mirrors the other radius tokens.

## Alternatives Considered
- **Where the reference lives**
  - **Separate document `docs/design/design-reference.md`, structure and initial values fixed by this ADR (chosen).** Pros: one living source both clients and reviewers check; ADR stays a record of the decision. Cons: a new docs folder not in Project Config; the initial values appear in both this ADR and the document (the document wins after acceptance).
  - **This ADR is the reference.** Pros: no extra file. Cons: an accepted ADR is immutable, so every color tweak needs a superseding ADR.
  - **A shared token file (JSON) generated into CSS and Kotlin.** Pros: values cannot drift. Cons: build tooling on two platforms for 13 colors; drift is caught by review and a manual qa check (AC-S3).
- **Brand color**
  - **`#E8590C` with `#C2410C` for buttons (chosen).** Pros: clearly warm orange; button text meets 4.5:1. Cons: two oranges.
  - **One orange `#E8590C` everywhere.** Pros: simpler. Cons: white button labels at 3.6:1.
  - **Material 3 dynamic color / generated tonal palette.** Pros: full M3 scheme. Cons: dynamic color differs per device, breaking AC-S3; a generated scheme on web needs tooling.
- **Card style**
  - **Border, no elevation (chosen).** Pros: renders identically on web and Android. Cons: flatter look.
  - **Elevation/shadow.** Pros: more depth. Cons: CSS shadow and Android elevation look different.
- **Image placement**
  - **Above the text, full card width, fixed height (chosen).** Pros: fits a phone width without squeezing the stepper; same on both. Cons: taller cards.
  - **Thumbnail left of the text.** Pros: compact. Cons: on a 360 dp phone the name, description and stepper share about 100 dp.
- **Icons**
  - **Vendored Material Symbols path data (chosen).** Pros: same glyph on both clients; no dependency; Apache-2.0. Cons: two hand-copied paths.
  - **Libraries (web icon package, Android `material-icons-extended`).** See ADRs 0011 and 0012.

## Consequences
- New file `docs/design/design-reference.md` in the design PR (new folder `docs/design/`, not in the Project Config layout table; the owner chose to skip adding it for now, and adding it later is a `PROCESS:` change).
- Web and Android cards implement the tokens in one place each and are reviewed against the document; qa compares both clients side by side (AC-S3, AC-S5, manual).
- The web content column becomes centered with max width 720 px; the order of elements is unchanged.

## Recommendation
Accept the palette, typography, spacing, component rules and icon source above, with `docs/design/design-reference.md` as the single design reference.

## Decision requested from owner
1. Accept the palette, in particular brand `#E8590C` (header, selected tab) and `#C2410C` (buttons)?
2. Accept borders without shadows for cards, and images above the text at full card width, 160 high?
3. Accept the web content column centered at max width 720 px (the header stays full width)?
4. Accept Material Symbols Outlined (Apache-2.0) `restaurant` and `receipt`, embedded as path data on both clients?

Owner's answers (2026-12-08, relayed by ceo, verbatim):
- "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009." (answers 1, 2 and 4: accepted).
- On 3: "Web content column centered, up to 720 px, header full width: OK."
- "3 cards, with the design reference in the design PR: OK." `docs/design/design-reference.md` is written on branch `0002-visual-polish-design` and reaches `main` in the design PR (section 1).
- "New folders in Project Config: skip for now." `docs/design/` is not added to the Project Config layout table (Consequences).

## Decision requested from owner (Amendment A, 2026-12-09)
1. Accept the square box: width = card content width capped at `imageMaxSize` 320 (new token, replacing `imageHeight` 160), height = width, centered, image scaled to fit with nothing cropped (web `object-fit: contain`, Android `ContentScale.Fit`)? Alternatives: left-aligned, no cap, fixed 240, or thumbnail left of the text (see "Alternatives for Amendment A").

Owner's answer (2026-12-09, relayed by ceo, verbatim): "4. Yes, as wide as the card, capped at 320, centred." and "ADR 0009, 0010, 0011 and 0012 amendments accepted."

## Decision requested from owner (Amendment B, 2026-12-09)
1. Breakpoints (window width): **mobile below 600, tablet 600 to 1023, desktop 1024 and up (recommended)**; or Material window size classes 600 / 840 (3 columns from 840, images about 224 px at 840); or 640 / 1024; or 768 / 1200.
2. Image cap: **drop the 320 cap on web, keep it on Android (recommended; Android stays as accepted in Amendment A)**; or keep 320 on web too (images in tablet and mobile cards would again leave space on both sides, which the owner rejected); or drop it on Android too (image 347 dp on the emulator, very large in landscape).
3. Width of the web column on very wide screens: **max 1200 px, centered (recommended; images about 344 px)**; or 1080 px (about 305 px); or 1440 px (about 424 px); or no max (on a 2560 px screen each image would be about 800 px and one row fills the screen).
4. My orders on web: **order cards stay one per row, capped at 720 px and centered in the column (recommended; unchanged look)**; or they stretch to the full 1200 px column (very wide short cards); or My orders also uses the grid (not requested).
5. Grid gap: **16 px (`l`) both ways, same as today's gap between cards (recommended)**; or 24 px (`xl`).
6. Equal-height cards in a row with the quantity row at the card bottom: **yes (recommended; steppers line up across a row)**; or cards keep their own height (ragged rows).
7. Header text padding: **aligned with the cards' left edge: 16 px up to a 1200 px window, then growing with the window (recommended)**; or a fixed 24 px (`xl`); or a fixed 32 px (`xxl`). Note: the code already pads the text 16 px (`web/src/theme.css:72`); if the owner sees the text at 0 px, her running web server or browser cache shows an older build, and a hard refresh of the page should be checked first.

Owner's answers (2026-12-09, relayed by ceo, verbatim; full text in the Accepted-by line of Amendment B). The ceo's numbering maps to the decisions above as: owner 1 = D1, 2 = D2, 3 = D3, 4 = cart and Place order area width (pm question 6, B2a), 5 = D4, 6 = D5 and D6, 7 = D7, 8 = tests (B6), 9 = ADR 0012 Amendment B, 10 = card limit.
- On 1: "1. Breakpoints: 1 per row below 600 px, 2 from 600 to 1023 px, 3 from 1024 px."
- On 2: "2. Drop the 320 px cap on web; keep it on Android."
- On 3: "3. The grid stops growing at 1200 px, centred."
- Cart and Place order area: "for decision 4: the cart and Place order bar widen with the new 1200 px column, so they line up with the grid." and "4. The cart and Place order bar widen with the 1200 px column."
- On 4: "5. My orders stays one card per row, 720 px, centred."
- On 5 and 6: "6. 16 px gap; cards in a row have the same height, with + / − along the bottom."
- On 7: "7. The "Burger Demo" title lines up with the left edge of the cards."
- Tests: "8. Tests as proposed; a test that breaks only because of the new layout may be changed and must be listed in the report."
- Cards: "10. Yes, 2 more cards, BRG-018 and BRG-019, in parallel."

## Decision requested from owner (Amendment C, 2026-12-10)
1. Accept the web price badge style and the new web-only tokens: `priceBadge` 20 / 700 (white on `brand`, so it stays "large bold text" for the 3.6:1 pair), `priceBadgeHeight` 32, `priceBadgeMinWidth` 72, `radiusPill` 16, padding `m`, inset `s` from the top-right corner of the image box (C1, C2), and design reference change P3 (C3)? Recommended. Alternatives: 19 / 700; 16 px text (requires relaxing the "large bold text only" rule for `onBrand` on `brand`); see "Alternatives for Amendment C".

Owner's answer (2026-12-10, relayed by ceo, verbatim): "Accepted, have the cto set both amendments to Accepted" (answer 1: accepted as recommended, including design reference change P3).
