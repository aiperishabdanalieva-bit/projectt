package com.example.projectt.dto;

import com.example.projectt.model.ProductCategory;

/** Catalog search parameters. Every field is optional (null = no filter). */
public record ProductFilter(ProductCategory category, String brand, String query,
                            Double minPrice, Double maxPrice, boolean inStockOnly, String sort,
                            boolean dealsOnly) {

    /** Filter without the "deals only" flag. */
    public ProductFilter(ProductCategory category, String brand, String query,
                         Double minPrice, Double maxPrice, boolean inStockOnly, String sort) {
        this(category, brand, query, minPrice, maxPrice, inStockOnly, sort, false);
    }

    public static ProductFilter all() {
        return new ProductFilter(null, null, null, null, null, false, null);
    }
}
