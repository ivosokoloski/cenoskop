# ADR-0019: A record of every price collection

- Status: accepted
- Date: 2026-12-31
- Plan reference: `docs/plan.md`, steps 4 and 9

## Context

Prices are collected every day without anyone watching. A failure is only written to the log of the server. We need to know whether a day was collected, and later to send an alarm.

## Decision

The table `scrape_run` gets one row per chain for every collection, with:

- when it started and finished;
- how many stores succeeded and failed;
- how many products were saved;
- a status: `RUNNING`, `SUCCEEDED` (every store), `PARTIAL` (some stores failed) or `FAILED` (no store succeeded).

The row is written before the first store is collected and updated at the end.

## Consequences

- A row that stays `RUNNING` shows that the application stopped in the middle.
- A day without a row shows that the collection never started, for example because the server was off.
- The alarm can be built on this table, without reading logs.
- The reason why a store failed stays in the log.

## Alternatives considered

- **One row per store:** more detail, but the alarm needs one answer per chain, and the log has the details.
- **Only logs:** nothing to query, and logs are lost when the container is replaced.
