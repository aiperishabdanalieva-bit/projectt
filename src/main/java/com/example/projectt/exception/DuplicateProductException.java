package com.example.projectt.exception;

public class DuplicateProductException extends StoreException {
    public DuplicateProductException(String id) {
        super("A product with ID " + id + " already exists");
    }
}
