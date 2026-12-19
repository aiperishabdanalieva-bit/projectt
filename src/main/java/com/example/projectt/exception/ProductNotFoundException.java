package com.example.projectt.exception;

public class ProductNotFoundException extends NotFoundException {
    public ProductNotFoundException(String id) {
        super("Product not found: " + id);
    }
}
