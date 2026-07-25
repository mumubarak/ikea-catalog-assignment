# IKEA Range Catalog API

A small Spring Boot service for managing an IKEA product catalog. You can create products,
fetch them (by id or as a paginated list), and search for them with typo-tolerant fuzzy matching.

Built with **Java 21**, **Spring Boot 4.1**, and **Maven**. Data lives in memory, so the app
runs with zero external setup — just start it.

---

## Running it

**With Maven:**

```bash
./mvnw spring-boot:run
```

**With Docker:**

```bash
docker build -t catalog .
docker run -p 8080:8080 catalog
```

The app starts on `http://localhost:8080` and seeds a handful of IKEA food products on startup,
so there's data to play with immediately.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec: `http://localhost:8080/v3/api-docs`

## API

| Method | Path | What it does |
|---|---|---|
| `POST` | `/products` | Create a product (validated; rejects duplicate names with `409`) |
| `GET` | `/products/{id}` | Get one product (`404` if it doesn't exist) |
| `GET` | `/products?page=0&size=20` | Paginated list |
| `GET` | `/search?query=meatbal` | Fuzzy search by name/category, ranked best-match first |

Errors come back in one consistent JSON shape (timestamp, status, message, and field errors
for validation failures).

---

## How it's put together

The code is grouped by feature (`product`, plus shared bits under `common`), and each request
flows through the usual layers: **controller → service → repository**, with a **mapper** turning
domain objects into response DTOs.

The fuzzy search is the most interesting part. It uses **Damerau-Levenshtein distance** behind a
`FuzzyMatcher` interface (Strategy pattern), so the algorithm can be swapped without touching the
search flow. Text is normalized first (accents stripped, lower-cased, tokenized), each query word
is scored against the product's words, and the results are filtered by a configurable threshold.

---

## Trade-offs I made

These were deliberate choices to keep the solution focused and simple for the assignment scope:

- **In-memory storage instead of a database.** No setup, fast to run, easy to test. The cost is
  that data disappears on restart and it only works as a single instance. I used a
  `ConcurrentSkipListMap` keyed by name so listing stays sorted and the duplicate-name check is
  cheap, rather than re-sorting on every request.
- **Search is a full in-memory scan.** Every query scores every product. That's perfectly fine
  for a catalog this size and keeps the code simple, but it wouldn't scale to millions of rows —
  that's a job for a real search index.
- **Damerau-Levenshtein over a search engine.** It's self-contained (no Elasticsearch to run) and
  handles the common typos, including swapped letters. It doesn't do stemming, synonyms, or
  relevance tuning the way a dedicated engine would.
- **Duplicate-name check is check-then-act.** Simple and correct for a single in-memory instance,
  but under real concurrency a database unique constraint would be the atomic, race-free way.
- **Hand-written mapper and DTOs (no Lombok/MapStruct).** More lines, but nothing hidden — the
  code does exactly what it says.

## Assumptions

- Product **names are unique** (case-insensitive).
- The catalog is **small enough to hold in memory** and scan on each search.
- The service runs as a **single instance** (no clustering or shared state).
- **IDs are server-generated UUIDs**; clients don't supply them.
- Prices are positive and in a single, unspecified currency.
- Search looks at **name and category** only (not the free-text description).
- Endpoints are **open** — no authentication is required.

## To make it production-ready

The natural next steps, roughly in priority order:

- **Real persistence** — Postgres + Spring Data JPA, with a unique index on product name and
  schema migrations (Flyway). This also fixes the duplicate-name race for free.
- **Scalable search** — Postgres trigram (`pg_trgm`) for moderate scale, or Elasticsearch/OpenSearch
  for large catalogs and richer relevance.
- **Full CRUD** — update and delete endpoints (only create/read exist today).
- **Security** — authentication and authorization (Spring Security + JWT/OAuth2).
- **Observability** — Spring Boot Actuator health checks, metrics (Micrometer/Prometheus),
  and structured logging/tracing.
- **API versioning** (`/api/v1/...`) and a CI pipeline that runs the tests on every push.
- **Docker hardening** — run as a non-root user and add a container health check.
- **Configuration** — externalize settings (port, search threshold, pagination defaults) to
  `application.properties` or environment variables.
- **Rate limiting** — prevent abuse of the search endpoint.
- **Internationalization** — support multiple languages and character sets in search.
- Multiple **environments** (dev, staging, prod) with separate configs and secrets.
- gitignore, CI/CD, and deployment scripts for a real-world workflow.
- configurable logging levels and structured logs for easier debugging in production.
- docker-compose for local development with a database.

---

## Testing

```bash
./mvnw test
```

The suite covers the search algorithm in depth (edit distance, transpositions, normalization,
scoring, pagination) as well as the controllers, services, and validation.

> Note: the project targets Java 21, so you'll need a JDK 21 on your `PATH` (or use the Docker
> build, which bundles it).
