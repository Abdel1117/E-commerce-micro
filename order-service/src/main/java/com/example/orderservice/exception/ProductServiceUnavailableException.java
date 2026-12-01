package com.example.orderservice.exception;

/** product-service is down, slow or failing. Mapped to 503. */
public class ProductServiceUnavailableException extends RuntimeException {

    public ProductServiceUnavailableException(Throwable cause) {
        super("Product service is unavailable. Please try again shortly.", cause);
    }
}
