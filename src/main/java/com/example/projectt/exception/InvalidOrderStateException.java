package com.example.projectt.exception;

public class InvalidOrderStateException extends StoreException {
    public InvalidOrderStateException(String message) {
        super(message);
    }
}
