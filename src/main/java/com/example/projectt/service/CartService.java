package com.example.projectt.service;

import com.example.projectt.dto.CartLine;
import com.example.projectt.dto.CartView;
import com.example.projectt.exception.InsufficientStockException;
import com.example.projectt.exception.NotFoundException;
import com.example.projectt.model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CartService {

    private final ProductService productService;

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    public void add(Cart cart, String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        Product p = productService.getById(productId);
        if (!p.isAvailable()) {
            throw new InsufficientStockException(p.getName() + " is not available for sale right now");
        }
        int total = cart.getQuantity(p.getId()) + quantity;
        if (total > p.getQuantity()) {
            throw new InsufficientStockException(p.getName(), total, p.getQuantity());
        }
        cart.add(p.getId(), quantity);
    }

    public void update(Cart cart, String productId, int quantity) {
        if (quantity > 0) {
            Product p = productService.getById(productId);
            if (quantity > p.getQuantity()) {
                throw new InsufficientStockException(p.getName(), quantity, p.getQuantity());
            }
        }
        cart.set(productId, quantity);
    }

    /** Builds the cart with fresh product data; products deleted meanwhile are dropped from the cart. */
    public CartView view(Cart cart) {
        List<CartLine> lines = new ArrayList<>();
        for (Map.Entry<String, Integer> e : Map.copyOf(cart.getItems()).entrySet()) {
            try {
                lines.add(new CartLine(productService.getById(e.getKey()), e.getValue()));
            } catch (NotFoundException ex) {
                cart.remove(e.getKey());
            }
        }
        lines.sort((a, b) -> a.product().getId().compareTo(b.product().getId()));
        return new CartView(lines);
    }
}
