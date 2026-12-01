package com.example.productservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point.
 *
 * <p>{@code @SpringBootApplication} turns on two things:
 * <ul>
 *   <li><b>Component scanning</b>: finds every {@code @RestController}, {@code @Service},
 *       {@code @Repository}, {@code @Configuration} in this package and below, and registers it
 *       as a "bean" (an object Spring creates and injects for you).</li>
 *   <li><b>Auto-configuration</b>: looks at the classpath and builds the DataSource, Jackson
 *       mapper, Tomcat server, Flyway runner and so on with sensible defaults.</li>
 * </ul>
 * FastAPI analogy: {@code app = FastAPI()} plus {@code uvicorn.run(app)}, with routers
 * discovered automatically instead of registered via {@code app.include_router(...)}.
 */
@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
