package com.example.projectt.exception;

public class OrderNotFoundException extends NotFoundException {
    public OrderNotFoundException(Long id) {
        super("Order not found: ORD-" + id);
    }
}
