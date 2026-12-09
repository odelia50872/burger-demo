Status: Approved
Approved-by: owner, 2026-12-09, relayed by ceo: "PR #17 (new Classic photo): don't merge it. Change of plan and of rules for the images. Rule changes for spec 0002 and ADR 0009, decided by me: - Cheese in the burger photos is allowed. - AI-generated images I created myself are allowed. Use my images in C:\Users\odeli\burger-demo\incoming-images: classic, double, spicy, mushroom, veggie. Widen BRG-013 from the Classic photo only to all 5 images, on the same branch, so PR #17 gets updated. - Resize them to the ADR 0009 format (800×600 JPEG, at most 200 KB). If that needs a new tool, ask me first. - Update ADR 0009, docs/assets/LICENSES.md and spec 0002 with these rule changes, quoting this message. - Don't commit the incoming-images folder; delete it after the files are copied."
Approved-by: owner, 2026-12-08, relayed by ceo: "Have the pm add these answers and set Status: Approved. Spec 0002 approved."
Approved-by: owner, 2026-12-09, relayed by ceo, for the amendment "Amendment 2026-12-09 (square images)": "ADR 0009, 0010, 0011 and 0012 amendments accepted." and "8. Yes, the pm amends the card limit and AC-I7."
Amended: owner, 2026-12-08, relayed by ceo: "\"Sending…\" with a single ellipsis character: confirmed. Have the pm correct AC-Q6 to match."
Amended: owner, 2026-12-08, relayed by ceo: "Yes, have the pm amend AC-V1 and AC-V3 so a missing imagePath shows the placeholder, matching the ADRs."
Amended: owner, 2026-12-08, relayed by ceo: "Yes, have the pm reword AC-I4 to match my rule on imagePath test updates."

# 0002 Visual Polish

## Goal
Give the web and Android clients a more polished, consistent look (burger images served with the menu, tab icons, shared colors, spacing and typography, an app-name header, nicer cards) and disable the quantity buttons and the Place order button while an order is being sent, without changing the order flow, the layout, the order API or the total calculation.

## User Stories
1. As a customer, I want to see a picture of each burger on the menu, so that I can choose more easily.
2. As a demo audience member, I want the web and Android menus to show the same burger pictures, so that both clients are seen to be consistent against one backend.
3. As a customer, I want the Menu and My orders tabs to have icons, so that I can recognise them at a glance.
4. As a customer, I want a consistent, tidy look with a header showing the app name and clear cards for burgers and orders, so that the app feels finished.
5. As a customer, I want the quantity buttons and the Place order button to be disabled while my order is being sent, so that I cannot change or resend the order while it is in flight.
6. As the owner, I want every image, icon and font to have a recorded source and free license, so that the repository has no licensing risk.

## Acceptance Criteria

### Burger images (backend and contract)
- AC-I1: Each of the 5 seeded burgers has exactly one image, and `GET /api/v1/menu` returns, for each menu item, a field named `imagePath` (a relative path, for example `/images/classic.webp`) in addition to the existing fields (id, name, description, price).
- AC-I2: The backend serves the image files as static files from `backend/public/images/`; requesting each burger's `imagePath` on the backend's base address returns HTTP 200 with an image content type (`image/webp` or `image/jpeg`).
- AC-I3: Seeding twice still yields exactly 5 burgers, each with its `imagePath` (extends AC-M3); running the seed against a database that already contains the burgers without images updates the existing burgers with their `imagePath` (no fresh database needed).
- AC-I4: Names, descriptions, prices, menu order, order placement, order list and totals returned by the API are unchanged from spec 0001, except menu item 4, which is replaced by the Diner Burger, and past Mushroom Burger orders, which show the item name "Diner Burger" (amendment 2026-12-09, AC-I10): all existing 0001 backend criteria (AC-M1 to AC-M5, AC-O5, AC-O6, AC-O8, AC-O12, AC-R1) still pass. An existing test may be changed only to add the new imagePath to its expected values (nothing else in the test), and each such change is listed in the dev REPORT by file and test name. Tests that name or describe the Mushroom Burger may also be changed to the Diner Burger values of AC-I10 (amendment 2026-12-09); each such change is likewise listed in the dev REPORT by file and test name.
- AC-I5: `docs/assets/LICENSES.md` contains a table with the columns file, source URL, author and license, with one row for every image file, every icon source and every font used (system fonts: a row or note stating that no font files are bundled); a check shows that every image file in `backend/public/images/` has a row and every row has a non-empty source, author and license. For the owner's own images (amendment 2026-12-09) the source is not a URL but text such as "owner-created (Ideogram AI), incoming-images/classic burger.jpeg", the author is "Odelia Nakache" and the license is "Owner's own work"; every other row still needs a source URL. Amended 2026-12-09 (was: "every row has a non-empty source URL, author and license").
- AC-I6: Every image has the license CC0, the Unsplash license, the Pexels license, or "Owner's own work" (images the owner created herself, including AI-generated ones). No CC-BY image and no AI-generated image that is not the owner's own creation is present. Cheese in the burger photos is allowed. Amended 2026-12-09 (was: "Every image has the license CC0, the Unsplash license or the Pexels license. No CC-BY image and no AI-generated image is present.").
- AC-I7: Image files are JPEG, exactly 800x800 pixels (square), at most 200 KB each, and located in `backend/public/images/`. They are resized from the owner's originals with no cropping; the Double image (not square) is padded with light bars in #EDE4DA above and below, not cropped. JPEG quality 85, lowered only if a file is over 200 KB. Amended 2026-12-09 (square images; was: "Image files are WebP or JPEG, at most 200 KB each, about 800x600 pixels, and located in `backend/public/images/`", then 800x600 JPEG per the earlier 2026-12-09 amendment). Testable: every file in `backend/public/images/` is 800x800 and at most 200 KB.
- AC-I8: The 5 images are the owner's own files from `incoming-images`: Classic = "classic burger.jpeg", Double = "Pastrami burger.png", Spicy = "Hamburger with pickles.jpeg", Veggie = "Wholemeal hamburger.jpeg", and the Diner Burger (AC-I10) = "Hamburger with sauce.jpeg". They are chosen by the owner, so no further Gate 2 approval of image sources is needed. Amended 2026-12-09 (was: "The 5 images (with their source links) are proposed by the team and approved by the owner at Gate 2 before they are committed as final."). The `incoming-images` folder is not committed and is deleted after the files are copied. Amendment 2026-12-09 (square images): the `incoming-images` folder no longer exists; for the square re-conversion (AC-I7) the originals come from copies the owner kept (same files, same names).
- AC-I9: `contracts/openapi.yaml` contains the `imagePath` field on menu items and the static image route; no caching requirements are defined.
- AC-I10 (amendment 2026-12-09): The Mushroom Burger is removed from the menu and replaced by the Diner Burger: name "Diner Burger", description "beef patty, cheddar, tomato relish, lettuce", price 5000 agorot (displayed "₪50"), image from "Hamburger with sauce.jpeg". On a freshly seeded database `GET /api/v1/menu` returns exactly 5 burgers, none named "Mushroom Burger", and the Diner Burger is among them with exactly these values. Seeding a database that already contains the Mushroom Burger results in a menu with exactly 5 burgers and no Mushroom Burger (extends AC-I3). The Diner Burger is at menu position 4 (order: Classic, Double, Spicy, Diner Burger, Veggie), decided by the owner (question 19). My orders shows past orders that contained the Mushroom Burger with the item name "Diner Burger" (decided by the owner, question 20), and no order on My orders shows "Mushroom Burger". Past orders keep their stored price and total; only the item name changes (decided by the owner, question 21). This changes only the displayed item name; the total calculation and the order API behavior stay unchanged (AC-X1). The burger's id, the image file name and the technical handling and migration of existing orders that reference the Mushroom Burger are left to the cto (ADR).

### Burger images (web and Android)
- AC-V1: The menu screen on web and on Android shows, for each burger whose menu item has an `imagePath`, its image next to or above its name, description and price. Each client builds the full image URL from its own base address plus the `imagePath` returned by the server (web via its current setup, Android via `10.0.2.2:3000`); the client contains no hard-coded burger image mapping. When a menu item has no `imagePath`, the client makes no image request for it (see AC-V3).
- AC-V2: Web and Android show the same image for the same burger (verified manually by qa on the emulator and in Chrome, per ADR 0002).
- AC-V7 (amendment 2026-12-09, square images): On web and on Android each burger image is shown in a square box (aspect ratio 1:1) so that the whole image is visible and nothing is cut off. The box is as wide as the card content, capped at 320 (web px, Android dp), and centred horizontally in the card; its height equals its width. The same rule applies on web and Android. Testable: on Android a JVM test (the new square-box test in MenuImageTest) checks the box is square; on web no test change. Manual checks: the owner checks by eye in Chrome that no image is cut off (verified by the owner); the Android emulator check of the same (verified manually on the emulator).
- AC-V3: While an image is loading, if it fails to load, and when the menu item has no `imagePath`, a neutral placeholder box is shown in place of the image, and the burger's name, description, price and quantity controls still show and remain usable.
- AC-V4: Menu loading, error (AC-M9) and empty-menu (AC-M10) behavior are unchanged from spec 0001.
- AC-V5: AC-M6's "text only (no images)" is superseded for the menu screen by this spec: menu entries show images. My orders remains text only (no images).
- AC-V6: The alt text of each burger image (web) and its content description (Android) equals the burger's name. No other accessibility requirement is added by this spec.

### Navigation icons
- AC-T1: On web and on Android, the Menu tab shows a Material restaurant icon and the My orders tab shows a Material receipt icon, each together with its text label.
- AC-T2: The tab labels remain exactly "Menu" and "My orders" (AC-N2) and the two icons are different from each other.
- AC-T3: Navigation between the two screens works as before (AC-N1).
- AC-T4: The icon sources and licenses are recorded in `docs/assets/LICENSES.md` per AC-I5.

### Visual style
- AC-S1: Both clients show a header with the text "Burger Demo" (text only, no logo) on every screen.
- AC-S2: Each client defines its colors, spacing and typography in one central place (a web theme/stylesheet variables file; an Android theme), and screens use these definitions rather than per-screen literals. (Testable by inspection: no color, font or spacing literals in screen code outside the central definition.)
- AC-S3: The color palette is the same on web and Android (the same named colors with the same values). The brand color is a warm orange; the exact palette is proposed by the cto and recorded in one design reference document, defined in an ADR.
- AC-S4: Each burger on the menu and each order on My orders is displayed as a card (a visually grouped container with padding and a border or elevation).
- AC-S5: The layout and flow are unchanged from spec 0001: same two screens, same elements on each (name, description, price, quantity controls and place-order button on Menu; items, total and status on My orders), same order of elements on each screen, apart from the additions in this spec (image, tab icons, header).
- AC-S6: All UI text, including every label, message and wording defined in spec 0001 (AC-M7, AC-M10, AC-O13, AC-O14, AC-R4, AC-R8, AC-N2, AC-E1), is unchanged, except the Place order button label while sending (AC-Q6) and the new header text (AC-S1).
- AC-S7: Both clients use system fonts only; no font is downloaded or bundled.
- AC-S8: Styling is static only: no animations or transitions are required or added.
- AC-S9: Exactly one design reference document defines the palette, typography, spacing and card style that both clients implement (defined by the cto in an ADR).

### Disabled controls while sending
- AC-Q1: From the moment the place-order request is sent until it completes (success or failure), the + and - quantity buttons of every burger on the menu screen are disabled on web and on Android: a click or tap on them does not change any quantity.
- AC-Q2: After the request completes, successfully or not, the quantity buttons are enabled again (subject to AC-O2: the maximum of 10 and minimum of 0 still apply).
- AC-Q3: While sending, the composition is not changed by the quantity buttons, and on failure the composition is kept (AC-O10) and on success it is cleared (AC-O9).
- AC-Q4: While sending, the Place order button is disabled and the place-order action cannot be triggered a second time (AC-O11, unchanged).
- AC-Q5: Disabled buttons are visibly distinguishable from enabled ones.
- AC-Q6: While the order is being sent, the Place order button shows the label "Sending…"; after completion it shows its original label again.

### Cross-cutting
- AC-X1: No change to the order flow, order API behavior (status codes, validation, errors) or total calculation; the only API change is the added `imagePath` on each menu item and the static image route, and `contracts/openapi.yaml` is updated by the cto accordingly.
- AC-X2: Existing backend, web and Android tests from spec 0001 still pass; new tests cover AC-I1 to AC-I4 (backend), and the client criteria AC-V1, AC-V3, AC-V6, AC-T1, AC-S1, AC-S4 and AC-Q1 to AC-Q4 and AC-Q6 on web and on Android (on Android on the JVM per ADR 0002); AC-V2, AC-S3 and AC-S5 are verified manually by qa. Amendment 2026-12-09 (square images), test-change rule (owner decision 7, "Approved as described. Every changed test is listed in the report."): Backend: no existing test changes, plus 1 new test checking that every image is 800x800. Web: no test changes. Android: no assertion changes, plus 1 new square-box test in MenuImageTest; if an existing Android test fails only because the taller box pushes content off the default Robolectric screen, the one allowed change is adding `@Config(qualifiers = "w411dp-h2400dp")` to it. Every changed or added test is listed in the dev REPORT by file and test name. AC-V7 is verified by code review plus the owner's check by eye in Chrome (manual), and on the emulator (manual).
- AC-X3: All UI text remains in English; the web client works in the latest desktop Chrome and the Android client targets the minSdk from ADR 0001 (as AC-X5 of 0001).
- AC-X4: Work is planned as at most 8 cards in total: the 4 originally planned (1) backend and contract: images, provenance, menu field; (2) shared design reference and ADRs; (3) web; (4) Android, plus the extra cards created so far (BRG-009 to BRG-013, 5 cards in all) and 3 more cards for the square-images amendment of 2026-12-09: backend (images), web and Android. Web and Android can run in parallel after the backend/contract card; for the square-images cards web and Android run in parallel with the backend card. Merge order (owner): the backend PR is merged together with or after the web and Android PRs. Amended 2026-12-09 (was: "at most 4 cards").
- AC-X5: New libraries (for example Coil on Android, an icon package on web) are allowed; each is decided by the cto in an ADR approved by the owner.

## Out of Scope
- Any change to the order flow, order API, validation, error handling or total calculation (other than the `imagePath` on menu items and the static image route).
- Images for anything other than the 5 burgers (no images on My orders, no hero or background images, no logo).
- Image upload, admin screens, or any way to change images at runtime.
- New screens, new navigation destinations or layout changes.
- Dark mode, theme switching, animations and transitions.
- Mobile web / responsive requirements.
- Accessibility requirements beyond AC-V6.
- Localization.
- Changes to seeded names, descriptions, prices or the number of burgers, except the replacement of the Mushroom Burger by the Diner Burger (amendment 2026-12-09, AC-I10).
- Image optimisation pipelines, CDN, caching requirements.
- Web fonts and font downloads.

## Assumptions
The owner confirmed assumptions A1 to A10 as OK on 2026-12-08 ("Assumptions A1-A10: all OK"), with the clarification on A2 given below.
- ASSUMPTION: A1: "Images come from the server with the menu" means the menu response carries a reference to each burger's image, so both clients show the same image from one source. The mechanism is decided: static files served by the backend, referenced by a relative `imagePath`.
- ASSUMPTION: A2: Adding an image reference field to menu items, and serving the image files, is the only API change. Owner: "yes, adding the image field and serving the image files is allowed. The order flow, the order API and the total calculation must not change."
- ASSUMPTION: A3: Spec 0001 remains Approved; where 0002 supersedes a 0001 criterion (AC-M6 "text only", Out of Scope "Images of burgers") this is stated in AC-V5 and, at the owner's instruction, by a line under the status of spec 0001.
- ASSUMPTION: A4: Exactly one image per burger; the same image is used on web and Android (no per-platform variants).
- ASSUMPTION: A5: The "quantity buttons" are the per-burger + and - buttons on the Menu screen of each client.
- ASSUMPTION: A6: "Same layout and flow as today" means no element is added, removed or reordered other than the image, tab icons and app-name header.
- ASSUMPTION: A7: A device or browser running locally against the local backend is the only environment (as in spec 0001, AC-X6 and Out of Scope "Hosted deployment"), so image URLs are built from each client's own base address.
- ASSUMPTION: A8: "Images we create" is superseded by the owner's rule (answer 7): only CC0, Unsplash or Pexels licensed images; no AI-generated images. Superseded in part by the amendment of 2026-12-09: the owner's own images, including AI-generated ones she created, are allowed.
- A11 (amendment 2026-12-09): no longer an assumption; decided by the owner as criterion AC-I10 (menu position 4). See question 19.
- ASSUMPTION: A9: Existing ADRs 0001 to 0008 stay as they are; decisions on image loading in the clients, the design reference and palette, and new libraries need new or amended ADRs written by the cto and approved by the owner.
- ASSUMPTION: A10: The Android emulator and Chrome are used for manual verification, as in spec 0001.

## Amendment 2026-12-09: owner's image rules and menu change
Owner's message, 2026-12-09, relayed by ceo, verbatim:
"PR #17 (new Classic photo): don't merge it. Change of plan and of rules for the images.
Rule changes for spec 0002 and ADR 0009, decided by me:
- Cheese in the burger photos is allowed.
- AI-generated images I created myself are allowed.
Use my images in C:\Users\odeli\burger-demo\incoming-images: classic, double, spicy, mushroom, veggie.
Widen BRG-013 from the Classic photo only to all 5 images, on the same branch, so PR #17 gets updated.
- Resize them to the ADR 0009 format (800×600 JPEG, at most 200 KB). If that needs a new tool, ask me first.
- Update ADR 0009, docs/assets/LICENSES.md and spec 0002 with these rule changes, quoting this message.
- Don't commit the incoming-images folder; delete it after the files are copied."

Owner's follow-up answers, 2026-12-09, relayed by ceo (option labels she chose, verbatim):
- Double: "Pastrami burger.png (Recommended)"
- Spicy/Veggie: "Pickles + Wholemeal (Recommended)" (Spicy = "Hamburger with pickles.jpeg", Veggie = "Wholemeal hamburger.jpeg")
- Classic: "classic burger.jpeg"
- Provenance test: "Yes, update the test (Recommended)" (rows read e.g. source "owner-created (Ideogram AI), incoming-images/classic burger.jpeg", author "Odelia Nakache", license "Owner's own work"; the test also accepts that license and a non-URL source for it; all other checks stay)
- Mushroom: "Instead of the Mushroom Burger, I want you to create a burger based on the images in the folder." then "Replace the menu item" (remove the Mushroom Burger from the menu and add a new burger matching one of the remaining images; menu data, seed and some backend tests change; spec 0001/0002 amendment)
- New burger: "Diner Burger" ("Hamburger with sauce.jpeg"; name "Diner Burger", description "beef patty, cheddar, tomato relish, lettuce")
- Price: "Keep 50.00" (same as the Mushroom Burger, stored as 5000)

Criteria changed by this amendment: AC-I4, AC-I5, AC-I6, AC-I8 (reworded), AC-I10 (new); Out of Scope (seeded names item) and assumption A8 (amended), A11 (new). Spec 0001 carries a matching note on its Seed data item 4.

## Amendment 2026-12-09 (square images)
Owner's request, 2026-12-09, relayed by ceo, verbatim:
"I don't want the menu images cut. Change:
- ADR 0009: store the images square (800×800 JPEG, at most 200 KB), resized from my originals with no cropping.
- ADR 0010: show each image in a square box (aspect ratio 1:1), so the whole image is visible, with nothing cut off. The same on web and Android.
The cto proposes the ADR changes; stop for my acceptance. Then create the cards: backend (images), web and Android in parallel."

Owner's decisions, 2026-12-09, relayed by ceo, verbatim:
"1. Accepted: 800×800 JPEG, quality 85 (lower only if a file is over 200 KB), no cropping, from my originals.
2. (a) Light bars in #EDE4DA above and below the Double image.
3. Yes, keep LICENSES.md unchanged.
4. Yes, as wide as the card, capped at 320, centred.
5. Yes, code review plus my check by eye in Chrome.
6. Accepted, with the new square-box test.
7. Approved as described. Every changed test is listed in the report.
8. Yes, the pm amends the card limit and AC-I7.
Merge order: I'll merge the backend PR together with or after the web and Android PRs, as recommended.

ADR 0009, 0010, 0011 and 0012 amendments accepted."

Criteria changed by this amendment: AC-I7 (800x800, square, no cropping, Double padded with #EDE4DA bars, at most 200 KB), AC-I8 (note: originals from the owner's kept copies), AC-V7 (new: square whole-image box), AC-X2 (test-change rule), AC-X4 (card limit). The cto's proposals are ADR 0009 Amendment C, ADR 0010 Amendment A, ADR 0011 Amendment A, ADR 0012 Amendment A and design reference change P1. AC-I1 to AC-I6, AC-I9, AC-I10 are unchanged; `docs/assets/LICENSES.md` stays unchanged (decision 3).

## Amendment 2026-12-09 (responsive grid and header)
Approved-by: owner, 2026-12-09, relayed by ceo: "All recommended, and for decision 4: the cart and Place order bar widen with the new 1200 px column, so they line up with the grid.

Summary of my choices:
1. Breakpoints: 1 per row below 600 px, 2 from 600 to 1023 px, 3 from 1024 px.
2. Drop the 320 px cap on web; keep it on Android.
3. The grid stops growing at 1200 px, centred.
4. The cart and Place order bar widen with the 1200 px column.
5. My orders stays one card per row, 720 px, centred.
6. 16 px gap; cards in a row have the same height, with + / − along the bottom.
7. The "Burger Demo" title lines up with the left edge of the cards.
8. Tests as proposed; a test that breaks only because of the new layout may be changed and must be listed in the report.
9. A no-title-bar theme in the Android manifest; no enableEdgeToEdge().
10. Yes, 2 more cards, BRG-018 and BRG-019, in parallel.

Spec 0002 amendment, ADR 0010 Amendment B, ADR 0011 Amendment B, ADR 0012 Amendment B and design reference change P2 accepted."

Correction 2026-12-09: quote corrected to the owner's exact wording (the ceo had relayed "and" instead of the comma between "ADR 0011 Amendment B" and "ADR 0012 Amendment B").

The spec Status line above is unchanged. The owner's answers to the open questions of this amendment are recorded under Open Questions.

Owner's request, 2026-12-09, relayed by ceo, verbatim:
"Two visual fixes:
1. Web menu layout: the image is centred in a wide card with empty space on both sides, which I don't like. Change the web menu to a responsive grid of cards: 3 per row on desktop, 2 on tablet, 1 on mobile. Each card's square image fills the card's width, with nothing cut off. Android stays one card per row. Also add left and right padding to the "Burger Demo" header text on web; it currently touches the edge.
2. Android: yes, look into the two title bars. Only the orange "Burger Demo" header should show.
The cto proposes the ADR changes (0010, 0011) and stops for my acceptance. Then create the cards, run them, push and open the PRs without asking."

### Acceptance criteria added or changed
Web menu grid:
- AC-G1: On web, the Menu screen shows the burgers as a grid of cards. Below 600 px viewport width the grid has 1 card per row (mobile), from 600 px to 1023 px 2 cards per row (tablet), and from 1024 px 3 cards per row (desktop). Testable: at a viewport in each range, the number of cards sharing the first row equals 3, 2 and 1 respectively (with 5 burgers the rows hold 3+2, 2+2+1 and 1 each).
- AC-G2: On web, every burger card in the grid shows the same elements in the same order as before (image, name, description, price, quantity controls); no element is added, removed or reordered inside a card (AC-S5 still holds).
- AC-G3: On web, the cards in the grid are all the same width, and no card is stretched wider than its grid column. There is no empty space inside a card on both sides of the image (see AC-G4).
- AC-G4 (changes AC-V7 on web): On web, each burger image is shown in a square box (aspect ratio 1:1) that is as wide as the card content (it fills the card's width), and its height equals its width. The whole image is visible and nothing is cut off. The "capped at 320 px, centred" part of AC-V7 no longer applies on web (the cap is dropped on web). Testable: at each viewport width of AC-G1, the image box's width equals the card content width, its height equals its width, and the full 800x800 image is visible (no cropping). The owner checks by eye in Chrome. [MANUAL, owner]
- AC-G5: The placeholder box of AC-V3 (loading, failure, no `imagePath`) follows the same rule on web: square and as wide as the card content.
- AC-G6: When the browser window is resized across the breakpoints of AC-G1, the layout switches between 3, 2 and 1 columns without a page reload and without horizontal scrolling of the page. [MANUAL, owner]
- AC-G9 (maximum width): On web, the menu grid stops growing at a column width of 1200 px and is centred horizontally in the window. At a viewport wider than 1200 px the grid is 1200 px wide with equal free space on both sides. Testable: at a viewport of 1600 px, the grid width equals 1200 px and its left and right offsets from the window edges are equal.
- AC-G10 (gap): On web, the gap between cards in the grid, horizontal and vertical, is 16 px. Testable: the computed column gap and row gap of the grid are each 16 px.
- AC-G11 (equal height): On web, all cards in the same grid row have the same height, and the quantity controls (+ / −) sit along the bottom of each card. Testable: for each row, the cards' heights are equal and the bottoms of the quantity controls are aligned within the row, even when descriptions differ in length.
- AC-G12 (cart and Place order bar): On web, the quantity summary, cart and Place order bar use the same 1200 px column as the grid (AC-G9): their width equals the grid's width and their left and right edges line up with the grid's. Below 1200 px viewport width they fill the same width as the grid. Their content, text and behaviour are unchanged (AC-G7). Testable: at a viewport of 1600 px, the cart and Place order bar are 1200 px wide, and their left and right offsets equal the grid's.
- AC-G13 (My orders): On web, My orders stays one card per row (no grid), each card at most 720 px wide, centred horizontally. Testable: at a viewport of 1600 px, the My orders cards are 720 px wide and centred; at a viewport narrower than 720 px they fill the available width.

Web header:
- AC-H1: On web, the "Burger Demo" header text (AC-S1) lines up with the left edge of the cards: its left edge is at the same horizontal position as the left edge of the menu grid's cards (the 1200 px centred column of AC-G9, or the page's content edge below 1200 px). The orange header background still spans the full window width. The text never touches the left or right edge of the window at any viewport width of AC-G1 (there is horizontal padding on both sides at viewports narrower than the column). Testable: at viewports of 375 px, 800 px, 1100 px and 1600 px, the header text's left offset equals the first card's left offset and is greater than 0, and the header background width equals the window width. The owner checks by eye in Chrome. [MANUAL, owner]
- AC-H2: The header text, colour and the rest of the header (AC-S1, AC-S3) are otherwise unchanged.

Android:
- AC-A1: On Android, only the orange "Burger Demo" header is shown at the top of every screen (Menu and My orders). No other title bar, action bar or system-provided app bar is shown above or below it, so there is exactly one header. This is achieved with a no-title-bar theme in the Android manifest; `enableEdgeToEdge()` is not used. Testable: on a JVM test, the screen contains the text "Burger Demo" exactly once as a header and the window has no system action bar; the owner checks on the emulator. [MANUAL, owner]
- AC-A2: On Android, the Menu screen stays one card per row (no grid), in every orientation and screen size. Cards keep the order and elements of AC-S5.
- AC-A3: On Android, the image box rule of AC-V7 stays as it is (square, as wide as the card content, capped at 320 dp, centred). All other Android behaviour is unchanged.

Cross-cutting:
- AC-G7: Order flow, order API, validation, total calculation, quantity limits, the disabled controls while sending (AC-Q1 to AC-Q6) and all UI text are unchanged on both clients (AC-X1, AC-S6). Backend and contract do not change.
- AC-G8: Existing web and Android tests keep passing. Any change to an existing test, and every new test, is listed in the dev REPORT by file and test name. Test-change rule for this amendment: an existing test that fails only because of the new layout (grid, widths, header alignment, Android theme) may be changed; each such change is listed in the dev REPORT by file and test name with the reason. No other existing test may be changed.

### What this amendment changes in the existing text
- AC-V7: superseded on web by AC-G4 (the "capped at 320, centred" part no longer applies on web; the square, whole-image rule stays). AC-V7 is unchanged on Android (AC-A3). The AC-V7 text is kept above as history.
- AC-S5 ("layout and flow unchanged"): the web Menu card arrangement (grid) and the web header padding are explicit exceptions; the Android layout stays unchanged. Order of elements inside each card is unchanged (AC-G2).
- AC-S1 ("header on every screen"): on Android, strengthened by AC-A1 (exactly one header).
- Out of Scope, "New screens, new navigation destinations or layout changes": relaxed for the web Menu card layout and header padding only.
- Out of Scope, "Mobile web / responsive requirements": superseded for the web Menu screen by AC-G1 and AC-G6, and for the web cart, Place order bar and My orders widths by AC-G12 and AC-G13. It still applies to everything else.
- AC-X4 (card limit): raised by 2 cards for this amendment: BRG-018 and BRG-019, which run in parallel (web and Android). The total limit is now 10 cards; no further card may be added without the owner's approval.
- AC-X2: the test-change rule for this amendment is in AC-G8.
- All other acceptance criteria are unchanged.

### Assumptions for this amendment
- ASSUMPTION: A12: The grid applies only to the web Menu screen. The cart and Place order bar take the 1200 px column width (AC-G12) and My orders is one card per row, 720 px, centred (AC-G13); their content is otherwise unchanged.
- ASSUMPTION: A13: "Tablet" and "mobile" are viewport widths of the browser window (responsive width), not device detection.
- ASSUMPTION: A14: The "Android title bars" request means removing the extra system/action bar so the orange "Burger Demo" header remains; the orange header itself does not change.
- ASSUMPTION: A15: The image files (800x800) are not changed by this amendment.
- ASSUMPTION: A16: The web card's other content (name, description, price, quantity controls) keeps its current styling and text.

## Open Questions
Open since the 2026-12-09 amendment: none.

Open since the amendment 2026-12-09 (responsive grid and header): none. Answered 2026-12-09 (relayed by ceo; the numbers in brackets are the owner's merged decision numbers):
1. Resolved: breakpoints are 1 per row below 600 px, 2 from 600 to 1023 px, 3 from 1024 px (AC-G1) [decision 1].
2. Resolved: the 320 px image cap is dropped on web (AC-G4) [decision 2].
3. Resolved: the Android image box stays as it is, capped at 320 dp (AC-A3) [decision 2].
4. Resolved: the grid stops growing at 1200 px and is centred (AC-G9) [decision 3].
5. Resolved: the title lines up with the left edge of the cards; the orange background still spans the window (AC-H1) [decision 7].
6. Resolved: the cart and Place order bar widen with the 1200 px column (AC-G12) [decision 4].
7. Resolved: My orders stays one card per row, 720 px, centred (AC-G13) [decision 5].
8. Resolved: tests as proposed; a test that breaks only because of the new layout may be changed and is listed in the report (AC-G8, AC-X2) [decision 8].
9. Resolved: 2 more cards, BRG-018 and BRG-019, in parallel (AC-X4) [decision 10].
10. Resolved: 16 px gap; cards in a row have equal height with + / − along the bottom (AC-G10, AC-G11) [decision 6].
Also decided: Android uses a no-title-bar theme in the manifest and no `enableEdgeToEdge()` (AC-A1) [decision 9].

Answered 2026-12-09 (relayed by ceo):
19. Resolved: "where should the new Diner Burger appear in the menu?" Owner: "Position 4 (Recommended)", option text: "It takes the Mushroom Burger's place: Classic, Double, Spicy, Diner, Veggie." (AC-I10; assumption A11 closed).
20. Resolved: "orders already placed with the Mushroom Burger. What should My orders show for them?" Owner: "Show "Diner Burger"", option text: "Past Mushroom orders are relabelled as the Diner Burger." (AC-I10).
21. Resolved: "should their stored prices and totals stay exactly as they were when placed?" Owner: "Keep as placed (Recommended)", option text: "Only the item name changes. Every past order keeps its stored price and total." (AC-I10).

Earlier: questions 1 to 18 were answered by the owner on 2026-12-08 (relayed by ceo) and are recorded as follows:
1. Resolved: static files served by the backend (AC-I2).
2. Resolved: a relative path in a field named `imagePath`; each client builds the full URL from its own base address (AC-I1, AC-V1).
3. Resolved: the field and the static image route are added to the contract; no caching requirements (AC-I9).
4. Resolved: the seed updates existing burgers with their image (AC-I3).
5. Resolved: a neutral placeholder box while loading or on failure; name and details still show (AC-V3).
6. Resolved: alt text equals the burger name; other accessibility stays out of scope (AC-V6).
7. Resolved: CC0, Unsplash or Pexels license only; no CC-BY, no AI-generated images; the team proposes 5 images with source links and the owner approves them at Gate 2 (AC-I6, AC-I8).
8. Resolved: `docs/assets/LICENSES.md`, a table with file, source URL, author and license; also covers icons and fonts (AC-I5).
9. Resolved: `backend/public/images/`, WebP or JPEG, at most 200 KB each, about 800x600 (AC-I7).
10. Resolved: "Burger Demo", text only (AC-S1).
11. Resolved: one design reference document, defined by the cto in an ADR (AC-S9).
12. Resolved: same color values on both clients; brand color a warm orange, exact palette proposed by the cto; system fonts only, no font downloads (AC-S3, AC-S7).
13. Resolved: disable + and - and the Place order button; the button shows "Sending…" while sending (AC-Q1, AC-Q4, AC-Q6).
14. Resolved: Material icons on both clients; Menu: restaurant icon; My orders: receipt icon; images only on the menu (AC-T1, AC-V5).
15. Resolved: new libraries allowed, each decided by the cto in an ADR (AC-X5).
16. Resolved: static styling only, no animations (AC-S8).
17. Resolved: spec 0001 is formally amended with a line under its status saying it is superseded in part by spec 0002.
18. Resolved: the 4-card split is OK (AC-X4).
