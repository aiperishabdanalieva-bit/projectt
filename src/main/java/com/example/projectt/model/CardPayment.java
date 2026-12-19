package com.example.projectt.model;

import java.time.YearMonth;

/**
 * Card data entered at checkout. Only the masked number and the holder are stored in the database.
 */
public class CardPayment {
    private String cardNumber;
    private String cardHolder;
    private String expiryDate;
    private double amount;
    private boolean paid;

    public CardPayment(String cardNumber, String cardHolder, String expiryDate, double amount) {
        setCardNumber(cardNumber);
        setCardHolder(cardHolder);
        setExpiryDate(expiryDate);
        setAmount(amount);
        this.paid = true;
    }

    public String getMaskedCardNumber() {
        String clean = cardNumber.replaceAll("\\s+", "");
        if (clean.length() >= 4) {
            return "**** **** **** " + clean.substring(clean.length() - 4);
        }
        return "****";
    }

    public String getCardHolder() { return cardHolder; }
    public String getExpiryDate() { return expiryDate; }
    public double getAmount() { return amount; }
    public boolean isPaid() { return paid; }

    public boolean isExpired(YearMonth now) {
        int month = Integer.parseInt(expiryDate.substring(0, 2));
        int year = 2000 + Integer.parseInt(expiryDate.substring(3));
        return YearMonth.of(year, month).isBefore(now);
    }

    public void setCardNumber(String cardNumber) {
        if (cardNumber == null || !cardNumber.replaceAll("\\s+", "").matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be 16 digits");
        }
        this.cardNumber = cardNumber.replaceAll("\\s+", "");
    }

    public void setCardHolder(String cardHolder) {
        if (cardHolder == null || cardHolder.trim().isEmpty()) {
            throw new IllegalArgumentException("Cardholder name cannot be empty");
        }
        this.cardHolder = cardHolder.trim().toUpperCase();
    }

    public void setExpiryDate(String expiryDate) {
        if (expiryDate == null || !expiryDate.trim().matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new IllegalArgumentException("Expiry date must be in MM/YY format");
        }
        this.expiryDate = expiryDate.trim();
    }

    public void setAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "Card " + getMaskedCardNumber() + " (" + cardHolder + "), $" + amount;
    }
}
