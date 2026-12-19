package com.example.projectt.model;

/**
 * Product type. Each category has its own table with the type-specific columns
 * (class table inheritance: products + smartphones / laptops / televisions).
 */
public enum ProductCategory {
    SMARTPHONE("Smartphones", "smartphones"),
    LAPTOP("Laptops", "laptops"),
    TELEVISION("Televisions", "televisions");

    private final String title;
    private final String table;

    ProductCategory(String title, String table) {
        this.title = title;
        this.table = table;
    }

    public String getTitle() { return title; }
    public String getTable() { return table; }

    public static ProductCategory fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String v = value.trim();
        for (ProductCategory c : values()) {
            if (c.name().equalsIgnoreCase(v) || c.table.equalsIgnoreCase(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Unknown category: " + value);
    }
}
