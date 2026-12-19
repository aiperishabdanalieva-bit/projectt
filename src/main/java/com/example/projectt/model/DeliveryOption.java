package com.example.projectt.model;

public enum DeliveryOption {
    PICKUP("Pickup from store"),
    HOME_DELIVERY("Home delivery");

    private final String label;

    DeliveryOption(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
