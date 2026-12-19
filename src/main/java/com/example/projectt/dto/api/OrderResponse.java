package com.example.projectt.dto.api;

import com.example.projectt.model.Order;
import com.example.projectt.model.OrderItem;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, String code, Long customerId, String customerName, String status,
                            String deliveryOption, String deliveryAddress, List<Item> items,
                            double productsTotal, double shippingFee, double grandTotal,
                            String card, LocalDateTime createdAt) {

    public record Item(String productId, String productName, int quantity, double unitPrice, double lineTotal) {
        static Item from(OrderItem i) {
            return new Item(i.getProduct().getId(), i.getProduct().getFullName(), i.getQuantity(),
                    i.getUnitPrice(), i.getLineTotal());
        }
    }

    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getCode(), o.getCustomer().getId(), o.getCustomer().getName(),
                o.getStatus().name(), o.getDeliveryOption().name(), o.getDeliveryAddress(),
                o.getItems().stream().map(Item::from).toList(),
                o.getProductsTotal(), o.getShippingFee(), o.getGrandTotal(), o.getCardMasked(), o.getCreatedAt());
    }
}
