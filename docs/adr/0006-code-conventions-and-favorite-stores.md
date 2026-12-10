# ADR-0006: Backend code conventions and favorite stores as many-to-many

- Status: accepted
- Date: 2026-12-10
- Plan reference: `docs/plan.md`, steps 10 (M4) and 12

## Context

The first real backend classes are about to be written. Wiring, background work, data access and API shapes should follow one pattern from the start. M4 compares a basket across stores, so users need a way to pick the stores they care about.

## Decision

- **Dependency injection:** constructor injection with `private final` fields; no `@Autowired` on fields.
- **Third-party classes** (`Clock`, the Blob client, ...) are created with `@Configuration` + `@Bean`.
- **Important background work** goes through the outbox plus `@Scheduled`, not `@Async`.
- **Data access:** JPA for plain CRUD, `JdbcClient` with SQL for special queries (price on day D, `SKIP LOCKED`, `pg_trgm`, vectors).
- **Transactions:** `@Transactional` at the service level.
- **API:** controllers return DTO records, never entities.
- **Favorite stores (M4):** user and store are related with `@ManyToMany` through the join table `user_favorite_store`.

The rules are listed in `CLAUDE.md`, section "Code conventions".

## Consequences

- Classes can be built in unit tests with plain `new`, and `Clock` can be faked.
- A background task survives a crash because it is stored in the database in the same transaction as the data.
- Two data access styles live side by side, so each query needs a deliberate choice.
- DTOs add some mapping code, but the database model can change without changing the API.
- `user_favorite_store` is added by a Flyway migration in M4; no schema change now.
- `users` and `catalog` are different modules, and a JPA relation between their entities would break the module rules (ADR-0005). How the relation is mapped across the boundary has to be settled before M4.

## Alternatives considered

- Field injection: shorter, but hides dependencies and makes tests need Spring.
- `@Async`: simple, but the task is lost if the application stops.
- JPA for everything: awkward for the special PostgreSQL queries. JDBC for everything: much hand-written CRUD.
- Returning entities: leaks the database model and invites lazy loading errors (`open-in-view` is off).
- An explicit join entity for favorites: better if the relation gets its own fields (for example the date added); not needed so far.
