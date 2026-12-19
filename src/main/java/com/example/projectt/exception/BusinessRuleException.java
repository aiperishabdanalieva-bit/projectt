package com.example.projectt.exception;

/** A request is well-formed but breaks a rule of the store (e.g. deleting a product that was already sold). */
public class BusinessRuleException extends StoreException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
