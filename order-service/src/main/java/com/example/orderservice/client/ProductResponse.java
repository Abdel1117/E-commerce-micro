package com.example.orderservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * Order-service's OWN view of a product: only the fields it needs.
 *
 * <p>We deliberately don't share a DTO library with product-service. Each service owns its
 * contract, and product-service can add fields without breaking us ({@code ignoreUnknown}).
 * (Jackson 3 kept the annotations in the old {@code com.fasterxml.jackson.annotation} package.)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductResponse(Long id, String name, BigDecimal price, Integer stock) {
}
