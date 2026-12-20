package com.example.projectt.controller.web;

import com.example.projectt.config.SessionKeys;
import com.example.projectt.exception.StoreException;
import com.example.projectt.model.Customer;
import com.example.projectt.service.AdminAccount;
import com.example.projectt.service.CustomerService;
import com.example.projectt.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Customer login / registration and the "My orders" pages. */
@Controller
public class AccountController {

    private final CustomerService customerService;
    private final OrderService orderService;
    private final AdminAccount adminAccount;

    public AccountController(CustomerService customerService, OrderService orderService, AdminAccount adminAccount) {
        this.customerService = customerService;
        this.orderService = orderService;
        this.adminAccount = adminAccount;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String next, Model model) {
        model.addAttribute("next", next);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String login, @RequestParam String password,
                        @RequestParam(required = false) String next,
                        HttpSession session, Model model, RedirectAttributes ra) {
        // one sign-in page for everybody: the manager goes to the admin panel, a customer to the store
        if (adminAccount.matches(login, password)) {
            session.setAttribute(SessionKeys.ADMIN, true);
            return "redirect:/admin";
        }
        try {
            Customer customer = customerService.login(login, password);
            session.setAttribute(SessionKeys.CUSTOMER_ID, customer.getId());
            ra.addFlashAttribute("success", "Welcome back, " + customer.getName() + "!");
            return "redirect:" + (CartController.isLocalPath(next) ? next : "/");
        } catch (StoreException | IllegalArgumentException e) {
            model.addAttribute("loginError", e.getMessage());
            model.addAttribute("login", login);
            model.addAttribute("next", next);
            return "login";
        }
    }

    @PostMapping("/register")
    public String register(@RequestParam String name, @RequestParam String phone,
                           @RequestParam String password, @RequestParam String confirmPassword,
                           @RequestParam(required = false) String next,
                           HttpSession session, Model model, RedirectAttributes ra) {
        try {
            if (!password.equals(confirmPassword)) {
                throw new IllegalArgumentException("Passwords do not match");
            }
            Customer customer = customerService.register(name, phone, password);
            session.setAttribute(SessionKeys.CUSTOMER_ID, customer.getId());
            ra.addFlashAttribute("success", "Registered! Sign in next time with your phone "
                    + customer.getPhone() + " (or " + customer.getCode() + ") and your password.");
            return "redirect:" + (CartController.isLocalPath(next) ? next : "/");
        } catch (StoreException | IllegalArgumentException e) {
            model.addAttribute("registerError", e.getMessage());
            model.addAttribute("name", name);
            model.addAttribute("phone", phone);
            model.addAttribute("next", next);
            return "login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionKeys.CUSTOMER_ID);
        return "redirect:/";
    }

    @GetMapping("/account/orders")
    public String myOrders(HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute(SessionKeys.CUSTOMER_ID);
        model.addAttribute("orders", orderService.getOrdersOf(customerId));
        return "account/orders";
    }

    @GetMapping("/account/orders/{id}")
    public String order(@PathVariable Long id, @RequestParam(required = false) String placed,
                        HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute(SessionKeys.CUSTOMER_ID);
        model.addAttribute("order", orderService.getCustomerOrder(customerId, id));
        model.addAttribute("placed", placed != null);
        return "account/order";
    }

    @PostMapping("/account/orders/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Long customerId = (Long) session.getAttribute(SessionKeys.CUSTOMER_ID);
        try {
            orderService.cancelOrder(customerId, id);
            ra.addFlashAttribute("success", "Order cancelled. The card payment will be refunded.");
        } catch (StoreException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account/orders/" + id;
    }
}
