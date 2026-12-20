package com.example.projectt.controller.api;

import com.example.projectt.dto.api.OrderRequest;
import com.example.projectt.dto.api.OrderResponse;
import com.example.projectt.model.OrderStatus;
import com.example.projectt.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderApiController {

    private final OrderService orderService;

    public OrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderResponse> list(@RequestParam(required = false) OrderStatus status) {
        return orderService.getOrdersByStatus(status).stream().map(OrderResponse::from).toList();
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return OrderResponse.from(orderService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@RequestBody OrderRequest r) {
        return OrderResponse.from(orderService.createOrder(r.customerId(), r.items(), r.deliveryOption(),
                r.region(), r.deliveryAddress(), r.cardNumber(), r.cardHolder(), r.expiryDate()));
    }

    @GetMapping("/queue")
    public List<OrderResponse> queue() {
        return orderService.getApprovalQueue().stream().map(OrderResponse::from).toList();
    }

    @PostMapping("/queue/next")
    public OrderResponse processNext(@RequestParam(defaultValue = "true") boolean accept) {
        return OrderResponse.from(orderService.processNextOrder(accept));
    }

    @PostMapping("/{id}/approve")
    public OrderResponse approve(@PathVariable Long id) {
        return OrderResponse.from(orderService.approveOrder(id));
    }

    @PostMapping("/{id}/reject")
    public OrderResponse reject(@PathVariable Long id) {
        return OrderResponse.from(orderService.rejectOrder(id));
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id, @RequestParam Long customerId) {
        return OrderResponse.from(orderService.cancelOrder(customerId, id));
    }
}
