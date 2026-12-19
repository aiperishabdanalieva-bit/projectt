package com.example.projectt.controller.admin;

import com.example.projectt.exception.StoreException;
import com.example.projectt.model.Order;
import com.example.projectt.model.OrderStatus;
import com.example.projectt.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) OrderStatus status, Model model) {
        model.addAttribute("orders", orderService.getOrdersByStatus(status));
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("counts", orderService.countByStatus());
        model.addAttribute("nextOrder", orderService.peekNextOrder());
        model.addAttribute("activePage", "orders");
        return "admin/orders";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getById(id));
        model.addAttribute("activePage", "orders");
        return "admin/order";
    }

    @PostMapping("/next")
    public String processNext(@RequestParam boolean accept, RedirectAttributes ra) {
        try {
            Order o = orderService.processNextOrder(accept);
            ra.addFlashAttribute("success", message(o));
        } catch (StoreException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("success", message(orderService.approveOrder(id)));
        } catch (StoreException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("success", message(orderService.rejectOrder(id)));
        } catch (StoreException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    private String message(Order o) {
        return o.getStatus() == OrderStatus.COMPLETED
                ? "Order " + o.getCode() + " approved (" + o.getStatus() + ")"
                : "Order " + o.getCode() + " rejected. Card payment refunded and goods returned to stock.";
    }
}
