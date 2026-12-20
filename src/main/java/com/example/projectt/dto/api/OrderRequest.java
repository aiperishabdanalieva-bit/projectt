package com.example.projectt.dto.api;

import com.example.projectt.model.DeliveryOption;
import com.example.projectt.model.DeliveryRegion;

import java.util.Map;

/** items: product ID -> quantity, e.g. {"SKU-1001": 1, "SKU-2001": 2} */
public record OrderRequest(Long customerId, Map<String, Integer> items, DeliveryOption deliveryOption,
                           DeliveryRegion region, String deliveryAddress, String cardNumber, String cardHolder, String expiryDate) {
}
