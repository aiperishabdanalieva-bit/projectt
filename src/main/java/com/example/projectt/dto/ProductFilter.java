package com.example.projectt.dto;

import com.example.projectt.model.ProductCategory;

/** Catalog search parameters. Every field is optional (null = no filter). */
public record ProductFilter(ProductCategory category, String brand, String query,
                            Double minPrice, Double maxPrice, boolean inStockOnly, String sort) {

    public static ProductFilter all() {
        return new ProductFilter(null, null, null, null, null, false, null);
    }
}
