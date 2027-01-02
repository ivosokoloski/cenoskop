# ADR-0022: Only a price list published today is saved

- Status: accepted
- Date: 2027-01-02
- Plan reference: `docs/plan.md`, step 4

## Context

Every page of a Vero price list says when it was last updated, for example "29/12/2026 8:02". We ignored it. If Vero did not update the list, we would save old prices as today's prices. The number of products would look normal, so no alarm would be sent.

## Decision

- The date is read from every page. The day comes first, then the month.
- If a page is from another day, or has no date, it is an error: nothing of that store is saved and the alarm is sent.

## Consequences

- A saved price was really published on that day.
- A list that is updated while we download it is not a problem, because the day stays the same.
- The law requires a list on every working day. If Vero does not publish one on some Sunday or holiday, that day has no data and an alarm is sent. The list was updated on 1 and 2 January 2027; Sundays are not checked yet.

## Alternatives considered

- **Save the list under its own date:** that day was already collected, and the newer day would still look empty.
- **Check only the first page:** cheaper, but the pages could come from two different days.
