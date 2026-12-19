package com.example.projectt.exception;

/** Base class for all business errors of the store. */
public class StoreException extends RuntimeException {
    public StoreException(String message) {
        super(message);
    }
}
