package com.example.productservice.exception;

/**
 * The categoryId in a product request does not exist. Mapped to 400 (not 404): the URL is fine,
 * it is the request body that is wrong.
 */
public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(Long id) {
        super("Category " + id + " does not exist");
    }
}
