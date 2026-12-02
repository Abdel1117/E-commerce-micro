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
