# ADR-0015: Which prices a price period stores

- Status: accepted
- Date: 2026-12-29
- Plan reference: `docs/plan.md`, step 3 (Data model)

## Context

The price lists publish a selling price, a regular price and a discounted price. The plan did not say which of them `price_period` keeps.

A check of 4,000 products of the store Vero 1 on 2026-12-29 showed:

- 1,529 products had a discount: the selling price was equal to the discounted price and lower than the regular price;
- 2,471 products had no discount: the selling price was equal to the regular price;
- there were no other cases.

Stokomak has not been checked yet.

## Decision

- `price` is the published selling price, the amount a customer pays that day. It is required and used in all comparisons.
- `regular_price` is the published regular price. It may be empty, in case a chain does not publish it.
- The discounted price is not stored, because it repeats `price`.
- A new period starts when either of the two prices changes.

## Consequences

- We can tell a customer that the regular price was charged instead of the discounted one.
- We can see a regular price that was raised only to make a discount look bigger.
- There are slightly more rows than with one price, because a change of the regular price also starts a period.
- The lowest price over a time range is calculated from the history with `MIN(price)`, not stored.
- The type and dates of a promotion are not stored for now.

## Alternatives considered

- **Only the selling price:** simpler, but the regular price cannot be recovered later.
- **All three prices:** the third repeats the first and could contradict it.
