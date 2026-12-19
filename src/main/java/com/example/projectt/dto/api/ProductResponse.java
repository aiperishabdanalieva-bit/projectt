package com.example.projectt.dto.api;

import com.example.projectt.model.Laptop;
import com.example.projectt.model.Product;
import com.example.projectt.model.Smartphone;
import com.example.projectt.model.Television;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public record ProductResponse(String id, String category, String name, String brand, double price,
                              double discountPercent, double finalPrice, String status, int quantity,
                              LocalDate releaseDate, String specs, int warrantyMonths, double maxDiscount,
                              double shippingCost, String description, String imageUrl,
                              Map<String, Object> attributes) {

    public static ProductResponse from(Product p) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        if (p instanceof Smartphone s) {
            attrs.put("storageGb", s.getStorageGb());
            attrs.put("color", s.getColor());
            attrs.put("priceSegment", s.getPriceSegment());
        } else if (p instanceof Laptop l) {
            attrs.put("ramGb", l.getRamGb());
            attrs.put("hasGpu", l.hasGpu());
            attrs.put("gamingLaptop", l.isGamingLaptop());
        } else if (p instanceof Television t) {
            attrs.put("diagonalInch", t.getDiagonalInch());
            attrs.put("panelType", t.getPanelType());
            attrs.put("wallMountCost", t.getWallMountCost());
        }
        return new ProductResponse(p.getId(), p.getCategory().name(), p.getName(), p.getBrand(), p.getPrice(),
                p.getDiscountPercent(), p.calculateTotalCost(), p.getStatus().name(), p.getQuantity(),
                p.getReleaseDate(), p.getKeySpecs(), p.getWarranty().getMonths(), p.getMaxDiscount(),
                p.calculateShippingCost(), p.getDescription(), p.getImageUrl(), attrs);
    }
}
