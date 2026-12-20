package com.example.projectt.model;

/**
 * Regions of Kyrgyzstan for home delivery.
 * The shipping cost of the products is multiplied by the region's coefficient:
 * Bishkek is the base price, far regions cost more.
 */
public enum DeliveryRegion {
    BISHKEK("Bishkek", 1.0),
    CHUI("Chui region", 1.2),
    ISSYK_KUL("Issyk-Kul region", 1.5),
    TALAS("Talas region", 1.6),
    NARYN("Naryn region", 1.7),
    OSH_CITY("Osh (city)", 1.6),
    OSH("Osh region", 1.8),
    JALAL_ABAD("Jalal-Abad region", 1.8),
    BATKEN("Batken region", 2.0);

    private final String label;
    private final double coefficient;

    DeliveryRegion(String label, double coefficient) {
        this.label = label;
        this.coefficient = coefficient;
    }

    public String getLabel() {
        return label;
    }

    public double getCoefficient() {
        return coefficient;
    }
}
