package com.example.projectt.service;

import com.example.projectt.exception.CustomerNotFoundException;
import com.example.projectt.exception.DuplicateCustomerException;
import com.example.projectt.exception.InvalidCredentialsException;
import com.example.projectt.model.Customer;
import com.example.projectt.repository.CustomerRepository;
import com.example.projectt.security.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository repository;
    private final PasswordHasher passwordHasher;

    public CustomerService(CustomerRepository repository, PasswordHasher passwordHasher) {
        this.repository = repository;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public Customer register(String name, String phone, String password) {
        Customer customer = new Customer(name, phone); // validation happens in the setters
        Customer.validatePassword(password);
        if (repository.findByPhone(customer.getPhone()).isPresent()) {
            throw new DuplicateCustomerException(customer.getPhone());
        }
        customer.setPasswordHash(passwordHasher.hash(password));
        return repository.insert(customer);
    }

    /**
     * Signs a customer in. The login is the phone number or the customer number ("CUST-3" or "3").
     * Any mistake gives the same error, so it does not reveal which phones are registered.
     */
    public Customer login(String login, String password) {
        if (login == null || login.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Enter your login and password");
        }
        Customer customer = findByLogin(login.trim()).orElseThrow(InvalidCredentialsException::new);
        if (!passwordHasher.matches(password, customer.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return customer;
    }

    private Optional<Customer> findByLogin(String value) {
        String upper = value.toUpperCase();
        if (upper.matches("CUST-\\d{1,9}")) {
            return repository.findById(Long.parseLong(upper.substring(5)));
        }
        if (value.matches("\\d{1,6}")) {
            return repository.findById(Long.parseLong(value));
        }
        return repository.findByPhone(value);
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
