package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of POST /orders: {"items": [{"productId": 1, "quantity": 2}]}.
 * {@code @Valid} on the element type makes validation recurse into each item
 * (Pydantic does this for nested models automatically; Bean Validation needs to be told).
 */
public record CreateOrderRequest(
        @NotEmpty @Size(max = 50) List<@NotNull @Valid OrderItemRequest> items
) {
}
