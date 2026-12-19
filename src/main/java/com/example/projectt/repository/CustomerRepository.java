package com.example.projectt.repository;

import com.example.projectt.model.Customer;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CustomerRepository {
    List<Customer> findAll();
    Optional<Customer> findById(Long id);
    Optional<Customer> findByPhone(String phone);
    Customer insert(Customer customer);
    /** customer id -> number of orders. */
    Map<Long, Integer> countOrdersPerCustomer();
}
