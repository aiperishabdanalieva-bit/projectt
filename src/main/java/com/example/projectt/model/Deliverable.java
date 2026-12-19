package com.example.projectt.model;

public interface Deliverable {
    double calculateShippingCost();
    boolean isExpressDeliveryAvailable();
    String getShippingDetails();
}
