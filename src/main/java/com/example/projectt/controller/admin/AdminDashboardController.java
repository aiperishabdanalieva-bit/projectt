package com.example.projectt.controller.admin;

import com.example.projectt.dto.DashboardStats;
import com.example.projectt.model.OrderStatus;
import com.example.projectt.model.ProductStatus;
import com.example.projectt.service.CustomerService;
import com.example.projectt.service.OrderService;
import com.example.projectt.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class AdminDashboardController {

    private final ProductService productService;
    private final OrderService orderService;
    private final CustomerService customerService;

    public AdminDashboardController(ProductService productService, OrderService orderService,
                                    CustomerService customerService) {
        this.productService = productService;
        this.orderService = orderService;
        this.customerService = customerService;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        Map<ProductStatus, Long> productCounts = productService.countByStatus();
        Map<OrderStatus, Long> orderCounts = orderService.countByStatus();
        int productTotal = productCounts.values().stream().mapToInt(Long::intValue).sum();
        int orderTotal = orderCounts.values().stream().mapToInt(Long::intValue).sum();

        model.addAttribute("stats", new DashboardStats(productTotal,
                productCounts.get(ProductStatus.IN_STOCK).intValue(),
                productCounts.get(ProductStatus.ACCEPTANCE).intValue(),
                customerService.getAllCustomers().size(), orderTotal,
                orderCounts.get(OrderStatus.PAID_WAITING_APPROVAL).intValue(),
                orderService.getRevenue()));
        model.addAttribute("productCounts", productCounts);
        model.addAttribute("orderCounts", orderCounts);
        model.addAttribute("categoryStats", productService.getAllCategoryStats());
        model.addAttribute("nextOrder", orderService.peekNextOrder());
        model.addAttribute("lowStock", productService.getLowStock(3));
        model.addAttribute("recentOrders", orderService.getAllOrders().stream().limit(5).toList());
        model.addAttribute("activePage", "dashboard");
        return "admin/dashboard";
    }
}
