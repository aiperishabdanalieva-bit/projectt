package com.example.projectt.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Base class of every item sold in the store.
 * Encapsulation: all fields are private and every setter validates its value.
 * Polymorphism: subclasses define their own specs, discount limit and shipping cost.
 */
public abstract class Product implements Comparable<Product>, Discountable, Deliverable {
    private String id;
    private String name;
    private double price;
    private LocalDate releaseDate;
    private ProductStatus status;
    private String brand;
    private int quantity;
    private double discountPercent;
    private Warranty warranty;
    private String description;
    private String imageUrl;
    private LocalDateTime createdAt;

    public Product() {
        this("SKU-0", "Unnamed", 0, LocalDate.now(), ProductStatus.ACCEPTANCE, "Unknown", 0, 12);
    }

    public Product(String id, String name, double price, LocalDate releaseDate,
                   ProductStatus status, String brand, int quantity, int warrantyMonths) {
        setId(id);
        setName(name);
        setPrice(price);
        setReleaseDate(releaseDate);
        setStatus(status);
        setBrand(brand);
        setQuantity(quantity);
        this.warranty = new Warranty(warrantyMonths);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public ProductStatus getStatus() { return status; }
    public String getBrand() { return brand; }
    public int getQuantity() { return quantity; }
    public double getDiscountPercent() { return discountPercent; }
    public Warranty getWarranty() { return warranty; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public double getDiscountedPrice() {
        return round(price * (1 - discountPercent / 100));
    }

    public boolean isAvailable() {
        return status == ProductStatus.IN_STOCK && quantity > 0;
    }

    public String getFullName() {
        return brand + " " + name;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty");
        }
        this.id = id.trim().toUpperCase();
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        if (releaseDate == null) {
            throw new IllegalArgumentException("Release date cannot be empty");
        }
        this.releaseDate = releaseDate;
    }

    public void setStatus(ProductStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be empty");
        }
        this.status = status;
    }

    public void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be empty");
        }
        this.brand = brand.trim();
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
    }

    public void setDescription(String description) {
        this.description = (description == null || description.isBlank()) ? null : description.trim();
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = (imageUrl == null || imageUrl.isBlank()) ? null : imageUrl.trim();
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public void applyDiscount(double percent) {
        if (percent < 0 || percent > getMaxDiscount()) {
            throw new IllegalArgumentException("Discount for " + getClass().getSimpleName()
                    + " must be between 0 and " + getMaxDiscount() + "%");
        }
        this.discountPercent = percent;
    }

    public abstract ProductCategory getCategory();
    public abstract double calculateTotalCost();
    public abstract String getKeySpecs();

    public static String tableHeader() {
        return "Type | ID | Name | Brand | Price | Total | Qty | Status | Specs";
    }

    public String toRow() {
        return getClass().getSimpleName() + " | " + id + " | " + name + " | " + brand + " | "
                + price + " | " + calculateTotalCost() + " | " + quantity + " | " + status + " | " + getKeySpecs();
    }

    protected static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product other = (Product) o;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public int compareTo(Product other) {
        return id.compareTo(other.id);
    }

    @Override
    public String toString() {
        return id + " " + name;
    }
}
