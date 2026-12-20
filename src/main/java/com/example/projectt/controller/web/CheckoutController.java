package com.example.projectt.controller.web;

import com.example.projectt.config.SessionKeys;
import com.example.projectt.exception.StoreException;
import com.example.projectt.model.DeliveryOption;
import com.example.projectt.model.DeliveryRegion;
import com.example.projectt.model.Order;
import com.example.projectt.service.Cart;
import com.example.projectt.service.CartService;
import com.example.projectt.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final Cart cart;
    private final CartService cartService;
    private final OrderService orderService;

    public CheckoutController(Cart cart, CartService cartService, OrderService orderService) {
        this.cart = cart;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping
    public String form(Model model) {
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("form", new CheckoutForm());
        return show(model);
    }

    @PostMapping
    public String placeOrder(@ModelAttribute("form") CheckoutForm form, HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute(SessionKeys.CUSTOMER_ID);
        try {
            Order order = orderService.createOrder(customerId, cart.getItems(), form.getDeliveryOption(),
                    form.getRegion(), form.getDeliveryAddress(), form.getCardNumber(), form.getCardHolder(), form.getExpiryDate());
            cart.clear();
            return "redirect:/account/orders/" + order.getId() + "?placed";
        } catch (StoreException | IllegalArgumentException e) {
            form.setCardNumber(null); // never send the card number back to the page
            model.addAttribute("error", e.getMessage());
            return show(model);
        }
    }

    private String show(Model model) {
        model.addAttribute("cart", cartService.view(cart));
        model.addAttribute("deliveryOptions", DeliveryOption.values());
        model.addAttribute("regions", DeliveryRegion.values());
        return "checkout";
    }
}
