Status: Accepted
Accepted-by: owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."
Amended (Amendment A, square uncropped image box, Accepted): owner, 2026-12-09, see the section "Amendment A" and its Accepted-by line. Section 4 (`imageHeight`) and the "Burger image" item of section 5 are replaced by A1 and A2.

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
