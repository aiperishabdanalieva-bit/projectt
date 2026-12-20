package com.example.projectt.exception;

/**
 * Wrong login or password. The message never says which of the two was wrong,
 * so nobody can find out which phone numbers are registered.
 */
public class InvalidCredentialsException extends StoreException {
    public InvalidCredentialsException() {
        super("Wrong login or password");
    }
}
