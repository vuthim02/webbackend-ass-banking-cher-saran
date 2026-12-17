package com.example.spring.dto.customer;

import com.example.spring.model.Customer;

import java.time.Instant;

public record CustomerResponse(
        Integer id,
        String fullName,
        String email,
        String phoneNumber,
        Instant createdAt,
        Instant updatedAt) {

    public static CustomerResponse fromEntity(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}
