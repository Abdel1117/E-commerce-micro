package com.example.orderservice.exception;

import lombok.Getter;

/** Mapped to 400. */
@Getter
public class InsufficientStockException extends RuntimeException {

    private final Long productId;
    private final int requested;
    private final int available;

    public InsufficientStockException(Long productId, String productName, int requested, int available) {
        super("Not enough stock for '%s' (product %d): requested %d, available %d"
                .formatted(productName, productId, requested, available));
        this.productId = productId;
        this.requested = requested;
        this.available = available;
    }
}
