package com.example.projectt.exception;

public class CustomerNotFoundException extends NotFoundException {
    public CustomerNotFoundException(String idOrPhone) {
        super("Customer not found: " + idOrPhone);
    }
}
