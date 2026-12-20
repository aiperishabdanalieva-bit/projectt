package com.example.projectt.controller.web;

import com.example.projectt.config.SessionKeys;
import com.example.projectt.exception.NotFoundException;
import com.example.projectt.model.Customer;
import com.example.projectt.model.ProductCategory;
import com.example.projectt.service.Cart;
import com.example.projectt.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Data that every page needs: header cart badge, logged-in customer, category menu. */
@ControllerAdvice(basePackages = {"com.example.projectt.controller.web", "com.example.projectt.controller.admin"})
public class GlobalModelAdvice {

    private final Cart cart;
    private final CustomerService customerService;

    public GlobalModelAdvice(Cart cart, CustomerService customerService) {
        this.cart = cart;
        this.customerService = customerService;
    }

    @ModelAttribute("cartCount")
    public int cartCount() {
        return cart.getTotalQuantity();
    }

    @ModelAttribute("categories")
    public ProductCategory[] categories() {
        return ProductCategory.values();
    }

    /** Path + query of the current page, so "add to cart" can bring the customer back here. */
    @ModelAttribute("currentUrl")
    public String currentUrl(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return request.getQueryString() == null ? path : path + "?" + request.getQueryString();
    }

    /** True when the manager is signed in: only then the header shows the "Admin panel" link. */
    @ModelAttribute("isAdmin")
    public boolean isAdmin(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute(SessionKeys.ADMIN));
    }

    @ModelAttribute("currentCustomer")
    public Customer currentCustomer(HttpSession session) {
        Object id = session.getAttribute(SessionKeys.CUSTOMER_ID);
        if (id == null) {
            return null;
        }
        try {
            return customerService.getById((Long) id);
        } catch (NotFoundException e) {
            session.removeAttribute(SessionKeys.CUSTOMER_ID);
            return null;
        }
    }
}
