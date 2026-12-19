package com.example.projectt.controller.admin;

import com.example.projectt.service.CustomerService;
import com.example.projectt.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/customers")
public class AdminCustomerController {

    private final CustomerService customerService;
    private final OrderService orderService;

    public AdminCustomerController(CustomerService customerService, OrderService orderService) {
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("customers", customerService.getAllCustomers());
        model.addAttribute("orderCounts", customerService.getOrderCounts());
        model.addAttribute("activePage", "customers");
        return "admin/customers";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.getById(id));
        model.addAttribute("orders", orderService.getOrdersOf(id));
        model.addAttribute("activePage", "customers");
        return "admin/customer";
    }
}
