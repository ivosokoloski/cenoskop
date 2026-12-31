# ADR-0018: Products missing from today's price list

- Status: accepted
- Date: 2026-12-31
- Plan reference: `docs/plan.md`, step 3 (Data model)

## Context

A price period without an end date means "still valid". A product can disappear from the price list of a store, or its name can become ambiguous (ADR-0016). Its period would then stay open, and we would claim a price that the store no longer publishes.

## Decision

- When a price list is saved, every open period of that store whose product is not in the list is ended on that day.
- When the product appears again, a new period starts.
- An empty price list is an error: nothing is saved and no period is ended.
- A whole price list is saved in one transaction.
- For the chain Vero we collect the 14 Vero stores. The three Jumbo stores on the same site are left out.

## Consequences

- For a day without a published price the answer is "No data". The older history stays.
- There is a gap between two periods if a product is missing for some days.
- A period that started on the same day is not ended, because a period must last at least one day. The next run ends it.
- A price list that is only partly published would end many periods. The alarm of `scrape_run` must also notice a sudden drop in the number of products.

## Alternatives considered

- **Keep the period open:** simpler, but shows an old price as today's price.
- **End it after several missing days:** fewer gaps, but for those days we would still guess.
