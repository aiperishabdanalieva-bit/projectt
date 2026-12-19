package com.example.projectt.model;

import java.util.Objects;

/**
 * One line of an order: which product, how many pieces and the price per piece at the moment of purchase.
 * Order 1:N OrderItem N:1 Product gives the N:M relation between orders and products.
 */
public class OrderItem {
    private final Product product;
    private final int quantity;
    private final double unitPrice;

    public OrderItem(Product product, int quantity, double unitPrice) {
        if (product == null) {
            throw new IllegalArgumentException("Order item must have a product");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }

    public double getLineTotal() {
        return Math.round(unitPrice * quantity * 100.0) / 100.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderItem)) return false;
        OrderItem other = (OrderItem) o;
        return quantity == other.quantity && Double.compare(unitPrice, other.unitPrice) == 0
                && product.equals(other.product);
    }

    @Override
    public int hashCode() {
        return Objects.hash(product, quantity, unitPrice);
    }

    @Override
    public String toString() {
        return product.getName() + " x" + quantity + " @ $" + unitPrice;
    }
}
