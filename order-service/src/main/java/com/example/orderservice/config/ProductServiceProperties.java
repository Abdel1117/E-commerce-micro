package com.example.orderservice.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Typed, validated settings bound from application.yml ({@code clients.product-service.*}).
 * This is the pydantic-settings {@code BaseSettings} equivalent. The base URL comes from the
 * PRODUCT_SERVICE_URL env var (see application.yml); the app refuses to start if it's blank.
 */
@Validated
@ConfigurationProperties(prefix = "clients.product-service")
public record ProductServiceProperties(
        @NotBlank String baseUrl,
        @NotNull @DefaultValue("2s") Duration connectTimeout,
        @NotNull @DefaultValue("5s") Duration readTimeout
) {
}
