package com.example.projectt.dto;

import com.example.projectt.model.Product;

public record CartLine(Product product, int quantity) {

    public double unitPrice() {
        return product.getDiscountedPrice();
    }

    public double lineTotal() {
        return Math.round(unitPrice() * quantity * 100.0) / 100.0;
    }

    public double shippingCost() {
        return product.calculateShippingCost() * quantity;
    }

    /** false when the product was sold out or its stock became smaller after it was put in the cart. */
    public boolean isAvailable() {
        return product.isAvailable() && product.getQuantity() >= quantity;
    }
}
