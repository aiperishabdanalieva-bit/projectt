package com.example.projectt.model;

import java.time.LocalDate;

public class Smartphone extends Product {
    private int storageGb;
    private String color;

    public Smartphone() {
        super("SKU-0", "Unnamed phone", 0, LocalDate.now(), ProductStatus.ACCEPTANCE, "Unknown", 0, 12);
        this.storageGb = 64;
        this.color = "Black";
    }

    public Smartphone(String id, String name, double price, LocalDate releaseDate,
                      ProductStatus status, String brand, int quantity, int storageGb, String color) {
        super(id, name, price, releaseDate, status, brand, quantity, 12);
        setStorageGb(storageGb);
        setColor(color);
    }

    public int getStorageGb() { return storageGb; }
    public String getColor() { return color; }

    public void setStorageGb(int storageGb) {
        if (storageGb <= 0) {
            throw new IllegalArgumentException("Storage must be positive");
        }
        this.storageGb = storageGb;
    }

    public void setColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            throw new IllegalArgumentException("Color cannot be empty");
        }
        this.color = color.trim();
    }

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.SMARTPHONE;
    }

    @Override
    public double calculateTotalCost() {
        return getDiscountedPrice();
    }

    @Override
    public String getKeySpecs() {
        return storageGb + " GB, " + color;
    }

    @Override
    public double getMaxDiscount() {
        return 10.0;
    }

    @Override
    public double calculateShippingCost() {
        return 5.0;
    }

    @Override
    public boolean isExpressDeliveryAvailable() {
        return true;
    }

    @Override
    public String getShippingDetails() {
        return "Compact parcel delivery";
    }

    public String getPriceSegment() {
        if (getPrice() < 300) return "Budget";
        if (getPrice() < 800) return "Mid-range";
        return "Flagship";
    }

    public double getPriceWithCase() {
        return round(getDiscountedPrice() + 25);
    }
}
