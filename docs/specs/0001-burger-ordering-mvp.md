Status: Approved
Approved-by: owner, 2026-12-07, relayed by ceo: "Have the pm set Status: Approved. Spec 0001 approved."
Amended: owner, 2026-12-07, relayed by ceo: "Spec alignment: yes, have the pm add the duplicate-burger rule and the UI wording to the spec."
Superseded in part by spec 0002 (docs/specs/0002-visual-polish.md) for AC-M6 ("text only") and the Out of Scope item "Images of burgers", owner, relayed by ceo, 2026-12-08: "Yes, formally amend spec 0001: add a line under its status saying it is superseded in part by spec 0002 ("text only" and "Images of burgers" out of scope)."
Superseded in part by spec 0002 (docs/specs/0002-visual-polish.md, amendment 2026-12-09) for Seed data item 4 (Mushroom Burger replaced by Diner Burger), owner, relayed by ceo, 2026-12-09: "Replace the menu item".

# 0001 Burger Ordering MVP

## Goal
A customer can view a server-provided burger menu, place an order of chosen burgers and quantities with a server-calculated total, and see a list of placed orders, on both a React web app and a native Android app that share one backend and one contract.

## User Stories
1. As a customer, I want to see a menu of burgers with name, short description and price, so that I can decide what to order.
2. As a customer, I want to choose burgers and quantities on the menu screen, so that I can build my order.
3. As a customer, I want to place the order and see a confirmation with the server-calculated total, so that I know what I will pay.
4. As a customer, I want to see all placed orders, newest first, with items, total and status, so that I can confirm what was ordered.
5. As a demo audience member, I want the web and Android apps to behave the same and show the same orders, so that both clients are shown to be consistent against one backend.

## Acceptance Criteria

### Menu (backend)
- AC-M1: `GET /api/v1/menu` on a freshly seeded database returns exactly 5 burgers.
- AC-M2: Each menu item in the response contains an id, a name, a short description and a price (integer, whole agorot).
- AC-M3: Seeding twice does not create duplicates (the menu still has 5 burgers after a second seed run).
- AC-M4: The menu is returned in the seed order listed under "Seed data" below; two consecutive calls return the same order.
- AC-M5: The seeded burgers have exactly the names, descriptions and prices listed under "Seed data".

Seed data (name: description, price in agorot / displayed price):
1. Classic Burger: beef patty, lettuce, tomato, house sauce. 4200 / ₪42
2. Double Burger: two beef patties, pickles, onion. 5800 / ₪58
3. Spicy Burger: beef patty, jalapeños, spicy mayo. 4800 / ₪48
4. Mushroom Burger: beef patty, sautéed mushrooms, onion. 5000 / ₪50
   Superseded in part by spec 0002 (amendment 2026-12-09, AC-I10), owner, relayed by ceo: "Instead of the Mushroom Burger, I want you to create a burger based on the images in the folder." then "Replace the menu item". Replacement item 4: Diner Burger: beef patty, cheddar, tomato relish, lettuce. 5000 / ₪50 (the owner chose the name "Diner Burger" and "Keep 50.00"). The Mushroom Burger is no longer on the menu.
5. Veggie Burger: plant-based patty, lettuce, tomato. 4400 / ₪44

### Menu (web and Android)
- AC-M6: Opening the menu screen shows one entry per burger returned by the server, in the server's order, each displaying its name, description and price, with text only (no images).
- AC-M7: Prices are displayed in ILS with the symbol before a whole number, e.g. a price of 4200 agorot is displayed as "₪42".
- AC-M8: While the menu is loading, a loading indicator is visible.
- AC-M9: If the menu request fails (server unreachable or error response), the screen shows the general error message (see AC-E1) with a Retry button; a successful retry shows the menu.
- AC-M10: If the server returns an empty menu, the screen shows the text "Menu is unavailable" and no call to action.

### Order composition and placement
- AC-O1: The order is built on the menu screen: the customer can set a quantity for each burger; a burger with quantity 0 is not part of the order.
- AC-O2: The customer cannot set a quantity above 10 for a burger.
- AC-O3: The "place order" action is disabled (or rejected with a visible message) when the order contains no burgers.
- AC-O4: Placing an order sends only burger ids and quantities to the server; the client does not send a total or prices.
- AC-O5: `POST /api/v1/orders` with valid items returns the created order containing an id, the items (burger id, name, quantity, unit price in agorot), a total in agorot, status `received` and a creation timestamp.
- AC-O6: The total in the response equals the sum of (server-side price x quantity) over all items, computed by the server from the stored menu prices, with no taxes, fees, tips or discounts, regardless of any price or total supplied by the client. Example: 2 x Classic Burger + 1 x Double Burger returns a total of 14200.
- AC-O7: While composing the order, no total is shown. After a successful placement, the total displayed by the client is the value returned by the server.
- AC-O8: `POST /api/v1/orders` with an unknown burger id, a quantity that is not an integer from 1 to 10, or an empty item list returns a 4xx error and creates no order. There is no limit on the number of distinct items per order or on the total quantity per order other than the per-burger maximum of 10.
- AC-O9: After a successful placement, the client stays on the menu screen, shows a confirmation that includes the server's total, and clears the order composition (all quantities back to 0).
- AC-O10: If placing an order fails (server unreachable, 4xx or 5xx), the client shows the general error message (see AC-E1) with a Retry button, and keeps the current composition. Retrying a request that never reached the server does not create a duplicate order.
- AC-O11: While the order is being sent, the place-order action cannot be triggered a second time (no double submission from a double tap/click). After the request completes, the customer may place further orders in a row; there is no other duplicate-order protection.
- AC-O12: `POST /api/v1/orders` with an items list in which the same burger id appears more than once returns 400 and creates no order (ADR 0006).
- AC-O13: The Menu screen's place-order button is labelled "Place order" (ADRs 0004, 0008).
- AC-O14: After a successful placement, the confirmation reads "Order placed. Total: ₪<total>" with the server's total in whole shekels, e.g. "Order placed. Total: ₪142" for a total of 14200 agorot (ADRs 0004, 0008).

### My orders
- AC-R1: `GET /api/v1/orders` returns all orders on the server (not filtered per user or client), sorted by creation time, newest first, as the full list with no pagination.
- AC-R2: Each order in the list shows its items (name and quantity), its total and its status (`received` for every order). No date/time and no order number or id is shown.
- AC-R3: After placing an order, it appears at the top of the My orders list on the same client.
- AC-R4: When there are no orders, the My orders screen shows the text "No orders yet" and no call to action.
- AC-R5: While orders are loading a loading indicator is shown; on failure the general error message (AC-E1) with a Retry button is shown.
- AC-R6: (Manual demonstration by qa on the emulator, per ADR 0002.) Order data shown (items, total, status) is identical on web and Android for the same order, and an order placed on one client appears in the list of the other client when that client opens My orders.
- AC-R7: The My orders list is loaded when the screen opens; there is no refresh control and no automatic updating.
- AC-R8: Each item line in an order is displayed as "<name> x <quantity>", e.g. "Classic Burger x 2" (ADRs 0004, 0008).

### Navigation
- AC-N1: Each client has exactly two screens, Menu and My orders, and the customer can move between them. The navigation style (tabs, links, bottom navigation) is chosen by the team.
- AC-N2: The two screens are labelled exactly "Menu" and "My orders" on both clients (ADRs 0004, 0008).

### Errors
- AC-E1: Every error state (failed request, or a validation error returned by the server) shows the same general message with a Retry button. The exact wording is the same on web and Android: "Something went wrong" (see Assumptions, A12). There is no automatic retry; the client uses the HTTP client's default timeout.

### Cross-cutting
- AC-X1: Web and Android both use only endpoints defined in `contracts/openapi.yaml`, base path `/api/v1`.
- AC-X2: All UI text is in English.
- AC-X3: No login, payment, admin, order status change or delivery functionality exists in the apps or the API.
- AC-X4: Backend tests (Vitest) cover AC-M1 to AC-M5, AC-O5, AC-O6, AC-O8 and AC-R1; web and Android tests cover the client criteria, and on Android they run on the JVM per ADR 0002.
- AC-X5: The web client works in the latest desktop Chrome; there is no mobile-web requirement. The Android client targets the minSdk set by ADR 0001.
- AC-X6: The system runs locally only. The backend reads the database connection from `MONGODB_URI` in `.env` (MongoDB Atlas, not a local docker compose MongoDB). The Android emulator reaches the backend at `http://10.0.2.2:3000` (owner requirement, confirmed 2026-12-07; to be recorded by the cto in a new server-address ADR). (Manual demonstration by qa on the emulator, per ADR 0002.)

## Out of Scope
- Login, accounts, authentication.
- Payment.
- Admin screens or any menu editing (menu is seeded only).
- Order status changes (status is always `received`).
- Delivery, addresses, tracking, notifications.
- Localization (English only).
- Order cancellation or editing after placement.
- Discounts, taxes, tips, delivery fees (the total is strictly the sum of price x quantity).
- Images of burgers.
- Accessibility requirements (screen reader labels, contrast).
- Mobile web / responsive requirements.
- Pagination, refresh controls, automatic updating of My orders.
- Hosted deployment.
- Showing order date/time or order number.
- Limits on number of lines or total quantity per order.

## Assumptions
- ASSUMPTION: A1: The system consists of one backend (Node.js, Fastify, MongoDB), one React web client and one native Android client, all using the same REST contract at `/api/v1`. (Confirmed by owner.)
- ASSUMPTION: A2: The menu is seeded by a repeatable seed script or startup step, not through any API endpoint. (Confirmed by owner.)
- ASSUMPTION: A3: Order status is a single fixed value `received`, set by the server on creation. (Confirmed by owner.)
- ASSUMPTION: A4: An order consists of one or more lines, each a (burger, positive integer quantity). (Confirmed by owner.)
- ASSUMPTION: A5: Prices and the total are stored and transmitted as exact values (integers, whole agorot), in one single currency (ILS). (Confirmed by owner.)
- ASSUMPTION: A6: The server stores, for each order line, the burger name and unit price at the time of the order, so the order history does not change if the menu later changes. (Confirmed by owner.)
- ASSUMPTION: A7: Order creation time is set by the server. (Confirmed by owner.)
- ASSUMPTION: A8: The seeded menu has exactly 5 burgers. (Confirmed by owner.)
- ASSUMPTION: A9: Existing ADRs 0001 and 0002 cover the Android stack and test strategy and stay unchanged. ADR 0001 defers the Android server address and the Android architecture, so new Android ADRs for the server address (`http://10.0.2.2:3000`, see AC-X6) and for the architecture are required and are written by the cto. (Confirmed by owner on 2026-12-07.)
- ASSUMPTION: A10: Work is planned as at most 8 cards in total, with backend cards first and web and Android cards able to run in parallel afterwards. (Confirmed by owner.)
- ASSUMPTION: A11: Order placement is a single request creating the whole order at once (no cart stored on the server). (Confirmed by owner.)
- ASSUMPTION: A12: The owner asked for "one general error message" without giving its wording; this spec uses "Something went wrong". (Confirmed by owner on 2026-12-07.)

## Open Questions
None.

Resolved by owner on 2026-12-07 (no longer open): Android server address `http://10.0.2.2:3000` as a spec requirement (AC-X6), manual emulator demonstration of AC-X6 and AC-R6, error wording "Something went wrong", seed burgers, currency and price format (ILS, "₪42", integer agorot), "my orders" scope (all orders on the server), max quantity 10, no other limits, menu order (seed order), total strictly price x quantity, no total before the server responds, rounding (not an issue), post-order behavior, no date or order number, error handling, empty states, text only, order built on the menu screen with two screens (Menu, My orders), several orders in a row, My orders loads on open, full list, latest desktop Chrome, accessibility out of scope, local only with MongoDB Atlas via `MONGODB_URI`.
