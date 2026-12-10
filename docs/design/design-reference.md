# Burger Demo design reference

Status: Current (initial values from ADR 0010, accepted by the owner on 2026-12-08; change P1, square uncropped burger image box, accepted on 2026-12-09 in ADR 0010 Amendment A; change P2, web responsive menu grid, image as wide as the card, header text aligned with the cards, accepted on 2026-12-09 in ADR 0010 Amendment B; change P3, web price badge on the burger image, accepted on 2026-12-10 in ADR 0010 Amendment C)
Accepted-by: owner, 2026-12-09, relayed by ceo: "4. Yes, as wide as the card, capped at 320, centred." "ADR 0009, 0010, 0011 and 0012 amendments accepted."
Accepted-by (P2): owner, 2026-12-09, relayed by ceo: "All recommended, and for decision 4: the cart and Place order bar widen with the new 1200 px column, so they line up with the grid. Summary of my choices: 1. Breakpoints: 1 per row below 600 px, 2 from 600 to 1023 px, 3 from 1024 px. 2. Drop the 320 px cap on web; keep it on Android. 3. The grid stops growing at 1200 px, centred. 4. The cart and Place order bar widen with the 1200 px column. 5. My orders stays one card per row, 720 px, centred. 6. 16 px gap; cards in a row have the same height, with + / − along the bottom. 7. The "Burger Demo" title lines up with the left edge of the cards. 8. Tests as proposed; a test that breaks only because of the new layout may be changed and must be listed in the report. 9. A no-title-bar theme in the Android manifest; no enableEdgeToEdge(). 10. Yes, 2 more cards, BRG-018 and BRG-019, in parallel. Spec 0002 amendment, ADR 0010 Amendment B, ADR 0011 Amendment B, ADR 0012 Amendment B and design reference change P2 accepted."
Correction 2026-12-09: quote corrected to the owner's exact wording (the ceo had relayed "and" instead of the comma between "ADR 0011 Amendment B" and "ADR 0012 Amendment B").
Accepted-by (P3): owner, 2026-12-10, relayed by ceo: "Accepted, have the cto set both amendments to Accepted"
Spec: docs/specs/0002-visual-polish.md; change P3: docs/specs/0003-web-price-badge.md
Decided in: docs/decisions/0010-design-reference.md; client implementation in docs/decisions/0011-web-visual-polish.md (web) and docs/decisions/0012-android-visual-polish.md (Android); disabled state while sending in docs/decisions/0013-disabled-controls-while-sending.md

This is the only document that defines visual values for the web and Android clients. Both clients use the same token names and the same values. Any change to a value here is a decision for the owner (Ground Rule 3); the clients follow this document.

## 1. Token naming and mapping
| Client | Central definition | Naming |
|---|---|---|
| Web | `web/src/theme.css`, CSS custom properties on `:root` (ADR 0011 section 1) | kebab-case with a group prefix: colors `--color-<token>` (`brandDark` -> `--color-brand-dark`), spacing `--space-<token>`, radii `--radius-<token without "radius">` (`radiusCard` -> `--radius-card`), type `--font-size-<token>` / `--font-weight-<token>`, sizes `--size-<token>` (`gridMaxWidth` -> `--size-grid-max-width`), font `--font-family`; the breakpoint tokens appear only as literals in the `@media` rules of `theme.css` (CSS custom properties cannot be used in media queries) |
| Android | package `com.burgerdemo.app.ui.theme`: `BurgerColors`, `Typography`, `Spacing`, `Sizes`, `BurgerTheme` (ADR 0012 section 3) | camelCase token names exactly as in this document |

Screen code uses only these definitions: no color, size or font literals outside `theme.css` (web) or `ui.theme` (Android).

## 2. Palette (sRGB hex)
| Token | Value | Used for |
|---|---|---|
| `brand` | `#E8590C` | header background; selected tab icon and label; web price badge background |
| `brandDark` | `#C2410C` | filled buttons (Place order, Retry); quantity button border and symbol; selected tab indicator border on web |
| `brandSubtle` | `#FFE8D6` | Android selected tab indicator pill |
| `onBrand` | `#FFFFFF` | text and icons on `brand` and `brandDark` |
| `background` | `#FFF8F0` | screen background |
| `surface` | `#FFFFFF` | cards; bottom bar (Android) and tab bar (web) |
| `border` | `#E7D9CC` | card border, dividers |
| `textPrimary` | `#2B2118` | names, prices, body text, non-error messages |
| `textSecondary` | `#6B5E53` | descriptions; unselected tab icon and label |
| `placeholder` | `#EDE4DA` | image placeholder box |
| `disabledContainer` | `#E5E0DB` | disabled button background and border |
| `disabledContent` | `#9A9088` | disabled button text and symbol |
| `error` | `#B3261E` | "Something went wrong" text |

Contrast (informational): `onBrand` on `brandDark` 5.2:1; `onBrand` on `brand` 3.6:1 (header title and web price badge, large bold text only); `textPrimary` and `textSecondary` on `surface` above 4.5:1.

No dynamic color and no dark theme.

## 3. Typography
System fonts only; no font file is downloaded or bundled, and no icon font is used.
- Web font stack (`--font-family`): `system-ui, -apple-system, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif`. Line height 1.4.
- Android: `FontFamily.Default`; line heights are the Material 3 defaults of the mapped styles (ADR 0012).

| Token | Size (web px = Android sp) | Weight | Used for |
|---|---|---|---|
| `headerTitle` | 20 | 700 | "Burger Demo" |
| `itemTitle` | 18 | 600 | burger name |
| `body` | 16 | 400 | order lines, order status, quantity value, messages, confirmation |
| `bodySecondary` | 14 | 400 | burger description |
| `price` | 16 | 600 | order total; Android burger price |
| `priceBadge` | 20 | 700 | web price badge (web only, `--font-size-price-badge` / `--font-weight-price-badge`; tabular digits) |
| `label` | 16 | 600 | button labels |
| `tabLabel` | 12 | 500 | tab labels |

## 4. Spacing, shape and sizes (web px = Android dp)
| Group | Token | Value |
|---|---|---|
| Spacing | `xs` | 4 |
| Spacing | `s` | 8 |
| Spacing | `m` | 12 |
| Spacing | `l` | 16 |
| Spacing | `xl` | 24 |
| Spacing | `xxl` | 32 |
| Radius | `radiusCard` | 12 |
| Radius | `radiusControl` | 8 |
| Radius | `radiusImage` | 8 |
| Radius | `radiusPill` | 16 (web only, price badge, `--radius-pill`; half of `priceBadgeHeight`) |
| Size | `headerHeight` | 56 |
| Size | `imageMaxSize` | 320 (Android only, `Sizes.imageMaxSize`) |
| Size | `quantityButton` | 40 (square) |
| Size | `buttonHeight` | 48 |
| Size | `iconSize` | 24 |
| Size | `contentMaxWidth` | 720 (web only, My orders list, `--size-content-max-width`) |
| Size | `gridMaxWidth` | 1200 (web only, content column, `--size-grid-max-width`) |
| Size | `priceBadgeHeight` | 32 (web only, `--size-price-badge-height`) |
| Size | `priceBadgeMinWidth` | 72 (web only, `--size-price-badge-min-width`) |
| Breakpoint | `breakpointTablet` | 600 (web only, viewport width; literal in `@media`) |
| Breakpoint | `breakpointDesktop` | 1024 (web only, viewport width; literal in `@media`) |
| Border | width | 1 |

No spacing value outside the spacing scale is used.

## 5. Components

### 5.1 Screen and web content column
- Screen background: `background`.
- Web: the header spans the full page width. The content column (tabs, screen body, cart and Place order area, messages) is centered with max width `gridMaxWidth` (1200 px). The My orders list is centered inside it with max width `contentMaxWidth` (720 px); the My orders messages (loading, empty, error) follow the content column.
- Web cart and Place order area: the cart is the quantity row in each burger card. The Place order area below the menu grid (Place order button, order confirmation, and the error message with Retry when placing fails) spans the same `gridMaxWidth` column as the grid, with horizontal padding `l` (equal to the grid's list padding), so its left edge lines up with the first grid column. The Place order button keeps its own width and stays left-aligned.
- Android: the header and content fill the screen width.
- The layout and order of existing elements are unchanged; the only added elements are the header, the tab icons and the burger images. Exceptions on web only (change P2): the Menu cards are arranged in the grid of 5.3, the content column is `gridMaxWidth` wide, and the header text is aligned with the cards (5.2); the order of elements inside each card is unchanged. Change P3, web only: each burger card gains the price badge on its image box (5.4a) and its separate price line is removed (5.3).

### 5.2 Header
- Full-width bar at the top of every screen, height `headerHeight`, background `brand`.
- Text "Burger Demo" in `headerTitle`, color `onBrand`, vertically centered.
- Horizontal padding: Android `l`. Web: the title is aligned with the cards' left edge: horizontal padding = max(`l`, (window width - `gridMaxWidth`) / 2 + `l`), i.e. 16 px up to a 1200 px window, then growing with the window; the orange background stays full width.
- Text only: no logo, no actions. Android reuses the existing `app_name` string and pads the bar for the status bar inset.

### 5.3 Card (burgers and orders)
- Background `surface`, 1 `border` border, radius `radiusCard`, padding `l`, no shadow or elevation.
- Cards stacked with gap `l`; list padding `l`.
- Web Menu: the burger cards form a grid of equal-width columns, 1 column below `breakpointTablet` (600 px), 2 from `breakpointTablet` to below `breakpointDesktop` (600 to 1023 px), 3 from `breakpointDesktop` up (1024 px and wider); gap `l` in both directions; list padding `l`. The last row is left-aligned and its cards keep the column width. Cards in a row have equal height and the quantity row sits at the bottom of the card. Android Menu and both My orders lists: one card per row.
- Burger card, top to bottom: web: image box with the price badge on it (5.4a), name (`itemTitle`, `textPrimary`), description (`bodySecondary`, `textSecondary`), quantity row; there is no separate price line. Android: image, name, description, price (`price`, `textPrimary`), quantity row.
- Order card: its existing elements in their existing order, no image; text in `body`, total in `price`.

### 5.4 Burger image and placeholder
- Square box (aspect ratio 1:1), height = width, radius `radiusImage`, margin below `m`. Web: width = card content width (no cap). Android: width = card content width, at most `imageMaxSize`, centered horizontally.
- The whole image is visible: it is scaled to fit inside the box without cropping (web `object-fit: contain`, Android `ContentScale.Fit`), centered. The image files are 800x800 (ADR 0009), so they fill the box; any free space shows the `placeholder` color.
- Resulting sizes: web mobile (390 px window) about 324, tablet 242 to 453, desktop 286 at a 1024 px window up to 344 from a 1200 px window; Android 360 dp phone 294 x 294, 411 dp phone 320 x 320.
- A `placeholder` box of the same size and radius is always drawn behind the image. The image is shown over it only once loaded, so the box alone is visible while loading, when loading fails, and when the menu item has no `imagePath` (optional field, ADR 0009). No broken-image icon, spinner or error text is shown.
- Alt text (web) / content description (Android) = burger name; when there is no image, the box carries the burger name instead.
- Name, description, price and quantity controls never depend on the image state.
- My orders shows no images.

### 5.4a Price badge (web)
- Each burger card on the Menu shows its price (`formatPrice(item.price)`, unchanged) once, in a pill in the top-right corner of the image box: background `brand`, text `onBrand` in `priceBadge` (tabular digits), height `priceBadgeHeight`, minimum width `priceBadgeMinWidth`, horizontal padding `m`, radius `radiusPill`, text centered and on one line, inset `s` from the box's top and right edges. No border, no shadow, no transition, animation or hover style (5.8).
- Its size comes only from the tokens, never from the card or image width, so all badges look the same at 1, 2 and 3 columns; with today's prices (two digits) every badge is 72 x 32. A longer price makes the badge wider, never cut off.
- It covers at most 80 x 40 px of the box (inset plus badge): about 33 % of the width and 17 % of the height of the smallest box (242 px), about 25 % / 12 % at a 390 px window.
- It is drawn above the image box in every image state (loading, loaded, failed, no `imagePath`), independent of the image.
- Android: no badge; the burger card keeps its price line (5.3). Order cards are unchanged on both clients.

### 5.5 Buttons
| Button | Enabled | Disabled |
|---|---|---|
| Filled (Place order, Retry) | background `brandDark`, text `onBrand`, `label`, height `buttonHeight`, radius `radiusControl`, horizontal padding `xl` | background `disabledContainer`, border `disabledContainer`, text `disabledContent` |
| Quantity (- and +) | `quantityButton` square, background `surface`, 1 `brandDark` border, symbol `brandDark`, radius `radiusControl` | background `disabledContainer`, border `disabledContainer`, symbol `disabledContent` |

- Quantity row: - button, quantity value (`body`, `textPrimary`), + button, gap `s`.
- While an order is being sent, all - and + buttons, Place order and Retry are disabled, and the Place order label is exactly `Sending…` (single ellipsis character U+2026) (ADR 0013).

### 5.6 Tabs
- Each tab shows its icon (`iconSize`) above (Android) or beside (web) its text label, which stays exactly "Menu" / "My orders".
- Selected: icon and label `brand`; web marks the selected tab with a `brandDark` indicator border, Android with a `brandSubtle` indicator pill. Unselected: icon and label `textSecondary`.
- Tab bar background `surface`; label style `tabLabel`.
- Position unchanged: Android bottom navigation bar; web tab buttons under the header.

### 5.7 Messages
- Error text ("Something went wrong"): `error`, `body`.
- Other messages (empty states, confirmation): `textPrimary`, `body`.

### 5.8 Motion
No animations or transitions: web declares no CSS `transition` or `animation`; Android adds no animation APIs (Material 3 component defaults such as the ripple stay as they are).

## 6. Icons
- Source: Material Symbols, Outlined style, weight 400, fill 0, optical size 24, by Google, license Apache-2.0. Taken from npm package `@material-symbols/svg-400` 0.50.0, files `outlined/restaurant.svg` and `outlined/receipt.svg` (re-checked on 2026-12-08 from the published tarball; SHA-256 of the files below). Upstream: https://github.com/google/material-design-icons
- Menu tab: `restaurant`. My orders tab: `receipt`.
- Both icons use `viewBox="0 -960 960 960"` and one path each, filled with the current tab color (web `fill="currentColor"`; Android tint from the tab color).
- The icons are decorative next to their text labels: no alt text or content description of their own.

`restaurant` (`outlined/restaurant.svg`, SHA-256 `e2a02c68741cf1799be1abc9d3f0851feaed4f97fb4748b3ae1d856f45735de6`):
```
M285-80v-368q-52-11-88.5-52.5T160-600v-280h60v280h65v-280h60v280h65v-280h60v280q0 58-36.5 99.5T345-448v368h-60Zm415 0v-320H585v-305q0-79 48-127t127-48v800h-60Z
```

`receipt` (`outlined/receipt.svg`, SHA-256 `c12c9522262239be2b6818eaa44b7a2f402524ff7820432e5debea70833f8bea`):
```
M120-81v-798l60 60 60-60 60 60 60-60 60 60 60-60 60 60 60-60 60 60 60-60 60 60 60-60v798l-60-60-60 60-60-60-60 60-60-60-60 60-60-59.85L360-81l-60-59.85L240-81l-60-59.85L120-81Zm117-215h490v-60H237v60Zm0-154h490v-60H237v60Zm0-155h490v-60H237v60Zm-57 423h600v-596H180v596Zm0-596v596-596Z
```

Embedding:
- Web: inline `<svg viewBox="0 -960 960 960" aria-hidden="true" focusable="false" data-icon="restaurant|receipt">` with the path above and `fill="currentColor"` (ADR 0011 section 2).
- Android: vector drawables `res/drawable/ic_restaurant.xml` and `res/drawable/ic_receipt.xml` with `android:width`/`android:height` `24dp`, `android:viewportWidth="960"`, `android:viewportHeight="960"`, and the path inside `<group android:translateY="960">` because the source viewBox starts at y = -960 (ADR 0012 section 4).
- Provenance rows in `docs/assets/LICENSES.md` (written by the backend card, ADR 0009 section 5): source URL https://github.com/google/material-design-icons, author Google, license Apache-2.0.

## 7. Text
No UI text changes except:
- the header "Burger Demo" on every screen (Android: existing `app_name` resource);
- the Place order button label `Sending…` (U+2026) while an order is sent (Android string resource `placing_order`).
