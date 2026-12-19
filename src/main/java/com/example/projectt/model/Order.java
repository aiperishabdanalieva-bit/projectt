package com.example.projectt.model;

import com.example.projectt.exception.InvalidOrderStateException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Order {
    private Long id;
    private final Customer customer;
    private final List<OrderItem> items;
    private final DeliveryOption deliveryOption;
    private final String deliveryAddress;
    private final double shippingFee;
    private final String cardMasked;
    private final String cardHolder;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public Order(Long id, Customer customer, List<OrderItem> items, DeliveryOption deliveryOption,
                 String deliveryAddress, double shippingFee, String cardMasked, String cardHolder,
                 OrderStatus status, LocalDateTime createdAt) {
        if (customer == null) {
            throw new IllegalArgumentException("Order must have a customer");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one product");
        }
        if (cardMasked == null || cardMasked.isBlank()) {
            throw new IllegalArgumentException("Order must have a valid card payment");
        }
        this.id = id;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.deliveryOption = deliveryOption != null ? deliveryOption : DeliveryOption.PICKUP;
        this.deliveryAddress = deliveryAddress != null ? deliveryAddress.trim() : "";
        this.shippingFee = shippingFee;
        this.cardMasked = cardMasked;
        this.cardHolder = cardHolder;
        this.status = status != null ? status : OrderStatus.PAID_WAITING_APPROVAL;
        this.createdAt = createdAt;
    }

    /** Creates a new paid order that waits for the manager's approval. */
    public static Order place(Customer customer, List<OrderItem> items, DeliveryOption deliveryOption,
                              String deliveryAddress, double shippingFee, CardPayment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Order must have a valid card payment");
        }
        return new Order(null, customer, items, deliveryOption, deliveryAddress, shippingFee,
                payment.getMaskedCardNumber(), payment.getCardHolder(),
                OrderStatus.PAID_WAITING_APPROVAL, LocalDateTime.now());
    }

    public Long getId() { return id; }
    public String getCode() { return id == null ? "ORD-?" : "ORD-" + id; }
    public Customer getCustomer() { return customer; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public DeliveryOption getDeliveryOption() { return deliveryOption; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public double getShippingFee() { return shippingFee; }
    public String getCardMasked() { return cardMasked; }
    public String getCardHolder() { return cardHolder; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isWaitingApproval() {
        return status == OrderStatus.PAID_WAITING_APPROVAL;
    }

    public void approve() {
        requireWaiting("approved");
        status = OrderStatus.COMPLETED;
    }

    public void reject() {
        requireWaiting("rejected");
        status = OrderStatus.REJECTED;
    }

    public void cancel() {
        requireWaiting("cancelled");
        status = OrderStatus.CANCELLED;
    }

    private void requireWaiting(String action) {
        if (!isWaitingApproval()) {
            throw new InvalidOrderStateException("Order " + getCode() + " is " + status
                    + " and cannot be " + action + " (only PAID_WAITING_APPROVAL orders can)");
        }
    }

    public int getItemCount() {
        int count = 0;
        for (OrderItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    public double getProductsTotal() {
        double sum = 0;
        for (OrderItem item : items) {
            sum += item.getLineTotal();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    public double getGrandTotal() {
        return Math.round((getProductsTotal() + shippingFee) * 100.0) / 100.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order)) return false;
        Order other = (Order) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return getCode() + " | " + customer.getName() + " | " + status + " | $" + getGrandTotal();
    }
}
