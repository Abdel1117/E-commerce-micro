package com.example.productservice.exception;

/** Thrown by the service layer; GlobalExceptionHandler turns it into a 404. */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Product " + id + " not found");
    }
}
