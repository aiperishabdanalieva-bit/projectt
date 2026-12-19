package com.example.projectt.repository;

import com.example.projectt.model.Order;
import com.example.projectt.model.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order insert(Order order);
    Optional<Order> findById(Long id);
    List<Order> findAll();
    List<Order> findByCustomerId(Long customerId);
    /** Orders with the given status, oldest first (a FIFO queue for the manager). */
    List<Order> findByStatus(OrderStatus status);
    void updateStatus(Long id, OrderStatus status);
}
