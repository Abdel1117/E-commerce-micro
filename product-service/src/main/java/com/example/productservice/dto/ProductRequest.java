package com.example.productservice.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Request body for POST and PUT /products. This is the Pydantic model equivalent:
 * a Java {@code record} is an immutable data class (constructor, accessors, equals/hashCode
 * generated), and the constraint annotations are checked when the controller parameter is
 * marked {@code @Valid}. A failing constraint becomes a 400 response, see GlobalExceptionHandler.
 */
public record ProductRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 2000) String description,
        // Digits(8, 2) mirrors the NUMERIC(10,2) column: 8 digits before the point, 2 after.
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotNull @PositiveOrZero Integer stock,
        @NotNull Long categoryId
) {
}
