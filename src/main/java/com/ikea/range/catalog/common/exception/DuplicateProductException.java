package com.ikea.range.catalog.common.exception;

// Product name already exists -> 409
public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException(String name) {
        super("A product with name '" + name + "' already exists");
    }
}
