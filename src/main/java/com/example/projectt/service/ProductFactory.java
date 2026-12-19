package com.example.projectt.service;

import com.example.projectt.dto.ProductForm;
import com.example.projectt.model.Laptop;
import com.example.projectt.model.Product;
import com.example.projectt.model.ProductCategory;
import com.example.projectt.model.Smartphone;
import com.example.projectt.model.Television;
import org.springframework.stereotype.Component;

/**
 * Factory Method pattern: builds the right Product subclass from form data,
 * so controllers never call "new Smartphone(...)" themselves.
 */
@Component
public class ProductFactory {

    public Product create(ProductForm f) {
        ProductCategory category = required(f.getCategory(), "Category");
        Product p = switch (category) {
            case SMARTPHONE -> new Smartphone(f.getId(), f.getName(), required(f.getPrice(), "Price"),
                    required(f.getReleaseDate(), "Release date"), f.getStatus(), f.getBrand(),
                    required(f.getQuantity(), "Quantity"),
                    required(f.getStorageGb(), "Storage"), f.getColor());
            case LAPTOP -> new Laptop(f.getId(), f.getName(), required(f.getPrice(), "Price"),
                    required(f.getReleaseDate(), "Release date"), f.getStatus(), f.getBrand(),
                    required(f.getQuantity(), "Quantity"),
                    required(f.getRamGb(), "RAM"), f.isHasGpu());
            case TELEVISION -> new Television(f.getId(), f.getName(), required(f.getPrice(), "Price"),
                    required(f.getReleaseDate(), "Release date"), f.getStatus(), f.getBrand(),
                    required(f.getQuantity(), "Quantity"),
                    required(f.getDiagonalInch(), "Diagonal"), f.getPanelType());
        };
        p.applyDiscount(f.getDiscountPercent() == null ? 0 : f.getDiscountPercent());
        p.setDescription(f.getDescription());
        p.setImageUrl(f.getImageUrl());
        return p;
    }

    /** Copies form values into an existing product. The ID and the category never change. */
    public void update(Product p, ProductForm f) {
        p.setName(f.getName());
        p.setBrand(f.getBrand());
        p.setPrice(required(f.getPrice(), "Price"));
        p.setReleaseDate(required(f.getReleaseDate(), "Release date"));
        p.setStatus(f.getStatus());
        p.setQuantity(required(f.getQuantity(), "Quantity"));
        p.applyDiscount(f.getDiscountPercent() == null ? 0 : f.getDiscountPercent());
        p.setDescription(f.getDescription());
        p.setImageUrl(f.getImageUrl());
        if (p instanceof Smartphone s) {
            s.setStorageGb(required(f.getStorageGb(), "Storage"));
            s.setColor(f.getColor());
        } else if (p instanceof Laptop l) {
            l.setRamGb(required(f.getRamGb(), "RAM"));
            l.setHasGpu(f.isHasGpu());
        } else if (p instanceof Television t) {
            t.setDiagonalInch(required(f.getDiagonalInch(), "Diagonal"));
            t.setPanelType(f.getPanelType());
        }
    }

    private static <T> T required(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }
}
