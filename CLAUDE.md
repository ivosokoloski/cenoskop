# Cenoskop

Compares a user's fiscal receipt with the official daily price lists of Macedonian supermarkets. Portfolio project; every part must be explainable by the owner in an interview. The single source of truth is `docs/plan.md` (Macedonian). Read it before non-trivial work and update it before code when a decision changes.

## Layout

- `backend/` Spring Boot 4, Java 25, Maven (`mvnw`). Package `com.cenoskop`: `core/` (infrastructure), `modules/` (catalog, scraping, receipts, matching, users), `shared/` (pure functions).
- `frontend/` Vite, React, TypeScript, pnpm. `src/`: `app/`, `features/`, `shared/`, `test/`.
- `infra/` docker-compose and Azure scripts. `docs/adr/` decisions. `docs/eval/` eval reports.

## Commands

- Local services (from the root): `docker compose -f infra/docker-compose.yml up -d --wait` (Postgres + pgvector, Azurite); `down` stops them, `down -v` also deletes the data.
- Run backend locally (from `backend/`): `./mvnw spring-boot:run -Dspring-boot.run.profiles=local` (quote the `-D` argument in PowerShell).
- Backend (from `backend/`): `./mvnw test` (unit tests, no Docker), `./mvnw verify` (+ `*IT` integration tests with Testcontainers and `spotless:check`; needs Docker), `./mvnw spotless:apply` (format).
- Test naming: `*Test` = unit (Surefire), `*IT` = integration (Failsafe). Anything needing Spring or a database is `*IT`.
- Frontend (from `frontend/`): `pnpm install`, `pnpm dev`, `pnpm lint`, `pnpm build`.

## Rules

- Language: code, comments, commits, PRs and README in English. UI is MK + EN. Plans in Macedonian.
- Git: trunk-based. Every step is a short branch (`feat/...`, `fix/...`, `chore/...`) and a PR with squash merge. Never push to `main`. Conventional Commits (`feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `ci`, `perf`, `db`). Never use `--no-verify`.
- Tests are written in the same PR as the code. Real Postgres via Testcontainers (image `pgvector/pgvector`), never H2. The LLM is always faked in normal tests. Never use `Thread.sleep` (use Awaitility). Never disable or delete a test to make a build pass.
- Architecture: dependencies go `modules -> core -> shared`, never back. A module is used by others only through its Facade. Classes are package-private unless they are the module's public API. `domain/` is pure Java (no Spring, no DB); business rules live there.
- Money: `NUMERIC(12,2)` and `BigDecimal`, never `double`; JSON money is a string.
- Database: schema changes only through a Flyway migration. SQL uses parameters only.
- Errors: `ProblemDetail` with a stable `code`. Another user's resource returns 404, not 403.
- Ask before adding a dependency. Ask before each larger step.

## Code conventions

- Constructor injection со private final, без @Autowired на полиња.
- Класи од туѓи библиотеки (Clock, Blob клиент…) се креираат со @Configuration + @Bean.
- Важните позадински задачи одат преку outbox + @Scheduled, не @Async (@Async ја губи задачата ако апликацијата падне).
- JPA за обичен CRUD, JdbcClient со SQL за посебните барања; @Transactional на ниво на сервис; контролерите враќаат DTO records, никогаш ентитети.

## Learning

- Кога првпат воведуваш некој од овие поими (DI, @Bean, @Scheduled, @Transactional, JPA наспроти JDBC, релации, HTTP методи и статуси), објасни ми го во 3 до 4 реченици и кажи ми како би го кажал на интервју.

## Decisions and documentation

- Изворот на вистината се docs/plan.md и docs/adr/. Пред секоја поголема задача прочитај го делот од планот што се однесува на неа.
- Секоја нова или сменета одлука (технологија, шема на база, API, структура, инфраструктура) се запишува во истиот PR: нов ADR во docs/adr/ (контекст, одлука, зошто, алтернативи) и, ако е потребно, ажуриран docs/plan.md.
- Ако задачата бара нешто што е во спротивност со планот, застани и прашај ме пред да го смениш.
- На крајот на секој PR, во описот наведи дали има нова одлука и каде е запишана.

## Working mode (Learning)

The owner writes most of the code. For each new pattern Claude explains it and writes one first example with comments; the owner writes the similar ones; Claude reviews and gives guidance, not finished solutions. Claude takes over repetitive work only when the owner says so.

The owner practices Git and testing: they run the tests, commit, push and open PRs themselves. Claude explains the steps and suggests commit and PR texts (without attribution lines), and runs these only when asked.
