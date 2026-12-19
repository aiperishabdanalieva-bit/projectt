package com.example.projectt.model;

public enum OrderStatus {
    PAID_WAITING_APPROVAL, // Paid by card, waiting for manager/seller approval
    COMPLETED,             // Manager approved, goods handed over/shipped
    REJECTED,              // Manager rejected, card payment refunded, goods restored
    CANCELLED              // Customer cancelled order before approval
}
