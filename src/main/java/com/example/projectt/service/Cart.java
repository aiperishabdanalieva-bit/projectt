package com.example.projectt.service;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Shopping cart of one browser session: product ID -> quantity. */
@Component
@SessionScope
public class Cart implements Serializable {

    private final Map<String, Integer> items = new LinkedHashMap<>();

    public void add(String productId, int quantity) {
        items.merge(productId.toUpperCase(), quantity, Integer::sum);
    }

    public void set(String productId, int quantity) {
        if (quantity <= 0) {
            remove(productId);
        } else {
            items.put(productId.toUpperCase(), quantity);
        }
    }

    public int getQuantity(String productId) {
        return items.getOrDefault(productId.toUpperCase(), 0);
    }

    public void remove(String productId) {
        items.remove(productId.toUpperCase());
    }

    public void clear() {
        items.clear();
    }

    public Map<String, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }

    public int getTotalQuantity() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
