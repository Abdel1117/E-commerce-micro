# Mini e-commerce: Spring Boot microservices MVP

A small, runnable learning project: a product catalog service and an order service (Spring Boot 4.2,
Java 21), each with its own PostgreSQL database, a React + TypeScript frontend, and nginx in front.
The code has short comments explaining Spring concepts, with FastAPI comparisons where useful.

## Architecture

```
   Browser
      |
      |  http://localhost   (nginx is the ONLY container published to the host)
      v
+-------------------------+
|          nginx          |   /           -> React app (static build, SPA fallback)
|   (frontend + proxy)    |   /docs/**    -> Swagger UI of each service
+-------------------------+
      |                 \
      | /api/products     \  /api/orders
      | /api/categories    \      (the /api prefix is stripped)
      v                     v
+-------------------+               +-------------------+
|  product-service  |  REST call    |   order-service   |
|      :8081        | <------------ |      :8082        |
|                   | GET /products/{id}                |
+-------------------+               +-------------------+
      |                                     |
      v                                     v
+-------------------+               +-------------------+
|    product-db     |               |     order-db      |
|  PostgreSQL 16    |               |   PostgreSQL 16   |
+-------------------+               +-------------------+
  network: product-data               network: order-data
```

- **Database per service**: each service owns its database, and Docker networks enforce it:
  order-service cannot even reach `product-db`.
- **Order creation** is synchronous: order-service asks product-service for each product (name,
  price, stock), rejects the order if a product is unknown or stock is short, then stores a
  *snapshot* of name and price. It never joins across databases.
- Stock is only **checked**, not reserved yet. That comes with messaging/Saga in V4 (see [docs/ROADMAP.md](docs/ROADMAP.md)).

## Quick start

Prerequisite: Docker Desktop (or Docker Engine + Compose v2).

```bash
cp .env.example .env        # first time only, then edit the passwords
docker compose up --build
```

The first build takes a few minutes (Maven and npm download dependencies inside Docker). Then:

| What                          | URL                                              |
|-------------------------------|--------------------------------------------------|
| Web app                       | http://localhost                                 |
| product-service Swagger UI    | http://localhost/docs/products/                  |
| order-service Swagger UI      | http://localhost/docs/orders/                    |
| OpenAPI JSON                  | http://localhost/docs/products/v3/api-docs, http://localhost/docs/orders/v3/api-docs |
| Health                        | http://localhost/docs/products/actuator/health, http://localhost/docs/orders/actuator/health |

Stop with `docker compose down` (data kept) or `docker compose down -v` (also deletes both
databases; Flyway recreates and reseeds them on the next start).

## API: curl examples

All calls go through nginx at `http://localhost/api/...`.
The examples use bash syntax (Git Bash, WSL, macOS, Linux). In Windows PowerShell, use `curl.exe`
and put JSON bodies in a file: `curl.exe -X POST ... -d "@body.json"`.

### product-service

```bash
# List products: paginated (page is 0-based), optional filters
curl "http://localhost/api/products"
curl "http://localhost/api/products?categoryId=2&search=java&page=0&size=5&sort=price,desc"

# Get one product
curl http://localhost/api/products/1

# Create a product -> 201 Created + Location header
curl -i -X POST http://localhost/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Webcam","description":"1080p USB webcam","price":49.90,"stock":10,"categoryId":1}'

# Update it (full replacement)
curl -X PUT http://localhost/api/products/12 \
  -H "Content-Type: application/json" \
  -d '{"name":"Webcam HD","description":"1080p USB webcam","price":44.90,"stock":8,"categoryId":1}'

# Delete it -> 204 No Content
curl -i -X DELETE http://localhost/api/products/12

# List categories
curl http://localhost/api/categories
```

### order-service

```bash
# Place an order -> 201 Created
curl -i -X POST http://localhost/api/orders \
  -H "Content-Type: application/json" \
  -d '{"items":[{"productId":1,"quantity":2},{"productId":5,"quantity":1}]}'

# Get one order
curl http://localhost/api/orders/1

# List all orders (newest first)
curl http://localhost/api/orders
```

### Error responses

Every error is an [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) `application/problem+json` body.

```bash
# 404: unknown product
curl http://localhost/api/products/999

# 400: validation errors, listed per field under "errors"
curl -X POST http://localhost/api/products -H "Content-Type: application/json" \
  -d '{"name":"","price":-1}'

# 400: insufficient stock (product 10, "Cast Iron Skillet", has 2 in stock)
curl -X POST http://localhost/api/orders -H "Content-Type: application/json" \
  -d '{"items":[{"productId":10,"quantity":5}]}'

# 400: unknown product in an order
curl -X POST http://localhost/api/orders -H "Content-Type: application/json" \
  -d '{"items":[{"productId":999,"quantity":1}]}'

# 503: product-service is down -> clean error, no stack trace
docker compose stop product-service
curl -X POST http://localhost/api/orders -H "Content-Type: application/json" \
  -d '{"items":[{"productId":1,"quantity":1}]}'
docker compose start product-service
```

### What the responses look like

```http
POST /api/orders  ->  201 Created
Location: http://localhost/api/orders/1

{"id":1,"status":"PENDING","totalAmount":219.97,"createdAt":"2026-11-30T18:31:04.437567103Z",
 "items":[{"productId":1,"productName":"Wireless Headphones","unitPrice":89.99,"quantity":2,"lineTotal":179.98},
          {"productId":5,"productName":"Java Fundamentals","unitPrice":39.99,"quantity":1,"lineTotal":39.99}]}
```

```http
POST /api/orders (stock too low)  ->  400 Bad Request
Content-Type: application/problem+json

{"detail":"Not enough stock for 'Cast Iron Skillet' (product 10): requested 5, available 2",
 "status":400,"title":"Insufficient stock","productId":10,"requested":5,"available":2}
```

```http
POST /api/products (invalid body)  ->  400 Bad Request

{"detail":"One or more fields are invalid.","status":400,"title":"Validation failed",
 "errors":{"name":"must not be blank","categoryId":"must not be null","stock":"must not be null","price":"must be greater than 0"}}
```

```http
POST /api/orders (product-service stopped)  ->  503 Service Unavailable
Retry-After: 5

{"detail":"Product service is unavailable. Please try again shortly.","status":503,"title":"Service unavailable"}
```

## Tests

```bash
cd product-service && ./mvnw verify   # @WebMvcTest + @DataJpaTest (needs Docker running: Testcontainers)
cd order-service   && ./mvnw verify   # unit test of the order logic with a mocked ProductClient
```

On Windows cmd or PowerShell use `mvnw.cmd verify`. The Docker image builds skip tests (`-DskipTests`),
because Testcontainers can't start containers inside `docker build`.

## Local development outside Docker

- **Frontend with hot reload**: uncomment the `ports:` of `product-service` and `order-service` in
  `docker-compose.yml`, run `docker compose up -d`, then:
  ```bash
  cd frontend
  npm install
  npm run dev        # http://localhost:5173, Vite proxies /api like nginx does
  ```
- **A service from your IDE**: uncomment its database's `ports:` in `docker-compose.yml`, run
  `docker compose stop product-service` (for example), then start `ProductServiceApplication`
  with `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` set to the values in your `.env`.
  `application.yml` already points at `localhost:5432` (products) and `localhost:5433` (orders).

## Project layout

```
.
├── docker-compose.yml      all containers, networks, healthchecks
├── .env.example            DB credentials and nginx port (copy to .env)
├── nginx/nginx.conf        SPA serving, /api routing, /docs (Swagger)
├── docs/ROADMAP.md         what comes after the MVP
├── frontend/               React 18 + Vite + TypeScript + Tailwind CSS v4 (pages/, cart/, api/, components/)
├── product-service/        Spring Boot, port 8081
└── order-service/          Spring Boot, port 8082
```

Inside each service (`src/main/java/com/example/<service>/`):

| Package       | Role                                                                 |
|---------------|----------------------------------------------------------------------|
| `controller/` | HTTP layer: routes, request parsing, status codes                    |
| `service/`    | Business logic and transactions                                      |
| `repository/` | Spring Data JPA interfaces (DB access)                               |
| `entity/`     | JPA entities = tables                                                |
| `dto/`        | Request/response records: the API contract, never entities           |
| `exception/`  | Domain exceptions + `GlobalExceptionHandler` (ProblemDetail)         |
| `client/`     | (order-service) `ProductClient`, a `RestClient` call to product-service |
| `config/`     | `@Configuration` beans and typed settings                            |

## FastAPI → Spring cheat sheet

| FastAPI / Python                                   | Spring Boot                                                          | See                          |
|----------------------------------------------------|----------------------------------------------------------------------|------------------------------|
| `APIRouter(prefix="/products")`, `@router.get`     | `@RestController` + `@RequestMapping("/products")`, `@GetMapping`    | `ProductController`          |
| Pydantic request model                             | Java `record` + Bean Validation (`@NotBlank`, `@Positive`) + `@Valid` | `ProductRequest`             |
| `response_model=`                                  | Response `record` DTO, mapped from the entity                        | `ProductResponse`            |
| `Depends(get_service)`                             | Constructor injection (`final` fields + `@RequiredArgsConstructor`)  | `ProductService`             |
| SQLAlchemy model                                   | JPA `@Entity`                                                        | `Product`                    |
| SQLAlchemy queries                                 | Spring Data `JpaRepository`: derived queries, `Specification`s       | `ProductRepository`          |
| `with session.begin():`                            | `@Transactional`                                                     | `ProductService`             |
| Alembic                                            | Flyway: `src/main/resources/db/migration/V1__init.sql`               | `V1__init.sql`               |
| `raise HTTPException(404)` / `@app.exception_handler` | Throw a custom exception, handle it in `@RestControllerAdvice` → `ProblemDetail` | `GlobalExceptionHandler` |
| httpx                                              | `RestClient`                                                         | `ProductClient`              |
| pydantic-settings `BaseSettings`, env vars         | `application.yml` + `@ConfigurationProperties` (env vars override)  | `ProductServiceProperties`   |
| Built-in `/docs`                                   | springdoc-openapi: `/swagger-ui.html`                                | `OpenApiConfig`              |
| `TestClient` + `dependency_overrides`              | `@WebMvcTest` + `MockMvc` + `@MockitoBean`                           | `ProductControllerTest`      |
| pytest + `unittest.mock`                           | JUnit Jupiter + Mockito                                              | `OrderServiceTest`           |
| uvicorn                                            | Embedded Tomcat, inside the executable jar                           | `*Application.java`          |
| `pyproject.toml` / lock file                       | `pom.xml`; versions managed by `spring-boot-starter-parent`          | `pom.xml`                    |

## Spring Boot 4 notes

This project uses **Spring Boot 4.2.0**. Most tutorials online still target 3.x. These are the differences
you'll run into, all checked against the 4.2.0 artifacts used here:

| Topic | Typical Boot 3.x tutorial | Boot 4.2 (this project) |
|---|---|---|
| Web starter | `spring-boot-starter-web` | `spring-boot-starter-webmvc` (the old name still resolves but is deprecated) |
| Flyway | adding `flyway-core` is enough | `spring-boot-starter-flyway` is required (auto-configuration moved into its own module), plus `flyway-database-postgresql` |
| `RestClient.Builder` bean | comes with the web starter | separate `spring-boot-starter-restclient` |
| Test dependencies | one `spring-boot-starter-test` | one test starter per technology: `spring-boot-starter-webmvc-test`, `-data-jpa-test`, `-restclient-test`, ... (each brings `spring-boot-starter-test`) |
| `@WebMvcTest` package | `org.springframework.boot.test.autoconfigure.web.servlet` | `org.springframework.boot.webmvc.test.autoconfigure` |
| `@DataJpaTest` package | `org.springframework.boot.test.autoconfigure.orm.jpa` | `org.springframework.boot.data.jpa.test.autoconfigure` |
| `@AutoConfigureTestDatabase` package | `org.springframework.boot.test.autoconfigure.jdbc` | `org.springframework.boot.jdbc.test.autoconfigure` |
| Mocking a bean in a slice test | `@MockBean` | removed; use `@MockitoBean` (`org.springframework.test.context.bean.override.mockito`) |
| JSON | Jackson 2: `com.fasterxml.jackson.databind.ObjectMapper` | Jackson 3: packages are `tools.jackson.*` (e.g. `tools.jackson.databind.json.JsonMapper`). Annotations such as `@JsonIgnoreProperties` stay in `com.fasterxml.jackson.annotation`. Customize with `JsonMapperBuilderCustomizer` (was `Jackson2ObjectMapperBuilderCustomizer`); `@JsonComponent` is now `@JacksonComponent` |
| JSON property order | declaration order | Jackson 3 writes the properties of regular classes alphabetically, which is why `ProblemDetail` comes out as `detail, status, title`. Records (all our DTOs) keep declaration order |
| Behind a reverse proxy | `server.forward-headers-strategy: framework` | `server.request.header.forwarded.strategy: framework` (the old property is deprecated since 4.2, removal planned for 4.4). **`X-Forwarded-Prefix` is ignored unless `server.request.header.forwarded.use-prefix: true`**. Without it, `Location` headers lose the `/api` prefix |
| springdoc-openapi | 2.x | 3.x (3.2.1 here, built against Boot 4.2.0) |
| Testcontainers | 1.x: `org.testcontainers:postgresql`, generic `PostgreSQLContainer<?>` in `org.testcontainers.containers` | 2.x: `testcontainers-postgresql`, `testcontainers-junit-jupiter`; `org.testcontainers.postgresql.PostgreSQLContainer` (no type parameter) |
| Spring Data | `org.springframework.data.mapping.PropertyReferenceException` | `org.springframework.data.core.PropertyReferenceException`; `Specification.unrestricted()` as the "no filter" starting point |
| Underlying stack | Spring Framework 6, Hibernate 6, JUnit 5 | Spring Framework 7.1, Hibernate 7.4, JUnit Jupiter 6.1 (same `org.junit.jupiter.api` imports) |

Unchanged from 3.x: `jakarta.*` imports, `@RestController`, `@RestControllerAdvice` + `ProblemDetail`,
`RestClient`, `@ConfigurationProperties` records, `application.yml`, Actuator.

## Troubleshooting

- **Port 80 already in use**: set `NGINX_PORT=8080` in `.env` and open http://localhost:8080.
- **Changed a DB password in `.env` and the service can't log in**: Postgres only reads
  `POSTGRES_*` the first time it creates its volume. Run `docker compose down -v` (deletes the data).
- **`/bin/sh^M: not found` when building**: `mvnw` got Windows line endings. `.gitattributes`
  prevents this for fresh clones; fix an existing checkout with `git add --renormalize .`.
- **`mvn verify` fails in product-service with a Docker error**: the repository test needs Docker
  Desktop running (Testcontainers).
