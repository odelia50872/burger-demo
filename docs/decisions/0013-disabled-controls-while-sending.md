Status: Accepted
Accepted-by: owner, 2026-12-08, relayed by ceo: "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."

# 0013 Disabled controls and "Sending…" label while an order is sent

Date: 2026-12-08
Spec: docs/specs/0002-visual-polish.md (AC-Q1 to AC-Q6, AC-S6, AC-X2)
Related: ADR 0004 (Android behaviour rules, section 3), ADR 0008 (web behaviour, section 3), ADR 0010 (disabled colors)
Amends (only if accepted): ADR 0004 section 3 and ADR 0008 section 3, which must change together ("a change to one requires the same change in ADR 0008"). The amendment lines are added to both ADRs only after the owner accepts this ADR.

## Context
Today (ADRs 0004 and 0008) only the Place order button is disabled while the request is in flight (`placing` on Android, `phase.status === "sending"` on web); the + and - buttons stay enabled, and on web `change()` still updates quantities while sending. Spec 0002 requires the + and - buttons of every burger to be disabled and ineffective from send until completion (AC-Q1, AC-Q3), re-enabled afterwards within 0..10 (AC-Q2), Place order disabled and not re-triggerable (AC-Q4, unchanged), visibly disabled (AC-Q5), and the label "Sending…" while sending (AC-Q6).

Label text: the owner's exact words were: The button shows "Sending…" while the order is sent. The ellipsis is the single character U+2026 (HORIZONTAL ELLIPSIS). Spec AC-Q6 writes "Sending..." (three dots) and then notes the owner's "Sending…"; this ADR depends on the exact string.

## Decision
Shared rule, added to ADR 0004 section 3 and ADR 0008 section 3:
1. **While sending** (from the moment the place-order request starts until its response or failure): every + and - button on the Menu screen is disabled, the Place order button is disabled, and the Place order button's label is **`Sending…`** (U+2026, 8 characters). The Retry button shown after a failure stays disabled while sending, as today.
2. **Defence in the state holder**: the quantity change function ignores changes while sending (Android `MenuViewModel.increment/decrement` return early when `placing`; web `useOrderComposition.change` returns early when `phase.status === "sending"`), so the composition cannot change even if a disabled control were triggered (AC-Q3).
3. **After completion**: on success quantities reset to 0 and the confirmation shows (AC-O9, unchanged); on failure the composition is kept and the error with Retry shows (AC-O10, unchanged); in both cases the label returns to "Place order" and the + and - buttons return to their normal rules (- disabled at 0, + disabled at 10; Place order disabled when all quantities are 0).
4. **Text resources**: Android adds `<string name="placing_order">Sending…</string>` to `res/values/strings.xml` (the literal U+2026 character); web uses the literal `"Sending…"` in `MenuPage`. No other text changes (AC-S6).
5. **Disabled appearance**: the design reference's `disabledContainer`/`disabledContent` (ADR 0010) for all buttons (AC-Q5).
6. **Tests**:
   - Android ViewModel (MockWebServer with a delayed `POST /orders`, ADR 0002): during the request, `increment`/`decrement` do not change `quantities`; after success they are 0 and changes work again; after failure they are kept; exactly one POST.
   - Android Compose (Robolectric, stateless `MenuScreen` with `placing = true`): all +/- buttons and Place order are `assertIsNotEnabled()`, Place order shows `Sending…`; with `placing = false` the label is `Place order` and bounds apply.
   - Web (Testing Library, `fetch` stub with a pending promise): while pending, all +/- buttons and Place order are disabled, clicking them changes nothing, the button text is `Sending…`, one request only; after resolve/reject the label is `Place order` and quantities are cleared/kept.
   - Tests compare the exact string `Sending…` with U+2026.

## Alternatives Considered
- **Disable in the UI and guard in the state holder (chosen).** Pros: AC-Q3 holds even if a click lands during recomposition/re-render; cheap. Cons: the rule lives in two places per client (both tested).
- **Disable in the UI only.** Pros: less code. Cons: on web `change()` would still accept updates while sending; relies on rendering timing.
- **Overlay or blocking progress indicator over the menu.** Pros: obvious. Cons: adds an element (AC-S5) and possibly an animation (AC-S8).
- **Label "Sending..." with three dots.** Cons: not the owner's exact words.

## Consequences
- `MenuViewModel`, `MenuScreen` and `strings.xml` on Android, and `useOrderComposition`, `MenuPage` on web change; ADRs 0004 and 0008 get the same amendment line.
- Spec 0002 AC-Q6 is corrected by the pm to "Sending…" (U+2026) on the owner's instruction of 2026-12-08 (see Decision requested from owner).

## Recommendation
Accept the shared rule: + and -, Place order and Retry disabled while sending, guarded in the state holder, label exactly `Sending…` (U+2026), with the tests above on both clients.

## Decision requested from owner
1. Confirm the label is exactly "Sending…" with the single ellipsis character (U+2026), as in your words, not three dots.
2. Should the pm correct AC-Q6 in spec 0002 to show only "Sending…"?

Owner's answers (2026-12-08, relayed by ceo, verbatim):
- On 1: `"Sending…" with a single ellipsis character: confirmed.`
- On 2: "Have the pm correct AC-Q6 to match." The pm corrects AC-Q6 in spec 0002 (outside this ADR).
- "ADRs 0009, 0010, 0011, 0012 and 0013 accepted, with imagePath optional in ADR 0009."
