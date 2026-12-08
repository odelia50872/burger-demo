Status: Accepted
Accepted-by: owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."

# 0009 Burger images: static route, `imagePath`, seed and provenance

Date: 2026-12-08
Spec: docs/specs/0002-visual-polish.md (AC-I1 to AC-I9, AC-T4, AC-X1, AC-X2)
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

### 3. Data model and seed (amends ADR 0005 section 1)
- `Burger` gets `imagePath: string` (optional in the Mongoose schema, matching the contract). `SeedBurger` and `SEED_BURGERS` in `backend/src/menu/seed-data.ts` get `imagePath: "/images/<id>.jpg"` for each burger. Names, descriptions, prices, positions and ids are unchanged (AC-I4).
- `seedMenu()` is unchanged: its `$set` of all seed fields adds `imagePath` to burgers already in the database (AC-I3), and the second run still leaves exactly 5 burgers.

### 4. API (amends ADR 0006 sections 1 and 2)
- `MenuItem` gets `imagePath` (string, **optional**: not listed in `required`; pattern `^/images/[a-z0-9-]+\.(jpg|webp)$`, example `/images/classic.jpg`), described as "path of the burger image on the server's origin (not under `/api/v1`); clients resolve it against their own server address; when it is missing, clients show the image placeholder". `toMenuItem()` adds it when the document has one and omits the property otherwise (never `null` or `""`). Every seeded burger has it (section 3), so the backend always returns it in practice. No other schema, status code or validation changes (AC-X1).
- Clients treat a missing `imagePath` exactly like an image that failed to load: the placeholder box is shown and nothing else on the card changes (ADR 0010 section 5, ADR 0011 section 3, ADR 0012 section 5).
- The contract documents the static route as path `/images/{fileName}`, operationId `getBurgerImage`, with a path-level `servers: [{ url: / }]` override (the file is on the origin, not under `/api/v1`), `security: []`, responses `200` (`image/jpeg` and `image/webp`, `type: string`, `format: binary`) and `404` (`Error`), and **`x-internal: true`** so that OpenAPI Generator does not add it to Android's `DefaultApi`. The contract `info.version` goes from 0.2.0 to 0.3.0.
- The contract is written by the cto after this ADR is accepted (Ground Rule 7), on branch `0002-visual-polish-design`, and checked with Lint contract and `android/gradlew -p android :app:openApiGenerate` (the generated `DefaultApi` must be unchanged; `MenuItem` gains the nullable `imagePath: kotlin.String? = null`, so existing Android code and tests that build `MenuItem` without it still compile).

### 5. Provenance (`docs/assets/LICENSES.md`, AC-I5, AC-T4)
- One Markdown table with columns `file`, `source URL`, `author`, `license`. Rows: one per image file; one per icon (restaurant, receipt; source and license fixed in ADR 0010, files named in ADRs 0011 and 0012); one row for fonts stating "system fonts only, no font files bundled".
- The whole file is written by the backend card (it owns the images and the icon sources are already fixed by ADR 0010), so the parallel web and Android cards do not edit it.
- A backend Vitest test (AC-I5, AC-I7) reads `backend/public/images/` and `../docs/assets/LICENSES.md` and asserts: every image file has a row; every row has non-empty source URL, author and license; every license is one of `CC0`, `Unsplash License`, `Pexels License` (icons: `Apache-2.0`; fonts row: `n/a`); every image is `.jpg` or `.webp` and at most 200 KB; there are exactly 5 image files and each seed `imagePath` points to one of them.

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
