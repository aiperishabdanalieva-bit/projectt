package com.example.projectt.model;

import java.util.Objects;

public class Warranty {
    private final int months;

    public Warranty(int months) {
        if (months < 0) {
            throw new IllegalArgumentException("Warranty months cannot be negative");
        }
        this.months = months;
    }

    public int getMonths() {
        return months;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Warranty)) return false;
        return months == ((Warranty) o).months;
    }

    @Override
    public int hashCode() {
        return Objects.hash(months);
    }

    @Override
    public String toString() {
        return months + " months";
    }
}
