Status: Approved
Approved-by: owner, 2026-12-10, relayed by ceo: "Approved, have the pm set spec 0003 to Approved"

# 0003 Web Price Badge

## Goal
On the web menu, show each burger's price as an orange pill badge in the top-right corner of its photo, replacing the plain price line under the description.

## User Stories
1. As a customer, I want each burger's price shown on its photo, so that I can see the price at a glance while looking at the picture.

## Acceptance Criteria
- AC-B1: On the web Menu screen, each burger card shows its price in a badge placed in the top-right corner of the burger image box. The badge text is the price formatted by the existing web formatter (for example "₪42" for a price of 4200 agorot, "₪38" for 3800), taken from the price returned by the server. Testable: for each card, the badge text equals the formatted price of its menu item.
- AC-B2: The badge is a rounded pill with the `brand` background (`#E8590C`) and bold white text (`onBrand`, `#FFFFFF`), using the tokens of the design reference (ADR 0010). Verified by cto review of `web/src/theme.css` and by the owner by eye in Chrome. [MANUAL]
- AC-B3: The plain price line under the description is removed: a burger card no longer contains the price outside the badge, so the price text appears exactly once per card. Testable: within each card, the formatted price is found exactly once, and it is inside the badge.
- AC-B4: All badges have the same size and styling on all cards and at every viewport width of the web grid (1, 2 and 3 columns); the badge size does not depend on the card width or the image size. Verified by cto review and by the owner by eye in Chrome. [MANUAL]
- AC-B5: The badge never covers more than the top-right corner of the photo: it stays inside the image box and is not stretched over the image. Verified by the owner by eye in Chrome at 390, 800 and 1280 px window widths. [MANUAL]
- AC-B6: The badge has no animation, transition or hover effect.
- AC-B7: One new web test checks that each burger card shows its price in the badge (AC-B1, AC-B3). Existing tests that look for the old price line may be changed only to find the price in the badge instead; each such change and the new test are listed in the dev REPORT by file and test name.
- AC-B8: Nothing else changes: the web client only; no Android change; no backend, API or contract change; the other elements of a burger card (image, name, description, quantity controls), their order, the order flow, the total calculation, "Order placed. Total: ..." and the My orders screen are unchanged. No new library is added.

## Out of Scope
- Android, backend, API and contract changes.
- Price badges on My orders or anywhere other than the web menu cards.
- Animation, hover effects and transitions.
- New libraries.
- Changes to price formatting, currency or values.

## Assumptions
- ASSUMPTION: A1: Web only. No Android, no backend, no API or contract change. The price value still comes from the server. (Owner, 2026-12-10: "Web only. No Android, no backend, no API or contract change. The price value still comes from the server.")
- ASSUMPTION: A2: The badge follows the existing design reference; the cto updates it if a new style is needed. (Owner, 2026-12-10: "Follows the existing design reference; the cto updates it if a new style is needed.")
- ASSUMPTION: A3: No animation, no hover effect. (Owner, 2026-12-10: "No animation, no hover effect.")
- ASSUMPTION: A4: One card only. No new library. If an existing test checks the old price line, it may be updated to find the price in the badge instead, and must be listed in the report. Add one test that each card shows its price in the badge. (Owner, 2026-12-10, verbatim.)
- ASSUMPTION: A5: Checked by cto review and by the owner in Chrome. (Owner, 2026-12-10: "Checked by cto review and by me in Chrome.")
- ASSUMPTION: A6: Look, from the owner's idea (2026-12-10): rounded pill, brand orange background, white bold text, e.g. "₪42"; same badge size on all cards; it never covers more than the corner of the photo; the price line under the description is removed.
- ASSUMPTION: A7: "Brand orange" is the design reference token `brand` (`#E8590C`) and "white" is `onBrand`; both already exist (ADR 0010 section 2).
- ASSUMPTION: A8: The price text is formatted by the existing web `formatPrice`, which already produces "₪42" from 4200; no format change.
- ASSUMPTION: A9: The badge sits on the image box in every image state (loading, loaded, failed, no `imagePath`), so the price is always visible, consistent with AC-V3 of spec 0002 (name, description, price and controls stay visible whatever the image state).
- ASSUMPTION: A10: This spec supersedes, for the web burger card only, the element list of spec 0002 AC-G2 and AC-S5 (price as a separate line after the description); the price is now in the badge over the image. Spec 0002 stays Approved and unchanged; the owner's approval of this spec covers it.
- ASSUMPTION: A11: Badge dimensions, font size, padding and the pill radius are set by the cto in the design reference (new tokens if needed), per A2.

## Open Questions
None. (The owner asked to be asked only about missing information; every gap found was covered by the existing specs, ADRs and design reference and is recorded above as an assumption.)
