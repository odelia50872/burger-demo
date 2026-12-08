Status: Accepted
Accepted-by: owner, 2026-12-07, relayed by ceo: "ADRs 0003, 0004, 0005, 0006, 0007 and 0008 accepted."
Amended: sections 1 and 2 (static route `/images/{fileName}`, optional `MenuItem.imagePath`) by ADR 0009 sections 1 and 4; owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."

# 0006 API shape, request validation and error format

Date: 2026-12-07
Spec: docs/specs/0001-burger-ordering-mvp.md (AC-M1, AC-M2, AC-O4 to AC-O8, AC-R1, AC-E1, AC-X1, AC-X3)
Related: ADR 0001 (Android model generation from the contract), ADR 0005 (data model), ADR 0008 (web client)

## Context
The contract `contracts/openapi.yaml` (OpenAPI 3.1.0, server `/api/v1`) has only `GET /health`. Spec 0001 needs three operations: read the menu, create an order, list orders. The conventions below are decided once so that the contract, the Fastify routes, the generated Kotlin client (ADR 0001: `kotlin` / `jvm-retrofit2`, one `DefaultApi` when operations have no tags) and the web client agree.

Two spec details constrain validation:
- AC-O6: the total must be computed by the server "regardless of any price or total supplied by the client", so extra fields in the request must be ignored, not cause a failure.
- AC-O8: a quantity "that is not an integer from 1 to 10" must be rejected. Fastify 5's default Ajv configuration uses `coerceTypes: 'array'`, which would turn the string `"3"` into the number `3` and accept it.

Clients show one generic message for every error (AC-E1), so the error body is consumed only by tests and humans.

## Decision

### 1. Operations (no tags, so Android gets a single `DefaultApi`)
| Method and path | operationId | Success | Errors |
|---|---|---|---|
| `GET /api/v1/menu` | `listMenu` | `200` `MenuItem[]` (seed order) | `500` |
| `POST /api/v1/orders` | `createOrder` | `201` `Order` | `400`, `500` |
| `GET /api/v1/orders` | `listOrders` | `200` `Order[]` (newest first, all orders) | `500` |

`GET /health` stays unchanged.

### 2. Schemas (camelCase, all money as integer agorot)
- `MenuItem`: `id` (string), `name` (string), `description` (string), `price` (integer, minimum 0).
- `CreateOrderRequest`: `items` (array, `minItems: 1`) of `CreateOrderItem`: `burgerId` (string), `quantity` (integer, 1..10). Additional properties are allowed by the schema and ignored by the server.
- `Order`: `id` (string), `items` (array of `OrderItem`), `total` (integer), `status` (string enum `[received]`), `createdAt` (string, `format: date-time`, UTC).
- `OrderItem`: `burgerId` (string), `name` (string), `quantity` (integer), `unitPrice` (integer).
- `Error`: `statusCode` (integer), `error` (string), `message` (string), optional `code` (string).
- Collections are returned as **bare JSON arrays**, not wrapped in an envelope (no pagination by spec).

### 3. Validation (backend)
- Request bodies are validated by Fastify route JSON Schemas that mirror the contract schemas, using Fastify's built-in Ajv (no extra validation library).
- The Fastify instance is created with `ajv: { customOptions: { coerceTypes: false } }`, so a quantity sent as a string or a non-integer number fails validation.
- After schema validation the handler checks business rules and responds `400` when:
  - a `burgerId` does not exist in the menu, or
  - the same `burgerId` appears more than once in `items` (so the per-burger maximum of 10 cannot be bypassed by splitting lines).
- Validation happens before any write, so a rejected request creates no order (AC-O8).
- All client input errors use **`400`**; `422` is not used.

### 4. Error format
- Every non-2xx response has the `Error` body, which is Fastify's default error shape (`{ statusCode, error, message }`, plus `code` such as `FST_ERR_VALIDATION` for schema errors). Business-rule errors are thrown as errors with `statusCode: 400` and a message (e.g. `Unknown burger id: xyz`), which Fastify serializes in the same shape. Unexpected errors produce `500` with the same shape; no stack traces are returned.
- Clients do not parse or display the error body (AC-E1); they branch only on success vs failure.

### 5. Cross-origin
- The web client calls the API through the Vite dev proxy (`/api` to `http://localhost:3000`, already in `web/vite.config.ts`), so requests are same-origin; Android is not subject to CORS. No CORS plugin is added.

## Alternatives Considered
- **Response wrapping**
  - **Bare arrays (chosen).** Pros: simplest for all three clients; generated Kotlin returns `List<MenuItem>`. Cons: adding pagination metadata later is a breaking change.
  - **Envelope `{ items: [...] }`.** Pros: extensible. Cons: extra wrapper types on every client for no current need.
- **Error format**
  - **Fastify default shape, documented in the contract (chosen).** Pros: zero extra code; schema validation errors and thrown errors already share it. Cons: Fastify-specific field names.
  - **RFC 9457 `application/problem+json`.** Pros: standard. Cons: custom error handler and mapping of Fastify validation errors; no client reads it (AC-E1).
- **Validation library**
  - **Fastify built-in Ajv with hand-written route schemas (chosen).** Pros: no new dependency; Fastify-native. Cons: route schemas duplicate the contract and can drift (mitigated by tests for every AC-O8 case).
  - **TypeBox or Zod with a type provider.** Pros: one source for TS types and validation. Cons: new dependencies and versions; still duplicates the OpenAPI contract.
  - **Generate route validation from `openapi.yaml` (e.g. `fastify-openapi-glue`).** Pros: contract is the single source. Cons: new dependency and conventions for a three-route API.
- **Unknown fields in the request**
  - **Allowed and ignored (chosen).** Pros: matches AC-O6 wording ("regardless of any price or total supplied"); lets tests prove the server ignores a client total. Cons: typos in field names are silently ignored.
  - **Rejected with `additionalProperties: false`.** Pros: strict. Cons: contradicts AC-O6's tolerance; with Fastify's default `removeAdditional` it would silently strip instead of reject anyway.
- **Duplicate burger ids in one request**
  - **Reject with 400 (chosen).** Pros: keeps the per-burger maximum meaningful; clients never send duplicates. Cons: a rule the spec does not state explicitly.
  - **Merge lines.** Pros: lenient. Cons: merged quantity may exceed 10, requiring a second rule anyway.

## Consequences
- The cto writes these operations and schemas into `contracts/openapi.yaml` in the contract step, with examples using the burger ids from ADR 0005.
- Android regenerates `DefaultApi` with `listMenu()`, `createOrder(CreateOrderRequest)` and `listOrders()`.
- Backend tests cover: missing/empty `items`, unknown id, duplicate id, quantity 0, 11, 1.5 and `"3"`, extra `price`/`total` fields ignored; each rejected case leaves the order count unchanged.

## Decision requested from owner
1. Accept the three operations, bare-array responses and the schemas in section 2?
2. Accept that a request with the same burger twice is rejected with `400` (the spec does not say), and that a quantity sent as a string is rejected?
3. Accept Fastify's default error shape as the contract's error format, with `400` for every client input error?
