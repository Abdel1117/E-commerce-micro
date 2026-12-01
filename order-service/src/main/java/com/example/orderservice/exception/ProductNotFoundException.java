package com.example.orderservice.exception;

import lombok.Getter;

/** An order line references a product that product-service doesn't know. Mapped to 400. */
@Getter
public class ProductNotFoundException extends RuntimeException {

    private final Long productId;

    public ProductNotFoundException(Long productId) {
        super("Product " + productId + " does not exist");
        this.productId = productId;
    }
}
