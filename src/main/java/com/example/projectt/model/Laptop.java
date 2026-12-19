package com.example.projectt.model;

import java.time.LocalDate;

public class Laptop extends Product {
    private int ramGb;
    private boolean hasGpu;

    public Laptop() {
        super("SKU-0", "Unnamed laptop", 0, LocalDate.now(), ProductStatus.ACCEPTANCE, "Unknown", 0, 24);
        this.ramGb = 8;
        this.hasGpu = false;
    }

    public Laptop(String id, String name, double price, LocalDate releaseDate,
                  ProductStatus status, String brand, int quantity, int ramGb, boolean hasGpu) {
        super(id, name, price, releaseDate, status, brand, quantity, 24);
        setRamGb(ramGb);
        this.hasGpu = hasGpu;
    }

    public int getRamGb() { return ramGb; }
    public boolean hasGpu() { return hasGpu; }

    public void setRamGb(int ramGb) {
        if (ramGb <= 0) {
            throw new IllegalArgumentException("RAM must be positive");
        }
        this.ramGb = ramGb;
    }

    public void setHasGpu(boolean hasGpu) {
        this.hasGpu = hasGpu;
    }

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.LAPTOP;
    }

    @Override
    public double calculateTotalCost() {
        return getDiscountedPrice();
    }

    @Override
    public String getKeySpecs() {
        return ramGb + " GB RAM" + (hasGpu ? ", dedicated GPU" : "");
    }

    @Override
    public double getMaxDiscount() {
        return 15.0;
    }

    @Override
    public double calculateShippingCost() {
        return 10.0;
    }

    @Override
    public boolean isExpressDeliveryAvailable() {
        return true;
    }

    @Override
    public String getShippingDetails() {
        return "Standard box delivery (fragile package)";
    }

    public boolean isGamingLaptop() {
        return hasGpu && ramGb >= 16;
    }

    public double getPriceWithSoftwareSetup() {
        return round(getDiscountedPrice() + 40);
    }
}
