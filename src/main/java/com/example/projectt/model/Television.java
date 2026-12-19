package com.example.projectt.model;

import java.time.LocalDate;

public class Television extends Product {
    private int diagonalInch;
    private String panelType;

    public Television() {
        super("SKU-0", "Unnamed TV", 0, LocalDate.now(), ProductStatus.ACCEPTANCE, "Unknown", 0, 24);
        this.diagonalInch = 32;
        this.panelType = "LED";
    }

    public Television(String id, String name, double price, LocalDate releaseDate,
                      ProductStatus status, String brand, int quantity, int diagonalInch, String panelType) {
        super(id, name, price, releaseDate, status, brand, quantity, 24);
        setDiagonalInch(diagonalInch);
        setPanelType(panelType);
    }

    public int getDiagonalInch() { return diagonalInch; }
    public String getPanelType() { return panelType; }

    public void setDiagonalInch(int diagonalInch) {
        if (diagonalInch < 19 || diagonalInch > 120) {
            throw new IllegalArgumentException("Diagonal must be between 19 and 120 inches");
        }
        this.diagonalInch = diagonalInch;
    }

    public void setPanelType(String panelType) {
        if (panelType == null) {
            throw new IllegalArgumentException("Panel type cannot be empty");
        }
        String p = panelType.trim().toUpperCase();
        if (!p.equals("LED") && !p.equals("OLED") && !p.equals("QLED")) {
            throw new IllegalArgumentException("Panel type must be LED, OLED or QLED");
        }
        this.panelType = p;
    }

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.TELEVISION;
    }

    /** A TV price always includes the freight delivery to the customer. */
    @Override
    public double calculateTotalCost() {
        return round(getDiscountedPrice() + calculateShippingCost());
    }

    @Override
    public String getKeySpecs() {
        return diagonalInch + "\", " + panelType;
    }

    @Override
    public double getMaxDiscount() {
        return 25.0;
    }

    @Override
    public double calculateShippingCost() {
        if (diagonalInch <= 43) return 15.0;
        if (diagonalInch <= 55) return 25.0;
        return 40.0;
    }

    @Override
    public boolean isExpressDeliveryAvailable() {
        return false;
    }

    @Override
    public String getShippingDetails() {
        return "Freight heavy cargo delivery (" + diagonalInch + "\")";
    }

    public double getWallMountCost() {
        return diagonalInch <= 55 ? 30 : 50;
    }
}
