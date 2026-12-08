Status: Accepted
Accepted-by: owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."
Amended (Amendment A, image rules, Accepted): owner, 2026-12-09, see the section "Amendment A" and its Accepted-by line.
Amended (Amendment B, Diner Burger technical choices, Accepted): owner, 2026-12-09, see the section "Amendment B" and its Accepted-by line.
Amended (Amendment C, square uncropped images, Accepted): owner, 2026-12-09, see the section "Amendment C" and its Accepted-by line.

# 0009 Burger images: static route, `imagePath`, seed and provenance

Date: 2026-12-08
Spec: docs/specs/0002-visual-polish.md (AC-I1 to AC-I9, AC-T4, AC-X1, AC-X2; AC-I10 and the amended AC-I4 to AC-I8 of the 2026-12-09 amendment)
Related: ADR 0005 (data model and seed), ADR 0006 (API shape), ADR 0007 (backend test database), ADR 0010 (design reference), ADR 0011 (web), ADR 0012 (Android)
Amends (only if accepted): ADR 0005 section 1 (`burgers` gets `imagePath`) and ADR 0006 sections 1 and 2 (static image route, `MenuItem.imagePath`). The amendment lines are added to those ADRs only after the owner accepts this ADR.

## Context
Spec 0002 requires one image per seeded burger, served as static files by the backend from `backend/public/images/` (AC-I2), referenced by a relative `imagePath` on each menu item (AC-I1), with the seed updating existing burgers (AC-I3), image provenance in `docs/assets/LICENSES.md` (AC-I5), licenses CC0, Unsplash or Pexels only (AC-I6), JPEG or WebP at most 200 KB, about 800x600 (AC-I7), owner approval of the 5 images at Gate 2 (AC-I8), and the field and route in the contract (AC-I9).

Facts in the repository:
- `backend/src/app.ts` registers all routes inside one plugin with `prefix: "/api/v1"` (`API_PREFIX`); `buildApp()` is used by both `server.ts` and the tests (`app.inject`, ADR 0007).
- Installed Fastify is 5.12.8. No static-file plugin is installed.
- `seedMenu()` already upserts each seed burger with `$set` of all seed fields (ADR 0005 section 2), so any new seed field reaches existing documents on the next start or `npm run seed -w backend`.
- `toMenuItem()` maps documents to API objects in one place.
- The contract's only server is `/api/v1`. Android generates `DefaultApi` from every operation in the contract (ADR 0001 section 5); OpenAPI Generator 7.28.0 skips operations marked `x-internal: true` (verified in the cached `openapi-generator-7.28.0.jar`: `DefaultGenerator` logs "Operation ... not generated since x-internal is set to true").
- The web client reaches the backend only through the Vite dev proxy rule `/api` (ADR 0006 section 5); Android reaches it at `http://10.0.2.2:3000` (ADR 0003).

## Decision

### 1. Static route
- Add `@fastify/static` **11.0.0** (MIT, latest on npm; its plugin declaration requires `fastify: '5.x'`, compatible with the installed 5.12.8; checked with `npm view` and the published tarball on 2026-12-08) as a `dependency` of `backend`. The only change from 10.x to 11.0.0 in `package.json`/`index.js` is the default `dotfiles: 'ignore'` (safer).
- `buildApp()` registers it **at the root, outside the `/api/v1` plugin**: `prefix: "/images/"`, `root` = the absolute path of `backend/public/images` resolved from the module location (`new URL("../public/images", import.meta.url)`, which is the same folder from `src/app.ts` under `tsx` and from `dist/app.js` after `tsc`), `decorateReply: false`, `index: false`, `list` not set (no directory listing).
- Image URLs are therefore `http://<backend host>:3000/images/<file>`. Content types come from the plugin's MIME lookup (`image/jpeg` for `.jpg`, `image/webp` for `.webp`). An unknown file returns Fastify's default `404` body (the existing `Error` shape). The plugin's default `Cache-Control`/`ETag`/`Last-Modified` headers are left as they are; no caching requirement is added (spec Out of Scope).
- The images are not part of the versioned JSON API: the route is not under `/api/v1`.

### 2. Files
- Exactly 5 files, one per burger, named by burger id: `backend/public/images/{classic,double,spicy,mushroom,veggie}.jpg`.
- Format **JPEG**, 800x600 (center crop), at most 200 KB each. The files are fetched at that size and format directly from the source CDN using its documented resize parameters (Unsplash: `?w=800&h=600&fit=crop&fm=jpg&q=75`; Pexels: `?auto=compress&cs=tinysrgb&w=800&h=600&fit=crop`), so no image tooling or npm dependency is needed. If a file exceeds 200 KB, the quality parameter is lowered and the file fetched again.
- Files are downloaded only after the owner approves the candidates (section 6, AC-I8).
- **Amended 2026-12-09 (Amendment A, Accepted):** the CDN fetch above no longer applies. The 5 files are made from the owner's own image files in `incoming-images` (section 6) with Pillow 11.3.0 (Python), which is already installed, so no new tool is added (no npm dependency, nothing committed for the conversion): center crop to 4:3, resize to exactly 800x600 with `LANCZOS`, convert to `RGB`, save as baseline JPEG with `quality=85, optimize=True` and no EXIF or other metadata (Pillow writes none unless passed). If a file exceeds 200 KB, quality is lowered in steps of 5 down to 60; if it still exceeds 200 KB, the dev stops and reports `BLOCKED`. The file names are `classic.jpg`, `double.jpg`, `spicy.jpg`, `diner.jpg` and `veggie.jpg` (Amendment B1, Accepted); `mushroom.jpg` is deleted. The `incoming-images` folder is never committed and is deleted after the files are copied (owner's instruction).

### 3. Data model and seed (amends ADR 0005 section 1)
- `Burger` gets `imagePath: string` (optional in the Mongoose schema, matching the contract). `SeedBurger` and `SEED_BURGERS` in `backend/src/menu/seed-data.ts` get `imagePath: "/images/<id>.jpg"` for each burger. Names, descriptions, prices, positions and ids are unchanged (AC-I4), except menu item 4 (spec 0002 AC-I10; id `diner`, file `diner.jpg` and seed handling per Amendment B, Accepted).
- `seedMenu()` keeps its upserts (amended by Amendment B2, Accepted: non-seed burgers are deleted before the upserts): its `$set` of all seed fields adds `imagePath` to burgers already in the database (AC-I3), and the second run still leaves exactly 5 burgers.

### 4. API (amends ADR 0006 sections 1 and 2)
- `MenuItem` gets `imagePath` (string, **optional**: not listed in `required`; pattern `^/images/[a-z0-9-]+\.(jpg|webp)$`, example `/images/classic.jpg`), described as "path of the burger image on the server's origin (not under `/api/v1`); clients resolve it against their own server address; when it is missing, clients show the image placeholder". `toMenuItem()` adds it when the document has one and omits the property otherwise (never `null` or `""`). Every seeded burger has it (section 3), so the backend always returns it in practice. No other schema, status code or validation changes (AC-X1).
- Clients treat a missing `imagePath` exactly like an image that failed to load: the placeholder box is shown and nothing else on the card changes (ADR 0010 section 5, ADR 0011 section 3, ADR 0012 section 5).
- The contract documents the static route as path `/images/{fileName}`, operationId `getBurgerImage`, with a path-level `servers: [{ url: / }]` override (the file is on the origin, not under `/api/v1`), `security: []`, responses `200` (`image/jpeg` and `image/webp`, `type: string`, `format: binary`) and `404` (`Error`), and **`x-internal: true`** so that OpenAPI Generator does not add it to Android's `DefaultApi`. The contract `info.version` goes from 0.2.0 to 0.3.0.
- The contract is written by the cto after this ADR is accepted (Ground Rule 7), on branch `0002-visual-polish-design`, and checked with Lint contract and `android/gradlew -p android :app:openApiGenerate` (the generated `DefaultApi` must be unchanged; `MenuItem` gains the nullable `imagePath: kotlin.String? = null`, so existing Android code and tests that build `MenuItem` without it still compile).

### 5. Provenance (`docs/assets/LICENSES.md`, AC-I5, AC-T4)
- One Markdown table with columns `file`, `source URL`, `author`, `license`. Rows: one per image file; one per icon (restaurant, receipt; source and license fixed in ADR 0010, files named in ADRs 0011 and 0012); one row for fonts stating "system fonts only, no font files bundled".
- The whole file is written by the backend card (it owns the images and the icon sources are already fixed by ADR 0010), so the parallel web and Android cards do not edit it.
- A backend Vitest test (AC-I5, AC-I7) reads `backend/public/images/` and `../docs/assets/LICENSES.md` and asserts: every image file has a row; every row has non-empty source URL, author and license; every license is one of `CC0`, `Unsplash License`, `Pexels License` (icons: `Apache-2.0`; fonts row: `n/a`); every image is `.jpg` or `.webp` and at most 200 KB; there are exactly 5 image files and each seed `imagePath` points to one of them.
- **Amended 2026-12-09 (Amendment A, Accepted):** the license `Owner's own work` is added to the allowed image licenses. For a row with that license the source cell is text, not a URL, in the form `owner-created (<tool>), incoming-images/<original file name>` (for example `owner-created (Ideogram AI), incoming-images/classic burger.jpeg`), and the author is `Odelia Nakache`; the tool name is the one the owner or the ceo gives for each file; when the owner names no tool, the source is `owner-created, incoming-images/<original file name>` (no parentheses). Tools per file (2026-12-09, relayed by ceo): the EXIF of the 4 JPEGs names Ideogram AI, so Classic, Spicy, Diner and Veggie are `owner-created (Ideogram AI), incoming-images/<file>`; for `Pastrami burger.png` the owner answered "My own photo or design", so the Double row is `owner-created, incoming-images/Pastrami burger.png` with no tool named. Every row with another license still needs a source starting with `https://`. In `backend/test/images.test.ts` the change is limited to: add `Owner's own work` to `IMAGE_LICENSES`, and require `^https://` for the source only when the license is not `Owner's own work` (for that license: the source starts with `owner-created` followed by ` (` or `,`, and contains `incoming-images/`, and the author is `Odelia Nakache`). All other checks stay. The table header stays `file | source URL | author | license` (AC-I5 names these columns).

### 6. Image candidates (for owner approval at Gate 2, AC-I8)
Selection rules: Unsplash (Unsplash License), Pexels (Pexels License) or a CC0 source only; no CC-BY, no AI-generated image (the source page must not be labelled as AI-generated); landscape, burger clearly visible, no people, no text, logos or watermarks; similar light and background across the 5 so the menu looks consistent; each matches its burger's description (ADR 0005 seed data).

Owner's criteria (2026-12-08, relayed by ceo, verbatim): "The cto picks 5 images: only the burger, no people, clean background, CC0 or Unsplash/Pexels license. Send me the 5 links with a short description, and I'll approve them."

| Burger (id) | File | Source page URL | Author | License | Description (from page text) | Fit note | Status |
|---|---|---|---|---|---|---|---|
| Classic Burger (`classic`) | `/images/classic.jpg` | https://unsplash.com/photos/burger-with-patty-and-lettuce-yVFr_D_PxkQ | Carlos Davila Cepeda (@tomatetv) | Unsplash License ("Free to use under the Unsplash License", not Unsplash+) | "Burger with patty and lettuce"; alt "burger with patty and lettuce"; tags burguer, food, burger | Patty and lettuce named; tomato not stated. Page text names no people, hands or cheese and no AI label (checked by the ceo, 2026-12-09; image not viewed). CDN base `https://images.unsplash.com/photo-1595531172949-30922c28a240`. | Approved by the owner under her conditional instruction (2026-12-09; condition met as far as page text shows) |
| Double Burger (`double`) | `/images/double.jpg` | https://unsplash.com/photos/tasty-burger-with-sliced-onion-and-sesdame-nk7PHx085lo | Rasmus Gundorff Sæderup | Unsplash License | "Tasty burger with sliced onion and sesdame"; tags beef, onion, lettuce, tomato, ketchup, patty, bun | Closest match: beef and onion named; two patties and pickles not stated. | Approved by the owner (2026-12-08) |
| Spicy Burger (`spicy`) | `/images/spicy.jpg` | https://unsplash.com/photos/burger-with-lettuce-and-tomatoes-on-white-ceramic-plate-xwKiibCm0OE | Omar Gattis | Unsplash License | "burger with lettuce and tomato on white ceramic plate"; description "Jalapeno Bison Burger"; tags jalapeno, lettuce, bison | Closest match: jalapeños named; bison patty instead of beef. | Approved by the owner (2026-12-08) |
| Mushroom Burger (`mushroom`) | `/images/mushroom.jpg` | https://www.pexels.com/photo/gourmet-mushroom-burger-with-fries-on-plate-28647010/ | Atakan Tok | Pexels License (page shows "Free", linking to the Pexels license page) | "Delicious gourmet mushroom burger with fries served on a white plate"; 9504x6336 | Closest match: mushrooms named; fries in frame. Landscape. | Approved by the owner (2026-12-08) |
| Veggie Burger (`veggie`) | `/images/veggie.jpg` | https://www.pexels.com/photo/burger-with-lettuce-and-tomato-3607284/ | Grooveland Designs | Pexels License (page shows "Free", linking to the Pexels license page) | "Delicious veggie burger with sesame bun, fresh lettuce, and tomatoes."; 3524x1982 | Veggie burger, lettuce and tomato named. Landscape. | Approved by the owner (2026-12-08) |

Approved-by: owner, 2026-12-08, relayed by ceo: "(a) Accept the closest matches. Approved photos: - Classic: https://unsplash.com/photos/burger-with-lettuce-and-tomato-D4GjwNpXtV0 - Double: https://unsplash.com/photos/tasty-burger-with-sliced-onion-and-sesdame-nk7PHx085lo - Spicy: https://unsplash.com/photos/burger-with-lettuce-and-tomatoes-on-white-ceramic-plate-xwKiibCm0OE - Mushroom: https://www.pexels.com/photo/gourmet-mushroom-burger-with-fries-on-plate-28647010/ - Veggie: https://www.pexels.com/photo/burger-with-lettuce-and-tomato-3607284/ I looked at each photo: no visible cheese, no people, no logos. Photos approved."

Classic replacement on 2026-12-09: the previous Classic photo, https://unsplash.com/photos/burger-with-lettuce-and-tomato-D4GjwNpXtV0 (Nathan Dumlao, Unsplash License), was replaced by https://unsplash.com/photos/burger-with-patty-and-lettuce-yVFr_D_PxkQ (Carlos Davila Cepeda) on the owner's instruction of 2026-12-09 (quoted below), because the owner found hands holding the burger and visible cheese in the previous photo. The file name `/images/classic.jpg` is unchanged; the file and the `docs/assets/LICENSES.md` row are replaced by card BRG-013.

Approved-by: owner, 2026-12-09, relayed by ceo: "The Classic photo fails my rules: it shows hands holding the burger and visible cheese. Replace it with the Classic backup (https://unsplash.com/photos/burger-with-patty-and-lettuce-yVFr_D_PxkQ) if its page shows no people and no cheese; otherwise ask me. Record the change in ADR 0009 and docs/assets/LICENSES.md."

How the rows were checked (2026-12-08): the owner allowed WebSearch and WebFetch for unsplash.com, images.unsplash.com, www.pexels.com and images.pexels.com. The cto run had no web tools, so the ceo opened each source page with a web-fetch agent and read page text only (title, alt text, photographer, license line); the images themselves were not viewed. No page was labelled AI-generated or Unsplash+. Unsplash pages showed no pixel dimensions. "No people", "no text, logos or watermarks", "clean background" and a consistent look across the 5 are therefore not verified for any row.

Approval step (AC-I8): the owner opens each of the 5 links and checks the image visually against the criteria above; the owner's approval of the five rows (or a swap to a backup or another link) is the approval. Until then no image file is downloaded or committed (section 2).

**Amended 2026-12-09 (Amendment A, Accepted): the table above is superseded.** All 5 stock photos are replaced by the owner's own images. This includes the yVFr_D_PxkQ Classic photo, which was committed only on branch `card/BRG-013-classic-photo` (PR #17, not merged) and never reached `main`. The selection rules above change as the owner decided: cheese in the burger photos is allowed, and AI-generated images the owner created herself are allowed (license `Owner's own work`). The Mushroom Burger is replaced on the menu by the Diner Burger (spec 0002 AC-I10). The images were chosen by the owner, so no further Gate 2 approval of sources is needed (spec 0002 AC-I8, amended).

| Burger | Owner's file in `incoming-images` | Source size and format | Crop box (left, top, right, bottom) before resize to 800x600 | Target file | Source cell in `docs/assets/LICENSES.md` |
|---|---|---|---|---|---|
| Classic Burger | `classic burger.jpeg` | 1024x1024 JPEG | (0, 128, 1024, 896) | `classic.jpg` | `owner-created (Ideogram AI), incoming-images/classic burger.jpeg` |
| Double Burger | `Pastrami burger.png` | 770x501 PNG, RGBA with alpha 255 everywhere (fully opaque, so the RGB conversion loses nothing); upscaled about 1.2x after the crop | (51, 0, 719, 501) | `double.jpg` | `owner-created, incoming-images/Pastrami burger.png` (owner: "My own photo or design"; no AI tool named) |
| Spicy Burger | `Hamburger with pickles.jpeg` | 1024x1024 JPEG | (0, 128, 1024, 896) | `spicy.jpg` | `owner-created (Ideogram AI), incoming-images/Hamburger with pickles.jpeg` |
| Diner Burger (replaces Mushroom) | `Hamburger with sauce.jpeg` | 1024x1024 JPEG | (0, 128, 1024, 896) | `diner.jpg` (Amendment B1, Accepted) | `owner-created (Ideogram AI), incoming-images/Hamburger with sauce.jpeg` |
| Veggie Burger | `Wholemeal hamburger.jpeg` | 1024x1024 JPEG | (0, 128, 1024, 896) | `veggie.jpg` | `owner-created (Ideogram AI), incoming-images/Wholemeal hamburger.jpeg` |

A dry run by the cto on 2026-12-09 (in memory, nothing written) with the section 2 parameters gave 89366, 80451, 89295, 91053 and 92515 bytes in the order of the table, all under 200 KB at quality 85. The square images lose 128 px at the top and at the bottom; the owner checks the result visually on PR #17. The `docs/assets/LICENSES.md` rows follow section 5 (amended), one per target file.

## Amendment A (2026-12-09): owner's image rules
Status: Accepted
Accepted-by: owner, 2026-12-09, relayed by ceo: "PR #17 (new Classic photo): don't merge it. Change of plan and of rules for the images. Rule changes for spec 0002 and ADR 0009, decided by me: - Cheese in the burger photos is allowed. - AI-generated images I created myself are allowed. Use my images in C:\Users\odeli\burger-demo\incoming-images: classic, double, spicy, mushroom, veggie. Widen BRG-013 from the Classic photo only to all 5 images, on the same branch, so PR #17 gets updated. - Resize them to the ADR 0009 format (800×600 JPEG, at most 200 KB). If that needs a new tool, ask me first. - Update ADR 0009, docs/assets/LICENSES.md and spec 0002 with these rule changes, quoting this message. - Don't commit the incoming-images folder; delete it after the files are copied."

Owner's follow-up answers, 2026-12-09, relayed by ceo (as recorded in spec 0002, section "Amendment 2026-12-09"): Classic = "classic burger.jpeg"; Double = "Pastrami burger.png (Recommended)"; Spicy/Veggie = "Pickles + Wholemeal (Recommended)"; provenance test = "Yes, update the test (Recommended)"; Mushroom = "Instead of the Mushroom Burger, I want you to create a burger based on the images in the folder." then "Replace the menu item"; new burger = "Diner Burger" ("Hamburger with sauce.jpeg", description "beef patty, cheddar, tomato relish, lettuce"); price = "Keep 50.00".

What Amendment A changes in this ADR (accepted by the owner's words above; the cto chose only the conversion parameters, which follow the format the owner named):
- Section 2: images come from the owner's files, center-cropped to 4:3 and resized to 800x600 JPEG with Pillow 11.3.0 (already installed; no new tool), at most 200 KB, no metadata.
- Section 5: license `Owner's own work` allowed with a non-URL source text and author `Odelia Nakache`; the provenance test is updated only for that.
- Section 6: the 5 stock photos (and the yVFr_D_PxkQ Classic, never on `main`) are replaced by the owner's 5 images; cheese allowed; owner-created AI images allowed.
- Unchanged: the route, `imagePath`, its pattern and optionality, the 5-images rule, JPEG at most 200 KB, and the `incoming-images` folder is not committed.

## Amendment B (2026-12-09): Diner Burger technical choices
Status: Accepted
Accepted-by: owner, 2026-12-09, relayed by ceo: "New id "diner" (Recommended)"; "One-off rewrite (Recommended)"; "Yes, 0.3.1 (Recommended)"
(The cto's choices for what spec 0002 AC-I10 leaves to the cto. The owner's answers: B1 "New id "diner" (Recommended)", which includes B2 (the seed removes the old Mushroom entry first, since position 4 can only be held by one burger); B3 "One-off rewrite (Recommended)"; B4 "Yes, 0.3.1 (Recommended)". B2 is accepted as part of B1.)

Facts checked on branch `card/BRG-013-classic-photo` @ ca6affc:
- Orders embed a snapshot per line: `burgerId`, `name`, `quantity`, `unitPrice` (`backend/src/orders/order.model.ts`; ADR 0005 "Snapshots": "Later menu changes do not alter stored orders (A6)" and "Orders are never touched by the seed"). `GET /orders` returns the stored `name` (`toOrder()` in `backend/src/orders/order.service.ts`). So a past Mushroom order shows "Mushroom Burger" until its stored `name` changes.
- `seedMenu()` (`backend/src/menu/menu.service.ts`) runs the upserts first and `deleteMany` of non-seed ids second. `burgers.position` has a unique index (`backend/src/menu/burger.model.ts`). With a new id at position 4, the upsert of the new burger runs while the old `mushroom` document still holds position 4, so an existing database fails with a duplicate key error (E11000).
- Image file names are bound to burger ids by tests: `backend/test/images.test.ts` expects `/images/<id>.jpg` (AC-I1, AC-I3) and the file list `<id>.jpg` (AC-I7).
- "mushroom" / "Mushroom Burger" appear in: `backend/src/menu/seed-data.ts`, `backend/test/menu.test.ts` (AC-M4 name list, AC-M5 expected values), `contracts/openapi.yaml` (menu response example, `MenuItem.id` description "classic, double, spicy, mushroom, veggie"), `backend/public/images/mushroom.jpg`, `docs/assets/LICENSES.md`, and ADR 0005 (ids). No web or Android source or test names it.

B1. Burger id and image file name: **new id `diner`, file `backend/public/images/diner.jpg`, `imagePath` `/images/diner.jpg`, position 4**, name, description and price as in spec 0002 AC-I10. `mushroom.jpg` is deleted. Ids and file names stay consistent with every other burger, and the existing id-based tests need no special case.

B2. Seed replacement (accepted as part of B1): `seedMenu()` runs `deleteMany({ _id: { $nin: seedIds } })` **before** the upserts instead of after. The `mushroom` document is removed first, then `diner` is inserted at position 4 without a unique-index conflict. Seeding stays idempotent and still leaves exactly the 5 seed burgers (AC-M3, AC-I3, AC-I10). `seedMenu()` is still the only menu writer, at server start and in `npm run seed -w backend`.

B3. Past orders: a one-time, idempotent data migration in the orders module rewrites the stored lines of replaced burgers. Data: `REPLACED_BURGERS = [{ from: "mushroom", to: "diner" }]` in `backend/src/menu/seed-data.ts`; the new name is read from the `SEED_BURGERS` entry of `to`, not written twice. Function: `relabelReplacedBurgers()` in `backend/src/orders/order.service.ts`, one `Order.updateMany({ "items.burgerId": from }, { $set: { "items.$[line].burgerId": to, "items.$[line].name": <name of to> } }, { arrayFilters: [{ "line.burgerId": from }] })` per entry. It changes only `burgerId` and `name` of the matching lines. `quantity`, `unitPrice`, `total`, `status`, `createdAt` and the other lines stay as stored (owner's answer 21). A second run matches nothing. `server.ts` and `seed.ts` call it right after `seedMenu()`. Past orders then show "Diner Burger" in `GET /orders` and in both clients with no client change (owner's answer 20).
This amends ADR 0005 ("Later menu changes do not alter stored orders", "Orders are never touched by the seed"): a burger that the owner replaces is relabelled in past orders by this explicit migration. All other menu changes still leave orders alone. The amendment line is in ADR 0005 (added 2026-12-09 with the owner's B3 answer).

B4. Contract (written by the cto on 2026-12-09 after acceptance, checked with Lint contract and `openApiGenerate`): menu response example item 4 becomes `diner` / `Diner Burger` / `beef patty, cheddar, tomato relish, lettuce` / `5000` / `/images/diner.jpg`. `MenuItem.id` description becomes "Stable burger id (classic, double, spicy, diner, veggie)". `OrderItem.name` description becomes "Burger name at order time; lines of a burger the owner replaced show the replacement's id and name (spec 0002 AC-I10)". `OrderItem.burgerId` description says the same. `info.version` 0.3.0 → 0.3.1. Only descriptions and examples change: no schema, field, status code or validation (AC-X1). The generated Android `DefaultApi` and models are unchanged except KDoc text.

Tests (backend card BRG-013; each changed existing test is listed in the dev REPORT, AC-I4):
- Changed: `backend/test/menu.test.ts` AC-M4 (name list) and AC-M5 (expected item 4). `backend/test/images.test.ts` provenance test per section 5 (Amendment A). The id-based image tests pass unchanged with `diner`.
- New: seeding a database that holds the old `mushroom` burger at position 4 yields exactly 5 burgers, no `mushroom`, and `diner` at position 4 with the AC-I10 values. Relabelling: an order with a `mushroom` line and another line gets `burgerId` `diner` and name "Diner Burger" on that line only; `unitPrice`, `quantity`, `total` and the other line are unchanged; a second run changes nothing (`modifiedCount` 0); `GET /api/v1/orders` shows "Diner Burger" and never "Mushroom Burger".
- Web and Android: no change (no fixture names `mushroom`).

Alternatives for Amendment B:
- **Id**
  - **New id `diner` (recommended).** Pros: id, name and file name match; no misleading `mushroom` id stays in the API. Cons: needs B2, a migration of order `burgerId`s (B3), and contract example text.
  - **Keep id `mushroom` with the new name (file `mushroom.jpg`).** Pros: the existing upsert changes the document in place (no B2); past orders only need a name relabel; the contract changes only the example values. Cons: a Diner Burger with id and image file `mushroom` is permanently misleading in the API, in the files and in tests.
- **Past orders**
  - **One-time stored-data migration (recommended).** Pros: stored data matches what is shown; no permanent code path in `toOrder()`; unit prices and totals are not touched. Cons: rewrites order history once; it cannot be undone without a backup (the original name is only in git history and this ADR).
  - **Read-time mapping in `toOrder()` (stored data unchanged).** Pros: reversible; no data write. Cons: a permanent special case in every order response; stored data and API differ.
  - **Read-time join of every line to the current menu name.** Pros: general. Cons: ends name snapshots for all burgers (ADR 0005), and every future rename changes history; not asked for.

## Amendment C (2026-12-09): square, uncropped images
Status: Accepted
Accepted-by: owner, 2026-12-09, relayed by ceo: "1. Accepted: 800×800 JPEG, quality 85 (lower only if a file is over 200 KB), no cropping, from my originals." "2. (a) Light bars in #EDE4DA above and below the Double image." "3. Yes, keep LICENSES.md unchanged." "7. Approved as described. Every changed test is listed in the report." "Merge order: I'll merge the backend PR together with or after the web and Android PRs, as recommended." "ADR 0009, 0010, 0011 and 0012 amendments accepted."

Owner's request, 2026-12-09, relayed by ceo, verbatim:
"I don't want the menu images cut. Change:
- ADR 0009: store the images square (800×800 JPEG, at most 200 KB), resized from my originals with no cropping.
- ADR 0010: show each image in a square box (aspect ratio 1:1), so the whole image is visible, with nothing cut off. The same on web and Android.
The cto proposes the ADR changes; stop for my acceptance. Then create the cards: backend (images), web and Android in parallel."

Facts checked by the cto on 2026-12-09:
- The `incoming-images` folder was deleted (Amendment A). Identical copies of the 5 originals (same pixel sizes and EXIF dates, per the ceo) are in the owner's local Downloads folder, subfolder `images` (`%USERPROFILE%\Downloads\images`). Pixel sizes read with Pillow 11.3.0: the 4 Ideogram JPEGs are 1024x1024 RGB; `Pastrami burger.png` is 770x501 RGBA with alpha 255 everywhere (fully opaque).
- The committed files are 800x600 center crops (Amendment A, section 2): the square originals lose 128 px at the top and bottom, and the Pastrami image loses 51 px left and right.
- The edge colors of every original are mid to dark browns and greys (mean of an 8 px strip between about `#282B35` and `#837A65`); no original has a white or light background.
- `backend/test/images.test.ts` checks count, names, `.jpg`, JPEG magic bytes and size <= 200 KB (AC-I7), but **no pixel dimensions**. The `about 800x600` rule of AC-I7 is not tested today.

C1. Format (replaces the Amendment A text of section 2 for size and crop; everything else in section 2 stays): each of the 5 files is **800x800 baseline JPEG, at most 200 KB, made without any cropping**. Conversion with Pillow 11.3.0 (already installed; no new tool, nothing committed for the conversion): open the original, convert to `RGB`, make it square without cropping (the 4 square originals are already square; `Pastrami burger.png` per decision C2), resize to exactly 800x800 with `LANCZOS`, save with `quality=85, optimize=True` and no EXIF or other metadata. Size rule unchanged: if a file exceeds 200 KB, quality is lowered in steps of 5 down to 60; if it still exceeds 200 KB, the dev stops and reports `BLOCKED`. File names, ids, `imagePath` values, the route and the contract are unchanged (`/images/<id>.jpg`; no contract change, `info.version` stays 0.3.1).

C2. `Pastrami burger.png` (Double) is 770x501, so it cannot become square without either cropping, padding or a new original. **Decided by the owner (2026-12-09): option (a), light bars in `#EDE4DA` above and below** ("2. (a) Light bars in #EDE4DA above and below the Double image."). **C2-a: pad to square with the design reference color `placeholder` `#EDE4DA`**: paste the 770x501 RGB image centered on a 770x770 canvas filled with `#EDE4DA` (134 px band above, 135 px below), then resize to 800x800 (upscale about 1.04x). No pixel of the original is removed; the bands have the same color as the placeholder box the clients draw behind every image (ADR 0010, Amendment A), so the Double image looks like the photo sitting inside its box.

C3. Dry run (cto, 2026-12-09, in memory with Pillow 11.3.0, nothing written; parameters of C1, quality 85): classic 106217 bytes, double 77519 (C2-a, `#EDE4DA` padding; 77655 with `#FFFFFF`; 72121 for an 800x521 file under C2-c), spicy 108353, diner 113987, veggie 111752. All are under 200 KB (204800 bytes) at quality 85, so no quality step-down is expected.

C4. Provenance (section 5 and the `docs/assets/LICENSES.md` rows): **unchanged** (accepted by the owner, 2026-12-09: "3. Yes, keep LICENSES.md unchanged."). The source cells keep `owner-created (Ideogram AI), incoming-images/<original file name>` and `owner-created, incoming-images/Pastrami burger.png`. They name the original files, which are byte-identical copies of those now in the Downloads folder; the `incoming-images/` prefix stays as the provenance label, so the provenance test needs no change. No machine path (the Downloads location) is written to `LICENSES.md` or to any other tracked file except as the generic `%USERPROFILE%\Downloads\images` in this ADR; the exact folder is given to the dev in the ceo brief. With C2-a (accepted) the Double row is still `Owner's own work` (the padding adds no third-party content).

C5. The section 6 table (Amendment A) gets no new crop box column; for every row the conversion is "no crop, resize to 800x800" (Double: per C2). The Amendment A crop boxes `(0, 128, 1024, 896)` and `(51, 0, 719, 501)` no longer apply.

C6. Tests (backend card; listed in the dev REPORT per spec 0002 AC-I4):
- Existing tests: **no change.** `images.test.ts` checks no dimensions; count, names, `.jpg`, magic bytes, 200 KB and provenance stay as they are.
- New test in `backend/test/images.test.ts` (AC-I7 as amended by the pm): every file in `backend/public/images/` is exactly 800x800. The test reads width and height from the JPEG start-of-frame marker (`SOF0` `0xFFC0` or `SOF2` `0xFFC2`: height at offset 5, width at offset 7, big-endian 16-bit, after walking the marker segments from offset 2) with `node:fs` only; no new dependency.

C7. Consequences: the 5 JPEGs in `backend/public/images/` are replaced (same names); `docs/assets/LICENSES.md` is not changed (C4); no seed, model, API or contract change. Clients show the images in a square box with the whole image visible (ADR 0010 Amendment A, ADR 0011 Amendment A, ADR 0012 Amendment A). Until the client cards are merged, an 800x800 image in the current 160-high cover/crop box is cropped more than today (top and bottom), so the backend card's PR is merged together with, or after, the client PRs (owner, 2026-12-09: "Merge order: I'll merge the backend PR together with or after the web and Android PRs, as recommended."); this is only a visual interim state, nothing breaks.

Alternatives for Amendment C:
- **Size: 800x800 (chosen by the owner).** Pros: the owner named it; matches the square box; 106-114 KB at quality 85. Cons: about 1.25x the bytes of 800x600.
- **Keep 800x600 and show it with contain.** Pros: no new files. Cons: the files are already cropped (the cut parts are gone), so the owner's goal is not met.

## Alternatives Considered
- **Route location**
  - **`/images/` at the root, outside `/api/v1` (chosen).** Pros: matches the spec's example (`/images/classic.webp`); static assets are not part of the versioned JSON API; one `imagePath` form for both clients. Cons: the web needs one more Vite proxy rule (`/images`, ADR 0011); the contract needs a path-level server override.
  - **`/api/v1/images/`.** Pros: the existing `/api` proxy and the single contract server cover it. Cons: mixes binary assets into the versioned API; generated Android `DefaultApi` would get the operation unless marked internal anyway.
- **Serving mechanism**
  - **`@fastify/static` 11.0.0 (chosen).** Pros: official Fastify plugin; correct content types, `HEAD`, range and conditional requests, path traversal protection. Cons: one new runtime dependency.
  - **Hand-written route with `fs.createReadStream` and a MIME map.** Pros: no dependency. Cons: re-implements traversal checks and headers; more code to test.
  - **Images in MongoDB (GridFS) or base64 in the menu response.** Pros: no files. Cons: contradicts AC-I2 (static files in `backend/public/images/`); larger menu payload.
- **Image format**
  - **JPEG fetched at 800x600 from the source CDN (chosen).** Pros: no tooling; universally supported; easily under 200 KB at quality 75. Cons: larger than WebP at equal quality.
  - **WebP via a conversion step (`sharp` or `cwebp`).** Pros: smaller files. Cons: a new dependency or external tool for 5 files.
- **`imagePath` in the contract**
  - **Optional, placeholder when missing (chosen by the owner).** Pros: `main` never has broken Android tests between the merge of the contract and the merge of the Android card (the generated field is nullable with a default); clients degrade gracefully. Cons: the contract does not force the backend to send it; clients need one extra "missing" branch (tested).
  - **Required.** Pros: matches AC-I1 literally; Android gets a non-null `String`. Cons: once the contract is on `main`, Android code and tests that build `MenuItem` without it stop compiling until the Android card is merged.
- **Documenting the static route**
  - **Path with server override and `x-internal: true` (chosen).** Pros: the route is in the contract (AC-I9); generated Android code is unchanged. Cons: relies on a generator extension.
  - **Description text only (no path).** Pros: nothing for generators to process. Cons: AC-I9 asks for the route in the contract.

## Consequences
- `backend/package.json` gets `@fastify/static`; `package-lock.json` changes in the backend card.
- New folder `backend/public/images/` (5 JPEG files) and new file `docs/assets/LICENSES.md`, both delivered by the backend card. `docs/assets/` is a new docs folder not listed in Project Config (the owner chose to skip adding it for now); the backend card's scope names it explicitly.
- `buildApp()` serves `/images/*` in tests too, so `app.inject({ url: item.imagePath })` tests AC-I2 without a network port.
- Because `imagePath` is optional, merging the contract does not break any client build or test: the regenerated Android `MenuItem` has `imagePath: kotlin.String? = null`, and the hand-written web type gets `imagePath?: string` in the web card. Existing fixtures may omit it; the client cards add it to fixtures where a test needs an image.
- Each client has a tested branch for a missing `imagePath` (placeholder shown, rest of the card unchanged). The backend card tests that every seeded menu item does return `imagePath` (AC-I1 holds in practice).
- Release Android builds (placeholder URL, ADR 0003), a missing `imagePath` and any image failure show the placeholder (ADRs 0011, 0012).

## Recommendation
Accept: `@fastify/static` 11.0.0 serving `backend/public/images/` at `/images/`, optional `imagePath` (`/images/<id>.jpg`, placeholder when missing) on `MenuItem` and on the `Burger` document, seeded through the existing upsert, JPEG 800x600 fetched at size from the source, the contract route marked `x-internal`, and `docs/assets/LICENSES.md` plus its check test written by the backend card. Approve the image candidates separately once section 6 is filled.

## Decision requested from owner
1. Accept the route `/images/` at the server root (not under `/api/v1`) with `@fastify/static` 11.0.0?
2. Accept `imagePath` as a required field, knowing that Android tests on `main` do not compile between the merge of the contract and the merge of the Android card?
3. Accept JPEG files fetched at 800x600 from the source site (no conversion tooling)?
4. Image candidates: grant web access to Unsplash and Pexels for the cto (or supply 5 links), then approve the 5 rows in section 6.

Owner's answers (2026-12-08, relayed by ceo, verbatim):
- "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009." (answers 1 and 3: accepted).
- On 2: "imagePath: optional, so main never has broken Android tests. Clients show the placeholder when it's missing." This ADR was changed accordingly before acceptance (sections 3 and 4, Alternatives, Consequences).
- On 4: "Images: (a). I added WebSearch and WebFetch for unsplash.com, images.unsplash.com, www.pexels.com and images.pexels.com to my settings.local.json. The cto picks 5 images: only the burger, no people, clean background, CC0 or Unsplash/Pexels license. Send me the 5 links with a short description, and I'll approve them." Resolved: the owner approved the 5 rows on 2026-12-08 (section 6, Approved-by line; AC-I8).
- "New folders in Project Config: skip for now." `backend/public/images/` and `docs/assets/` are not added to the Project Config layout table; the backend card's scope names them.

## Decision requested from owner (Amendment B, 2026-12-09)
1. Diner Burger id and image file: new id `diner` with `/images/diner.jpg` (recommended), or keep id `mushroom` with `/images/mushroom.jpg`?
2. Seed: delete non-seed burgers before the upserts, so `diner` can take position 4 in an existing database (needed only with a new id)?
3. Past Mushroom orders: one-time idempotent migration of the stored lines (`burgerId` to `diner`, name to "Diner Burger"; prices and totals unchanged) at server start and in `npm run seed` (recommended), or a read-time mapping in `toOrder()` with stored data unchanged? Either way ADR 0005 gets an amendment line ("Later menu changes do not alter stored orders" no longer holds for a replaced burger).
4. Contract: descriptions and examples only (item 4 example, `MenuItem.id`, `OrderItem.burgerId` and `OrderItem.name` descriptions), `info.version` 0.3.1; no schema change. The cto writes it after 1-3 are accepted.

Owner's answers (2026-12-09, relayed by ceo, verbatim option labels):
- On 1 and 2: "New id "diner" (Recommended)". The option text included B2: the seed removes the old Mushroom entry first.
- On 3: "One-off rewrite (Recommended)". ADR 0005 gets the exception line.
- On 4: "Yes, 0.3.1 (Recommended)".
- Tool for `Pastrami burger.png`: "My own photo or design" (section 5 and the section 6 table).

## Decision requested from owner (Amendment C, 2026-12-09)
1. Accept C1: 800x800 baseline JPEG, quality 85 (step-down to 60 if over 200 KB), no cropping, made with the installed Pillow 11.3.0 from the originals in the Downloads folder; names, `imagePath`, route and contract unchanged?
2. Double (`Pastrami burger.png`, 770x501) to square without cropping (C2):
   - **C2-a: pad to square with `placeholder` `#EDE4DA` (recommended).** Pros: no pixel removed; the file is square like the others (the owner's "store the images square"); the bands match the box color the clients draw behind every image, so on screen it looks the same as a non-square photo shown whole inside the box; deterministic; no new color. Cons: visible light bands of about 140 px above and below on an image whose edges are mid-brown; the band is baked into the file.
   - **C2-b: the owner supplies a square version** (e.g. a new 1:1 render or a re-framed photo). Pros: best look, no bands. Cons: needs new work by the owner; the backend card waits for it; the Double provenance row changes to the new file.
   - **C2-c: keep its aspect, store it as 800x521, and let the square box show it whole (contain) with the placeholder color above and below.** Pros: looks the same as C2-a on screen; nothing baked into the file. Cons: breaks the owner's "store the images square (800×800)" for one file; the new 800x800 test needs an exception for `double.jpg`.
   - Rejected: crop to square (the owner does not want images cut); pad with a color sampled from the photo edges or a blurred copy of the photo (adds a color outside the design reference or synthetic image content the owner did not create).
3. Accept C4: `docs/assets/LICENSES.md` unchanged (sources keep the `incoming-images/<original file name>` label; no machine path in tracked files)?
4. Accept C6: one new backend test for 800x800 (JPEG header read with `node:fs`, no dependency); no existing backend test changes?

Owner's answers (2026-12-09, relayed by ceo, verbatim):
- On 1: "1. Accepted: 800×800 JPEG, quality 85 (lower only if a file is over 200 KB), no cropping, from my originals."
- On 2: "2. (a) Light bars in #EDE4DA above and below the Double image." (C2-a).
- On 3: "3. Yes, keep LICENSES.md unchanged." (C4).
- On 4: "7. Approved as described. Every changed test is listed in the report." (C6) and "ADR 0009, 0010, 0011 and 0012 amendments accepted."
- Merge order: "Merge order: I'll merge the backend PR together with or after the web and Android PRs, as recommended." (C7).
