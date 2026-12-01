# Roadmap

The MVP is deliberately small: two services, synchronous REST, nginx at the edge.
Each step below adds one new concept. Do them roughly in this order.

## V2: Users and authentication
- **user-service** (Spring Boot + its own `user-db`): registration, login, profile.
- **JWT auth**: user-service issues tokens; the other services validate them as OAuth2
  resource servers (`spring-boot-starter-security-oauth2-resource-server`).
- Orders get a `customerId` (taken from the token, never from the request body).
- Frontend: login page, attaches `Authorization: Bearer ...` to API calls.

## V3: API Gateway
- Replace nginx's `/api` routing with **Spring Cloud Gateway** (one place for routing, auth
  checks, rate limiting, CORS, request logging). nginx then only serves the static frontend.
- Optional: service discovery (Eureka or Consul) instead of hard-coded hostnames.
- Resilience on the order → product call: retries with backoff, a circuit breaker
  (Resilience4j), and a timeout budget.

## V4: Asynchronous messaging and stock reservation (Saga)
- Add **RabbitMQ**. order-service publishes `OrderCreated`; product-service reserves stock
  (decrementing `stock` under `@Version` optimistic locking) and replies `StockReserved` or
  `StockRejected`; order-service moves the order to `CONFIRMED` or `CANCELLED`.
  See the `// TODO (V4)` in `OrderService`.
- **Transactional outbox** so a DB write and its event are never out of sync.
- Idempotent consumers (an event delivered twice must not reserve stock twice).

## V5: Payments
- **payment-service** joins the saga: `StockReserved` → charge → `PaymentSucceeded` / `PaymentFailed`
  (compensation: release the stock, cancel the order).
- Use a payment provider's sandbox; never store card data.

## V6: Production readiness
- **Kubernetes** (or a managed container platform): Deployments, Services, ConfigMaps/Secrets,
  liveness/readiness probes (`/actuator/health/liveness`, `/readiness`), HPA.
- Observability: Micrometer metrics → Prometheus/Grafana; distributed tracing
  (Micrometer Tracing + OpenTelemetry) to follow a request across services; structured JSON logs.
- CI pipeline: `./mvnw verify` + `npm run build` + image build/push on every push.
- Contract tests between order-service and product-service (e.g. Spring Cloud Contract or Pact).
- Secrets from a vault instead of `.env`; HTTPS at the edge.

## Smaller improvements, any time
- Pagination for `GET /orders`.
- `@RestClientTest` for `ProductClient` (404 → empty, connection refused → 503).
- Optimistic-locking end to end: return an `ETag` from `GET /products/{id}`, require `If-Match` on `PUT`.
- Layered jars / Cloud Native Buildpacks for faster image rebuilds.
- Fetch all products of an order in one call (`GET /products?ids=1,2,3`) instead of one call per line.
