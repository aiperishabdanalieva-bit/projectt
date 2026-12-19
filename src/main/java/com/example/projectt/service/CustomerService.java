package com.example.projectt.service;

import com.example.projectt.exception.CustomerNotFoundException;
import com.example.projectt.exception.DuplicateCustomerException;
import com.example.projectt.model.Customer;
import com.example.projectt.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Customer register(String name, String phone) {
        Customer customer = new Customer(name, phone); // validation happens in the setters
        if (repository.findByPhone(customer.getPhone()).isPresent()) {
            throw new DuplicateCustomerException(customer.getPhone());
        }
        return repository.insert(customer);
    }

    /**
     * Finds a returning customer by customer number ("CUST-3" or "3") or by phone number.
     */
    public Customer login(String idOrPhone) {
        if (idOrPhone == null || idOrPhone.isBlank()) {
            throw new IllegalArgumentException("Enter your customer ID or phone number");
        }
        String value = idOrPhone.trim();
        String upper = value.toUpperCase();
        if (upper.matches("CUST-\\d+")) {
            return getById(Long.parseLong(upper.substring(5)));
        }
        if (value.matches("\\d{1,6}")) {
            return getById(Long.parseLong(value));
        }
        return repository.findByPhone(value).orElseThrow(() -> new CustomerNotFoundException(value));
    }

    public Customer getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException("CUST-" + id));
    }

    public List<Customer> getAllCustomers() {
        return repository.findAll();
    }

    public Map<Long, Integer> getOrderCounts() {
        return repository.countOrdersPerCustomer();
    }
}
