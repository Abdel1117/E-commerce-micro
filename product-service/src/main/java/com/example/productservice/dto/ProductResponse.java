package com.example.productservice.dto;

import com.example.productservice.entity.Product;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * What the API returns. Entities are never serialized directly: that would leak DB details,
 * trigger lazy loading during JSON rendering, and tie the API contract to the table layout.
 * (Same idea as FastAPI's {@code response_model}.)
 */
public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        Long categoryId,
        String categoryName,
        Instant createdAt,
        Long version
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getCreatedAt(),
                product.getVersion());
    }
}
