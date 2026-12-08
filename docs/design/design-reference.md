# Burger Demo design reference

Status: Current (initial values from ADR 0010, accepted by the owner on 2026-12-08)
Pending: Proposed change P1 (square, uncropped burger image box; ADR 0010 Amendment A, Proposed), see the section at the end. The values in sections 4 and 5.4 stay in force until the owner accepts it.
Spec: docs/specs/0002-visual-polish.md
Decided in: docs/decisions/0010-design-reference.md; client implementation in docs/decisions/0011-web-visual-polish.md (web) and docs/decisions/0012-android-visual-polish.md (Android); disabled state while sending in docs/decisions/0013-disabled-controls-while-sending.md

This is the only document that defines visual values for the web and Android clients. Both clients use the same token names and the same values. Any change to a value here is a decision for the owner (Ground Rule 3); the clients follow this document.

## 1. Token naming and mapping
| Client | Central definition | Naming |
|---|---|---|
| Web | `web/src/theme.css`, CSS custom properties on `:root` (ADR 0011 section 1) | kebab-case with a group prefix: colors `--color-<token>` (`brandDark` -> `--color-brand-dark`), spacing `--space-<token>`, radii `--radius-<token without "radius">` (`radiusCard` -> `--radius-card`), type `--font-size-<token>` / `--font-weight-<token>`, sizes `--size-<token>` (`imageHeight` -> `--size-image-height`), font `--font-family` |
| Android | package `com.burgerdemo.app.ui.theme`: `BurgerColors`, `Typography`, `Spacing`, `Sizes`, `BurgerTheme` (ADR 0012 section 3) | camelCase token names exactly as in this document |

Screen code uses only these definitions: no color, size or font literals outside `theme.css` (web) or `ui.theme` (Android).

## 2. Palette (sRGB hex)
| Token | Value | Used for |
|---|---|---|
| `brand` | `#E8590C` | header background; selected tab icon and label |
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

Contrast (informational): `onBrand` on `brandDark` 5.2:1; `onBrand` on `brand` 3.6:1 (header title only, large bold text); `textPrimary` and `textSecondary` on `surface` above 4.5:1.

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
| `price` | 16 | 600 | price, order total |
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
| Size | `headerHeight` | 56 |
| Size | `imageHeight` | 160 |
| Size | `quantityButton` | 40 (square) |
| Size | `buttonHeight` | 48 |
| Size | `iconSize` | 24 |
| Size | `contentMaxWidth` | 720 (web only) |
| Border | width | 1 |

No spacing value outside the spacing scale is used.

## 5. Components

### 5.1 Screen and web content column
- Screen background: `background`.
- Web: the header spans the full page width. The content column (tabs and screen body) is centered with max width `contentMaxWidth` (720 px).
- Android: the header and content fill the screen width.
- The layout and order of existing elements are unchanged; the only added elements are the header, the tab icons and the burger images.

### 5.2 Header
- Full-width bar at the top of every screen, height `headerHeight`, background `brand`.
- Text "Burger Demo" in `headerTitle`, color `onBrand`, horizontal padding `l`, vertically centered.
- Text only: no logo, no actions. Android reuses the existing `app_name` string and pads the bar for the status bar inset.

### 5.3 Card (burgers and orders)
- Background `surface`, 1 `border` border, radius `radiusCard`, padding `l`, no shadow or elevation.
- Cards stacked with gap `l`; list padding `l`.
- Burger card, top to bottom: image, name (`itemTitle`, `textPrimary`), description (`bodySecondary`, `textSecondary`), price (`price`, `textPrimary`), quantity row.
- Order card: its existing elements in their existing order, no image; text in `body`, total in `price`.

### 5.4 Burger image and placeholder
- Full card width, height `imageHeight`, center-crop, radius `radiusImage`, margin below `m`.
- A `placeholder` box of the same size and radius is always drawn behind the image. The image is shown over it only once loaded, so the box alone is visible while loading, when loading fails, and when the menu item has no `imagePath` (optional field, ADR 0009). No broken-image icon, spinner or error text is shown.
- Alt text (web) / content description (Android) = burger name; when there is no image, the box carries the burger name instead.
- Name, description, price and quantity controls never depend on the image state.
- My orders shows no images.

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

## Proposed change P1 (2026-12-09): square, uncropped burger image box
Status: Proposed (ADR 0010 Amendment A; client details in ADR 0011 Amendment A and ADR 0012 Amendment A; image files in ADR 0009 Amendment C). Not in force until the owner accepts it; then sections 4 and 5.4 are replaced as below and this section is removed.

Section 4, table: the row `Size | imageHeight | 160` is replaced by `Size | imageMaxSize | 320` (web `--size-image-max-size`, Android `Sizes.imageMaxSize`).

Section 5.4, first bullet, is replaced by:
- Square box (aspect ratio 1:1): width = card content width, at most `imageMaxSize`; height = width; centered horizontally in the card; radius `radiusImage`, margin below `m`.
- The whole image is visible: it is scaled to fit inside the box without cropping (web `object-fit: contain`, Android `ContentScale.Fit`), centered. The image files are 800x800 (ADR 0009), so they fill the box; any free space shows the `placeholder` color.
- Resulting sizes: web 320 x 320 in the 720 px column; 360 dp phone 294 x 294; 411 dp phone 320 x 320.

All other rules of section 5.4 (placeholder box behind the image, alt text / content description, independence of name, price and controls from the image state, no images on My orders) are unchanged.
