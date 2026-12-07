Status: Accepted
Accepted-by: owner, 2026-12-07, relayed by ceo: "ADRs 0003, 0004, 0005, 0006, 0007 and 0008 accepted."

# 0007 Backend test database

Date: 2026-12-07
Spec: docs/specs/0001-burger-ordering-mvp.md (AC-X4; tested criteria AC-M1 to AC-M5, AC-O5, AC-O6, AC-O8, AC-R1)
Related: ADR 0005 (data model and seed), ADR 0006 (API shape)

## Context
AC-X4 requires Vitest tests for the seed (run twice), menu order, order creation and validation with "creates no order", and the newest-first listing. These behaviours live in MongoDB queries (upserts, sorting, indexes), so a real MongoDB is needed in tests; a mocked Mongoose would not test them.

Constraints:
- The runtime database is MongoDB Atlas via `MONGODB_URI` (AC-X6). Pointing tests at it would need network and credentials in every test run and would write test data into the demo database.
- `docker-compose.yml` defines a local `mongo:7`, but the spec states the system does not use a local docker compose MongoDB, and Docker is not a required tool for agents.
- `npm test` must run without manual steps (ADR 0002's principle, applied to the backend).
- Installed: Vitest 5.1.2, Mongoose 8.24.12, Node v26.14.0.

## Decision
1. Add `mongodb-memory-server` **11.4.0** (latest on npm, engines `node >=20.19.0`; checked with `npm view` on 2026-12-07) as a `devDependency` of `backend`.
2. A Vitest `globalSetup` file (`backend/test/global-setup.ts`) starts one `MongoMemoryServer` per test run, exposes its URI to the tests (Vitest `provide`/`inject`), and stops it on teardown.
3. Each test file connects Mongoose with its own database name (`dbName: <random UUID>`), so files can run in parallel without sharing data; each test starts from a clean state (collections dropped in `beforeEach`) and seeds with `seedMenu()` where needed.
4. HTTP behaviour is tested with `buildApp()` and `app.inject()` (as in the existing `backend/test/health.test.ts`); no network port is opened.
5. Tests never read `MONGODB_URI` and never touch Atlas or the docker compose MongoDB.

## Alternatives Considered
- **A. `mongodb-memory-server` (chosen).** Pros: a real `mongod` with no external service, credentials or Docker; works on Windows; one `npm test` command; isolated per file. Cons: first run downloads a MongoDB binary (on the order of 100+ MB, cached under the user's home); its own dependency `mongodb-memory-server-core` brings MongoDB driver `~7.5.0` alongside Mongoose's `~6.20.0` (used only for server management, no conflict); the in-memory server's MongoDB version is not necessarily Atlas's version.
- **B. Local MongoDB from `docker-compose.yml`.** Pros: already in the repo; same image for everyone. Cons: requires Docker and a manual `docker compose up -d` before tests; contradicts the spec's "not a local docker compose MongoDB"; shared state between runs.
- **C. A separate Atlas test database (`MONGODB_TEST_URI`).** Pros: same engine as runtime. Cons: network and secrets for every test run and for every agent; slow; parallel runs collide; risk of polluting the demo data.
- **D. Mock Mongoose models in tests.** Pros: fastest, no binary. Cons: does not test upsert idempotency, sort order or "no order created", which are exactly the criteria under test.

## Consequences
- `backend/package.json` gets the `mongodb-memory-server` devDependency, so `package-lock.json` changes in the first backend card.
- The first `npm test` on a machine needs network once to download the `mongod` binary.
- `backend/vitest.config.ts` is added with the `globalSetup` entry.
- The existing `CLAUDE.md` command "Start MongoDB: `docker compose up -d`" is not needed for tests or runtime under this spec; whether to remove `docker-compose.yml` and that command is a separate process change for the owner (not done by this ADR).

## Decision requested from owner
1. Accept `mongodb-memory-server` 11.4.0 as the backend test database (binary downloaded once per machine)?
2. Should `docker-compose.yml` and the "Start MongoDB" command be removed in a later `PROCESS:` change, since neither runtime nor tests use them?
