package com.example.projectt.exception;

public class DuplicateCustomerException extends StoreException {
    public DuplicateCustomerException(String phone) {
        super("A customer with phone " + phone + " is already registered. Please log in.");
    }
}
