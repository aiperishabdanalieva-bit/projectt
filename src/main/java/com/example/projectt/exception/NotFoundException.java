package com.example.projectt.exception;

/** Something requested by ID does not exist. Mapped to HTTP 404. */
public class NotFoundException extends StoreException {
    public NotFoundException(String message) {
        super(message);
    }
}
