# ADR-0023: We record on which days a store was collected

- Status: accepted
- Date: 2027-01-02
- Plan reference: `docs/plan.md`, step 3 (Data model)

## Context

A price period without an end date means "still valid". If a store is not collected one day, because the download failed, the list was refused (ADR-0021, ADR-0022) or the server was off, its periods stay open. The history then looks as if we had seen those prices on that day.

## Decision

- The table `collected_day` has one row for every store and day whose price list was saved.
- The row is written in the same transaction as the prices, so there is never one without the other.
- A price for a day is shown only if that day was collected in that store. Otherwise the answer is "No data".

## Consequences

- We do not claim a price that we did not see, so a store is never accused because of our own failure.
- The periods stay as they are. A failed day does not create thousands of new rows.
- Every query for the price on a day must also look at `collected_day`.
- For the days before this table, a day counts as collected if any price of that store started or ended on it.

## Alternatives considered

- **End all periods of a failed store:** needs no new table, but the next day would start about 10,000 equal periods again, and the check for an incomplete list (ADR-0021) would have nothing to compare with.
- **Use `scrape_run`:** it has one row per chain, so it does not say which store failed.
- **Show the last known price:** usually right, but sometimes a guess, and a wrong guess accuses a store.
