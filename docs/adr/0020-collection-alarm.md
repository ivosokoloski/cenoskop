# ADR-0020: The alarm for price collection comes from outside the server

- Status: accepted
- Date: 2027-01-02
- Plan reference: `docs/plan.md`, step 4 and the section about the demo server

## Context

`scrape_run` records every collection (ADR-0019), but nobody is told when a day is missing or fails. A missed day cannot be collected later. A server that is off cannot report that it is off.

## Decision

- The backend answers at `/api/health/collection` whether today's collection is healthy. The address is public and shows only a status, a date and counts.
- A scheduled GitHub Actions workflow asks that address every day after the collection. If the answer is not healthy, or there is no answer, the workflow fails and GitHub sends an e-mail.
- The collection is a problem when:
  - there is no run today;
  - the status of the run is not `SUCCEEDED`, so one failed store is enough;
  - fewer than 80 % of the products of the previous successful run were saved.

## Consequences

- No mail library, mail account or password is needed.
- The alarm also works when the server or the application is down.
- GitHub may start a scheduled workflow late, and it disables scheduled workflows in a public repository after 60 days without activity.
- After a real, lasting drop the alarm is sent once, because the next day is compared with the lower number.
- The limit of 80 % is a first estimate. The first two days differed by 0.2 %.

## Alternatives considered

- **The backend sends the e-mail:** needs a library and a secret, and is silent when the server is down.
- **Azure Monitor:** also works from outside, but adds Azure resources to create and maintain.
