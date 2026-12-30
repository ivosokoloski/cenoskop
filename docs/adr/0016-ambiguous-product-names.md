# ADR-0016: Products with the same name and different prices

- Status: accepted
- Date: 2026-12-30
- Plan reference: `docs/plan.md`, step 3 (Data model)

## Context

The price lists have no barcode or product code, so within one chain a product is identified by its name.

A check of 4,000 rows of the store Vero 1 on 2026-12-29 found 7 names that appear more than once. For 5 of them the prices differ, for example `БАНИЧКА СО МЕСО 250ГР` for 99 and for 90. We cannot know which of the two is on a receipt.

## Decision

Within the price list of one store on one day:

- the same name with the same prices counts as one product;
- the same name with different prices is ambiguous, and no price is stored for it that day.

"Prices" means both the selling and the regular price.

## Consequences

- We never tell a customer that they overpaid because of a guessed price. These few products show "No data".
- If a product had an open price period and its name becomes ambiguous, that period must be ended. Otherwise the old price would look valid.
- The number of ambiguous names should be visible for each scraping run, so that a sudden growth is noticed.

## Alternatives considered

- **Keep the lowest price:** a customer who bought the more expensive product would be told that they overpaid.
- **Keep the first row:** the order is accidental and can change every day.
- **Store both prices:** the data model allows one price per product, store and day, and the verdict would still have to guess.
