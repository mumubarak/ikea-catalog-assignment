package com.ikea.range.catalog.common.exception;

import java.util.UUID;

// Requested resource doesn't exist -> 404
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException product(UUID id) {
        return new ResourceNotFoundException("Product not found: " + id);
    }
}
