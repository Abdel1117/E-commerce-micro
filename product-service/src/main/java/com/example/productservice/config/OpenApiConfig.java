package com.example.productservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * {@code @Configuration} classes declare beans by hand with {@code @Bean} methods: use them for
 * objects you can't annotate yourself (third-party classes like this OpenAPI model).
 * springdoc picks this bean up and uses it as the header of the generated spec
 * (FastAPI equivalent: {@code FastAPI(title=..., version=...)}).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI productServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Product Service API")
                .version("v1")
                .description("Product catalog: products and categories."));
    }
}
