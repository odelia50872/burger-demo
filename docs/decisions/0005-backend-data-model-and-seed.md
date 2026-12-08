Status: Accepted
Accepted-by: owner, 2026-12-07, relayed by ceo: "ADRs 0003, 0004, 0005, 0006, 0007 and 0008 accepted."
Amended: section 1 (`burgers` gets optional `imagePath`) by ADR 0009 section 3; owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."
Amended: sections 1 and 2, exception for replaced burgers, by ADR 0009 Amendment B (B2, B3). A burger the owner replaces on the menu (`REPLACED_BURGERS` in `backend/src/menu/seed-data.ts`; today only `mushroom` -> `diner`) is relabelled once in stored orders by `relabelReplacedBurgers()` at server start and in the seed: only `burgerId` and `name` of the matching lines change; `quantity`, `unitPrice`, `total`, `status` and `createdAt` stay as stored; a second run changes nothing; it cannot be undone without a backup. "Later menu changes do not alter stored orders" and "Orders are never touched by the seed" hold for every other menu change. `seedMenu()` deletes non-seed burgers before the upserts (B2), and the burger ids are `classic`, `double`, `spicy`, `diner`, `veggie`.
Accepted-by: owner, 2026-12-09, relayed by ceo: "One-off rewrite (Recommended)"

# 0005 Backend data model, order snapshots and menu seed

Date: 2026-12-07
Spec: docs/specs/0001-burger-ordering-mvp.md (AC-M1 to AC-M5, AC-O5, AC-O6, AC-R1, AC-X6; assumptions A2, A3, A5, A6, A7, A8, A11)
Related: ADR 0006 (API shape), ADR 0007 (backend test database)

## Context
The backend (Fastify 5.12.8, Mongoose 8.24.12, installed) currently connects to MongoDB from `MONGODB_URI` and serves only `/health`. Spec 0001 needs:
- a menu of exactly 5 seeded burgers in a fixed order, seeded by a repeatable script or startup step (A2), with no duplicates on a second run (AC-M3);
- orders that store, per line, the burger name and unit price at order time (A6), a server-computed integer total in agorot (A5, AC-O6), fixed status `received` (A3) and a server-set creation time (A7);
- all orders listed newest first, no pagination (AC-R1);
- the database is MongoDB Atlas via `MONGODB_URI` (AC-X6).

Burger ids are visible to clients (they send them in `POST /orders`) and appear in tests on three platforms, so their form matters.

## Decision

### 1. Collections and Mongoose models (`backend/src/`)
- **`burgers`** (model `Burger`):
  `_id: string` (stable slug, see below), `name: string`, `description: string`, `price: number` (integer agorot, `min: 0`), `position: number` (seed order, unique index).
  Ids: `classic`, `double`, `spicy`, `mushroom`, `veggie` (in seed order).
- **`orders`** (model `Order`):
  `_id: ObjectId`, `items: [{ burgerId: string, name: string, quantity: number, unitPrice: number }]` (embedded sub-documents, `_id: false`), `total: number` (integer agorot), `status: "received"` (enum with that one value), `createdAt: Date` (Mongoose `timestamps: { createdAt: true, updatedAt: false }`). Index `{ createdAt: -1, _id: -1 }`.
- **Snapshots:** on creation the server copies `name` and `price` (as `unitPrice`) from the stored burger into each line, and computes `total = Σ unitPrice × quantity` with integer arithmetic. Prices or totals sent by the client are never read (AC-O6). Later menu changes do not alter stored orders (A6).
- **Ordering:** menu sorted by `position` ascending (AC-M4); orders by `createdAt` descending, ties broken by `_id` descending (two orders in the same millisecond keep a deterministic order).
- **API mapping:** documents are mapped to API objects in one place per resource (`toMenuItem`, `toOrder`): `_id` becomes `id` (ObjectId as 24-char hex string), `createdAt` becomes an ISO 8601 UTC string; `position` is not exposed.

### 2. Seed
- Seed data lives in one module, `backend/src/menu/seed-data.ts`, exactly as listed in the spec.
- One function `seedMenu()` performs a `bulkWrite` of `updateOne({ _id }, { $set: {...} }, { upsert: true })` per burger, then `deleteMany({ _id: { $nin: seedIds } })`. Result: after any number of runs the `burgers` collection equals the seed data exactly (AC-M3, AC-M5). Orders are never touched by the seed.
- `seedMenu()` runs **on every server start**, after the database connection and before `listen` (in `server.ts`), so a fresh Atlas database works without a manual step.
- The same function is exposed as `npm run seed -w backend` (`backend/src/seed.ts`, reads `MONGODB_URI` from `../.env` like `dev`), for re-seeding without starting the server.
- Tests call `seedMenu()` directly against the test database (ADR 0007).

### 3. Runtime database
- The backend uses only `MONGODB_URI` (Atlas, AC-X6). No code depends on the local `docker-compose.yml` MongoDB; the backend tests do not use it either (ADR 0007).

## Alternatives Considered
- **Burger ids**
  - **Stable string slugs as `_id` (chosen).** Pros: identical ids on every database and every reseed; readable in tests and in requests on all three platforms; upsert by `_id` makes the seed idempotent without a second unique key. Cons: custom `_id` type in the Mongoose schema; ids are not opaque.
  - **ObjectId `_id`, upsert by unique `name`.** Pros: Mongo default. Cons: ids differ per database (Atlas vs test), so client tests and manual demos cannot use fixed ids; renaming a burger in the seed creates a new id.
- **Order lines**
  - **Embedded line snapshots in the order document (chosen).** Pros: one document per order, one write, history immune to menu changes (A6); list query needs no join. Cons: name and price duplicated per order (negligible).
  - **Reference burgers and look up name/price on read.** Pros: no duplication. Cons: violates A6 (history changes with the menu); needs `populate`/join.
- **Seed trigger**
  - **On startup + `npm run seed` script, same idempotent function (chosen).** Pros: no forgotten manual step before demos or qa runs; explicit command still available; idempotency is required anyway (AC-M3). Cons: one bulk write on each start (5 documents).
  - **Script only.** Pros: startup has no write side effects. Cons: a fresh Atlas database returns an empty menu until someone runs the script; easy to forget during the manual demo.
  - **Startup only.** Pros: simplest. Cons: no way to re-seed without restarting.
- **Seed semantics**
  - **Upsert + delete burgers not in the seed (chosen).** Pros: guarantees "exactly these 5" (AC-M1, AC-M5) even if a stale document exists. Cons: any burger added by hand to the database is removed on the next start (acceptable: the menu is seed-only by spec).
  - **Insert only if the collection is empty.** Pros: never overwrites. Cons: a corrected seed value never reaches an existing database; does not guarantee AC-M5.

## Consequences
- New backend modules for menu, orders, seed and the `seed` npm script; `server.ts` calls `seedMenu()` before `listen`.
- The burger ids `classic`, `double`, `spicy`, `mushroom`, `veggie` become part of the documented examples in the contract and are used by web and Android tests as fixtures.
- Starting the server against an Atlas database rewrites the `burgers` collection to the seed values.
- No migration tooling; schema changes later need a new ADR.

## Decision requested from owner
1. Accept stable slug ids (`classic`, `double`, `spicy`, `mushroom`, `veggie`) for burgers and ObjectId hex strings for orders?
2. Accept that the seed runs automatically on every server start (and via `npm run seed -w backend`), and that it removes any burger not in the seed list?
