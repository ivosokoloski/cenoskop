# ADR-0004: Local environment with Docker Compose (Postgres 18 + pgvector, Azurite)

- Status: accepted
- Date: 2026-12-04
- Plan reference: `docs/plan.md`, steps 9 and 10 (decision 15)

## Context

Development needs a database and file storage without a cloud account. Tests and local runs should use the same database engine and version as the demo. The schema will need the `vector`, `pg_trgm` and `btree_gist` extensions.

## Decision

- `infra/docker-compose.yml` runs two services, published on `127.0.0.1` only:
  - **Postgres** from `pgvector/pgvector:pg18`, the same image Testcontainers uses.
  - **Azurite** `3.38.0`, blob service only, as the local stand-in for Azure Blob Storage.
- Versions are pinned; no `latest`.
- Data is kept in named volumes.
- The Spring profile `local` (`application-local.yaml`) holds the datasource settings of the compose database. These credentials are local-only and may live in git.
- `spring.jpa.open-in-view` is `false`, so database access happens in the service layer.

## Consequences

- `docker compose up` is enough to run the backend locally.
- A major version upgrade is a deliberate change in two places (compose and `TestcontainersConfiguration`), and old local volumes must be recreated.
- Real secrets for the demo must come from Key Vault, never from a profile file.

## Alternatives considered

- Postgres 19: newer than the latest version Flyway has been verified with (18).
- Plain `postgres` image: does not include `vector`.
- `latest` tags: the environment could change without a commit.
- A real Azure storage account for development: needs network access and spends student credits.
