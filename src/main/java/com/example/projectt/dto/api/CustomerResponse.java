package com.example.projectt.dto.api;

import com.example.projectt.model.Customer;

public record CustomerResponse(Long id, String code, String name, String phone) {

    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getCode(), c.getName(), c.getPhone());
    }
}
