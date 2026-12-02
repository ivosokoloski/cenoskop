# ADR-0001: Monorepo, Maven, modular monolith

- Status: accepted
- Date: 2026-12-02
- Plan reference: `docs/plan.md`, steps 4, 8 and 12 (decisions 13 and 14)

## Context

One developer, one database, a cheap single-VM demo, and a project meant to be explained in an interview. API, generated TypeScript types and tests change together.

## Decision

- **Monorepo** with `backend/`, `frontend/` and `infra/`. The root holds only tooling for git hooks (husky, commitlint).
- **Maven** for the backend (known from university).
- **Modular monolith**: one Spring Boot app with modules `catalog`, `scraping`, `receipts`, `matching`, `users`, infrastructure in `core/`, pure functions in `shared/`. Roles API and worker are Spring profiles of the same jar.
- Module boundaries are enforced by package-private classes, a Facade per module and an ArchUnit test. Dependencies point `modules -> core -> shared`.

## Consequences

- One PR can change API, types and tests atomically; one CI pipeline and one deployable.
- Modules can be extracted later because they only talk through Facades.
- Boundaries are not enforced by the deployment, so discipline depends on the ArchUnit test staying green.
- Hooks and CI need path filters so a backend change does not run frontend jobs.

## Alternatives considered

- Microservices: too much operational cost for one developer and ~1 GB RAM.
- Separate repos for backend and frontend: API changes would need coordinated PRs.
- Gradle: no advantage for this project; Maven is already familiar.
