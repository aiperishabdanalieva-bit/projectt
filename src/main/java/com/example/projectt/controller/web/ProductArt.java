package com.example.projectt.controller.web;

import com.example.projectt.model.Product;
import com.example.projectt.model.Smartphone;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Helper used by the templates (as ${@productArt...}) to colour the drawn product pictures
 * when a product has no image URL.
 */
@Component("productArt")
public class ProductArt {

    private static final Map<String, String> COLORS = Map.ofEntries(
            Map.entry("black", "#2b2d33"), Map.entry("blue", "#3867d6"), Map.entry("green", "#20bf6b"),
            Map.entry("gray", "#8a94a6"), Map.entry("grey", "#8a94a6"), Map.entry("violet", "#8854d0"),
            Map.entry("purple", "#8854d0"), Map.entry("white", "#d9dde4"), Map.entry("red", "#eb3b5a"),
            Map.entry("gold", "#d4a72c"), Map.entry("silver", "#b8c0cc"), Map.entry("pink", "#f78fb3"));

    private static final String[] PALETTE = {"#3867d6", "#0fb9b1", "#8854d0", "#fa8231", "#20bf6b", "#eb3b5a", "#4b6584"};

    public String color(Product p) {
        if (p instanceof Smartphone s) {
            String c = COLORS.get(s.getColor().toLowerCase());
            if (c != null) {
                return c;
            }
        }
        return PALETTE[Math.abs(p.getBrand().hashCode()) % PALETTE.length];
    }
}
