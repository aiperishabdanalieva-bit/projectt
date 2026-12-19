package com.example.projectt.exception;

public class InsufficientStockException extends StoreException {
    public InsufficientStockException(String productName, int wanted, int inStock) {
        super("Not enough " + productName + ": wanted " + wanted + ", in stock " + inStock);
    }

    public InsufficientStockException(String message) {
        super(message);
    }
}
