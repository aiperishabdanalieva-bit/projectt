package com.example.projectt.controller.api;

import com.example.projectt.dto.api.CustomerRequest;
import com.example.projectt.dto.api.CustomerResponse;
import com.example.projectt.dto.api.OrderResponse;
import com.example.projectt.service.CustomerService;
import com.example.projectt.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerApiController {

    private final CustomerService customerService;
    private final OrderService orderService;

    public CustomerApiController(CustomerService customerService, OrderService orderService) {
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @GetMapping
    public List<CustomerResponse> list() {
        return customerService.getAllCustomers().stream().map(CustomerResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) {
        return CustomerResponse.from(customerService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse register(@RequestBody CustomerRequest request) {
        return CustomerResponse.from(customerService.register(request.name(), request.phone(), request.password()));
    }

    @GetMapping("/{id}/orders")
    public List<OrderResponse> orders(@PathVariable Long id) {
        customerService.getById(id);
        return orderService.getOrdersOf(id).stream().map(OrderResponse::from).toList();
    }
}
