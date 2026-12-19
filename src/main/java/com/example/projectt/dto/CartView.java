package com.example.projectt.dto;

import java.util.List;

public record CartView(List<CartLine> lines) {

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public int getItemCount() {
        return lines.stream().mapToInt(CartLine::quantity).sum();
    }

    public double getProductsTotal() {
        return round(lines.stream().mapToDouble(CartLine::lineTotal).sum());
    }

    /** Shipping fee if the customer chooses home delivery (sum of every item's shipping cost). */
    public double getHomeDeliveryFee() {
        return round(lines.stream().mapToDouble(CartLine::shippingCost).sum());
    }

    public boolean isAllAvailable() {
        return lines.stream().allMatch(CartLine::isAvailable);
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
