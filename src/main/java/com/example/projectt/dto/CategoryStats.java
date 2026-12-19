package com.example.projectt.dto;

import com.example.projectt.model.ProductCategory;

/** Price statistics of one category: count, min, max and average price. */
public record CategoryStats(ProductCategory category, int count, double minPrice, double maxPrice, double avgPrice) {
}
