package com.example.projectt.util;

import com.example.projectt.model.Product;

/** Builds a text price tag (used on the product page and the console version). */
public final class PriceTagPrinter {

    private PriceTagPrinter() {
    }

    public static String makeTag(Product p) {
        String line = "------------------------------";
        String price;
        if (p.getDiscountPercent() > 0) {
            price = "SALE: $" + p.getDiscountedPrice() + " (was $" + p.getPrice() + ")";
        } else {
            price = "Price: $" + p.getPrice();
        }
        return line + "\n" + p.getBrand() + " " + p.getName() + "\n" + p.getKeySpecs() + "\n" + price + "\n" + line;
    }
}
