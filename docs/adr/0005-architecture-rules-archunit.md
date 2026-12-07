# ADR-0005: Package structure and architecture rules with ArchUnit

- Status: accepted
- Date: 2026-12-07
- Plan reference: `docs/plan.md`, steps 4, 7 and 12; builds on ADR-0001

## Context

ADR-0001 chose a modular monolith. Boundaries between modules only help if they stay true over time, and a code review will not always notice a wrong import. The layers are `modules -> core -> shared`. Step 12 says a module may use another only through its Facade, but no Facade exists yet, so that rule cannot be written today.

## Decision

- The package structure from step 12 is created now, with a `package-info.java` in each package (Git does not keep empty folders): `core/` (config, security, errors, outbox, storage, time, jobs, ai), `modules/` (catalog, scraping, receipts, matching, users) and `shared/`.
- **ArchUnit** (`archunit-junit5`, test scope) checks the rules in `ArchitectureTest`:
  1. `shared` does not depend on `core` or `modules`.
  2. `core` does not depend on `modules`.
  3. Modules (slices of `com.cenoskop.modules.(*)..`) do not depend on each other.
- `ArchitectureTest` is a unit test (`*Test`): it reads compiled classes only, so it needs no Spring and no Docker and runs in the `pre-push` hook.
- Rules use `allowEmptyShould(true)` while the packages are empty.

## Consequences

- A wrong dependency fails the build immediately, with the exact class and line in the message.
- Rule 3 is temporary and stricter than the plan: it forbids all dependencies between modules. When the first module needs another, rule 3 is replaced by "only through the other module's Facade" (step 12). The plan itself does not change.
- `allowEmptyShould(true)` must be removed once the packages hold real classes; otherwise a rule that matches no classes would pass silently.
- Each rule is checked by breaking it on purpose with a temporary class (plan step 7). Rule 3 was first written wrongly (it also forbade classes inside the same module) and was corrected to use slices.

## Alternatives considered

- Java modules (JPMS): stronger isolation, but heavy tooling and a poor fit with Spring.
- Separate Maven modules per module: real compile-time boundaries, but more build complexity for one developer.
- Rely on code review only: boundaries erode silently.
