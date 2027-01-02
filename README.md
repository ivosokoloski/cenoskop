# Cenoskop (Ценоскоп)

**Check your supermarket receipt against the official daily price lists of Macedonian stores.**
Did the store charge what it published that day? What would the same basket cost elsewhere? How fast do the prices of _your_ products grow?

[![Backend CI](https://github.com/ivosokoloski/cenoskop/actions/workflows/ci.yml/badge.svg)](https://github.com/ivosokoloski/cenoskop/actions/workflows/ci.yml)
[![Frontend CI](https://github.com/ivosokoloski/cenoskop/actions/workflows/frontend.yml/badge.svg)](https://github.com/ivosokoloski/cenoskop/actions/workflows/frontend.yml)
![Java 25](https://img.shields.io/badge/Java-25-orange)
![Spring Boot 4](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F)
![React 19](https://img.shields.io/badge/React-19-61DAFB)
![PostgreSQL 18](https://img.shields.io/badge/PostgreSQL-18_+_pgvector-336791)

---

**Live demo:** https://9.205.252.229.sslip.io (for now it only shows that the backend and the database are up)

## Project status

> A portfolio project, built in the open, one small pull request at a time.
> **Last updated: December 2026.** This section is updated at the end of every month.

```
Overall   ████░░░░░░░░░░░░░░░░   ~22 %
Current   M1 · Price collector  ████████████████░░░░  ~82 %
```

| Milestone | What works when it is done                                                        | Status         |
| --------- | --------------------------------------------------------------------------------- | -------------- |
| **M0**    | **Skeleton:** monorepo, CI, tests, local environment, first deploy to Azure       | ✅ done        |
| M1        | **Price collector:** daily scraping of official price lists, price history        | 🚧 in progress |
| M2        | **Receipts:** log in, photograph a receipt, AI reads the items, user can correct  | ⏳ planned     |
| M3        | **Matching + verdict:** "paid vs. published" report. _Interview-ready gate_       | ⏳ planned     |
| M4        | More chains, basket comparison, personal inflation, desktop analysis              | ⏳ planned     |
| M5        | Matching v2 (embeddings, LLM as a judge), public evaluation metrics               | ⏳ planned     |
| M6        | AI shopping-list agent with tools and guardrails                                  | ⏳ planned     |

Target for the M3 gate: February–March 2027 (a soft target; earlier is a bonus).
The percentages are my own estimate, not a measurement. The milestone weights are M0 10 %, M1 15 %, M2 25 %, M3 20 %, M4 to M6 10 % each.
M0 is complete: the demo deploys by itself on every merge, a failing test blocks the pull request, and only ports 80 and 443 are open.
M1 so far: the catalog tables, where the database itself rejects overlapping price periods, saving a price so that a new period starts only when it changes, finding a product by its normalized name, reading a whole Vero price list page by page, and the rule that leaves out products whose price is ambiguous. A whole price list of a store can be saved in one transaction. The server collects all 14 Vero stores every day at 10:30. Every run is recorded with its result. `/api/health/collection` tells whether today's collection is healthy. A daily GitHub Actions check asks it and fails if it is not, so GitHub sends an e-mail. An incomplete list, or one that was not published today, is refused, and the database knows on which days each store was collected. The second chain, Stokomak, is next.

## What it does

1. **Payment check.** Compares what you paid with what the store published that day, in that store.
2. **Same receipt elsewhere.** Prices the same basket in other chains on the same day, from official data.
3. **Personal inflation.** Tracks how the prices of the products _you_ buy change between purchases.
4. **Name matching.** Links abbreviated receipt names (`ЈОГ.ДЕЛТА 2.8% 1Л`) to the official product catalogue.

By law, Macedonian retailers must publish daily price lists on their websites before 10:00, without a login. Cenoskop collects them every working day and keeps the history.

A verdict is deliberately strict: **"OVERPAID"** is shown only when the match is highly confident, a price for that day and store exists, and the difference is more than 1 denar. Otherwise the answer is "Check" or "No data".


## Tech stack

| Area           | Choice                                                                                  | State        |
| -------------- | --------------------------------------------------------------------------------------- | ------------ |
| Backend        | Java 25, Spring Boot 4.2, Spring Data JPA, JdbcClient, Flyway, Actuator, springdoc, Jsoup | ✅ in repo   |
| Database       | PostgreSQL 18 + `pgvector`, `pg_trgm`, `btree_gist`                                      | ✅ in repo   |
| Frontend       | React 19, TypeScript, Vite, pnpm, Vitest + Testing Library + MSW (fake backend in tests)| ✅ in repo   |
| Frontend (next)| TanStack Query + Router, React Hook Form + zod, Tailwind + shadcn/ui, i18n (MK + EN)     | ⏳ planned   |
| Tests          | JUnit 5, AssertJ, Testcontainers (real Postgres), ArchUnit, MockMvc, Awaitility, Playwright | ✅ / ⏳     |
| Quality        | Spotless (palantir-java-format), ESLint + import boundaries, commitlint, husky           | ✅ in repo   |
| CI             | GitHub Actions, `main` protected: pull request + green checks only                       | ✅ in repo   |
| Local          | Docker Compose: Postgres + pgvector, Azurite (local Blob Storage)                        | ✅ in repo   |
| Images         | Multi-stage Dockerfiles (backend JRE, frontend Caddy), built for `amd64` | ✅ in repo   |
| Cloud          | Azure VM (x64) + Docker Compose + Caddy, Blob Storage, Key Vault                         | ✅ running   |
| Deploy         | GHCR + GitHub Actions + OIDC (no stored keys) + Run Command (no SSH)                     | ✅ on every merge |
| AI             | LLM for reading receipts and choosing among candidates; embeddings in M5                 | ⏳ planned   |

## Engineering practices

- **Trunk-based, small pull requests.** One short branch per step, squash merge, Conventional Commits.
- **Two guards.** Fast local hooks (format, unit tests, lint) and CI (everything, including integration tests with a real database). `main` accepts only pull requests with green checks. This was proven by breaking a test on purpose.
- **Tests next to code, in the same PR.** `*Test` = unit (Surefire), `*IT` = integration (Failsafe). No H2, no `Thread.sleep`, no disabled tests.
- **Schema changes only through Flyway migrations.** SQL uses parameters only.
- **Architecture is tested**: ArchUnit on the backend, `eslint-plugin-boundaries` on the frontend.

## Run it locally

You need Java 25, Node 22, pnpm and Docker.

```bash
# 1. Postgres (with pgvector) and Azurite
docker compose -f infra/docker-compose.yml up -d --wait

# 2. Backend (from backend/), then open http://localhost:8080/api/health
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# 3. Frontend (from frontend/)
pnpm install
pnpm dev
```

Or run the whole application in containers, the way the demo will run (Caddy, backend, Postgres) and open http://localhost:

```bash
DB_PASSWORD=choose-one docker compose -f infra/docker-compose.demo.yml up -d --build --wait
```

Tests:

```bash
cd backend  && ./mvnw verify   # formatting + unit + integration tests (needs Docker)
cd frontend && pnpm lint && pnpm test && pnpm build
```

## Repository layout

```
backend/    Spring Boot (Maven): core/ (infrastructure), modules/, shared/ (pure functions)
frontend/   React + TypeScript: app/, features/, shared/, test/
infra/      docker-compose and Azure scripts
docs/       plan.md (the single source of truth, in Macedonian), adr/ (decisions), eval/ (reports)
```

## Documentation

- [`docs/plan.md`](docs/plan.md): the full technical plan (in Macedonian): data model, architecture, AI design, API, testing, infrastructure and milestones with "done when" checks.
- [`docs/adr/`](docs/adr): Architecture Decision Records, each with context, decision, consequences and alternatives.

| ADR                                                              | Topic                                              |
| ---------------------------------------------------------------- | -------------------------------------------------- |
| [0001](docs/adr/0001-monorepo-maven-modular-monolith.md)         | Monorepo, Maven, modular monolith                  |
| [0002](docs/adr/0002-git-hooks-tooling.md)                       | Git hooks and commit tooling                       |
| [0003](docs/adr/0003-java-format-and-test-split.md)              | Java formatting, unit/integration test split       |
| [0004](docs/adr/0004-local-environment.md)                       | Local environment with Docker Compose              |
| [0005](docs/adr/0005-architecture-rules-archunit.md)             | Package structure and ArchUnit rules               |
| [0006](docs/adr/0006-code-conventions-and-favorite-stores.md)    | Code conventions                                   |
| [0007](docs/adr/0007-openapi-and-no-coverage-gate.md)            | OpenAPI with springdoc; coverage gate postponed    |
| [0008](docs/adr/0008-ci-github-actions.md)                       | CI with GitHub Actions                             |
| [0009](docs/adr/0009-frontend-boundaries-eslint.md)              | Frontend import boundaries                         |
| [0010](docs/adr/0010-container-images.md)                        | Container images                                   |
| [0011](docs/adr/0011-azure-region-and-vm-size.md)                  | Azure region and VM size                           |
| [0012](docs/adr/0012-publish-images-ghcr.md)                      | Publishing images to GHCR                          |
| [0013](docs/adr/0013-deploy-script-run-command.md)                  | Deploy script through Run Command                  |
| [0014](docs/adr/0014-automatic-deploy-oidc.md)                        | Automatic deploy with OIDC                         |
| [0015](docs/adr/0015-catalog-prices.md)                               | Which prices a price period stores                 |
| [0016](docs/adr/0016-ambiguous-product-names.md)                      | Same product name with different prices             |
| [0017](docs/adr/0017-product-name-normalization.md)                   | Normalizing product names                          |
| [0018](docs/adr/0018-products-missing-from-price-list.md)             | Products missing from today's price list           |
| [0019](docs/adr/0019-scrape-run.md)                                   | A record of every price collection                 |
| [0020](docs/adr/0020-collection-alarm.md)                             | The collection alarm comes from outside the server |
| [0021](docs/adr/0021-incomplete-price-list.md)                        | An incomplete price list is not saved              |
| [0022](docs/adr/0022-price-list-date.md)                              | Only a price list published today is saved         |
| [0023](docs/adr/0023-collected-days.md)                               | We record on which days a store was collected      |

## Author

Ivo Sokoloski, a student. Built to learn the whole full-stack and AI toolchain, and to be able to explain every part of it.
