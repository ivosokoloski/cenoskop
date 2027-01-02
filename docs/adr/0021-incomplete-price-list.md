# ADR-0021: An incomplete price list is not saved

- Status: accepted
- Date: 2027-01-02
- Plan reference: `docs/plan.md`, steps 3 and 4

## Context

Saving a price list ends the prices of all products that are not in it (ADR-0018). If only a part of the list was downloaded, thousands of valid prices would be ended without an error. This can happen when one page is broken, or when the site changes the link to the next page. The alarm (ADR-0020) looks at the total of all stores, so it does not notice one short list.

## Decision

- A page without any product is an error.
- A list with fewer than half of the products that have a valid price in that store is an error.

In both cases nothing of that store is saved, the run becomes `PARTIAL`, and the alarm is sent.

## Consequences

- The price history is not damaged by a half-downloaded list.
- The comparison uses the valid prices in the database. A refused list does not change them, so a bad day never becomes the new normal.
- The first list of a new store is always accepted.
- If a store really loses more than half of its products, its list is refused every day until we change the limit.
- A list that lost less than half is still accepted.

## Alternatives considered

- **A limit of 80 %, as for the alarm:** notices more, but here a wrong guess stops the collection of a store, not only sends an e-mail.
- **Only the alarm:** tells us after the history is already damaged, and not for a single store.
