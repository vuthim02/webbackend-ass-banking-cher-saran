package com.example.spring.service.implementation;

import com.example.spring.dto.customer.CustomerRequest;
import com.example.spring.dto.customer.CustomerResponse;
import com.example.spring.model.Customer;
import com.example.spring.exception.DuplicateResourceException;
import com.example.spring.exception.ResourceNotFoundException;
import com.example.spring.repository.CustomerRepository;
import com.example.spring.service.interfaces.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;

    @Override
    public List<CustomerResponse> getCustomers() {
        return customerRepository
                .findAll()
                .stream()
                .map(CustomerResponse::fromEntity)
                .toList();
    }

    @Override
    public CustomerResponse getCustomerById(Integer id) {
        return CustomerResponse.fromEntity(findOrFail(id));
    }

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.email().toLowerCase().trim())) {
            throw new DuplicateResourceException("Customer email already exists: " + request.email());
        }
        if (customerRepository.existsByPhoneNumber(request.phoneNumber().trim())) {
            throw new DuplicateResourceException("Customer phone number already exists: " + request.phoneNumber());
        }

        Customer customer = new Customer();
        customer.setFullName(request.fullName().trim());
        customer.setEmail(request.email().toLowerCase().trim());
        customer.setPhoneNumber(request.phoneNumber().trim());

        return CustomerResponse.fromEntity(customerRepository.save(customer));
    }

    @Override
    public CustomerResponse updateCustomer(Integer id, CustomerRequest request) {
        Customer existingCustomer = findOrFail(id);

        if (customerRepository.existsByEmailAndIdNot(request.email().toLowerCase().trim(), id)) {
            throw new DuplicateResourceException("Customer email already exists: " + request.email());
        }
        if (customerRepository.existsByPhoneNumberAndIdNot(request.phoneNumber().trim(), id)) {
            throw new DuplicateResourceException("Customer phone number already exists: " + request.phoneNumber());
        }
        existingCustomer.setFullName(request.fullName().trim());
        existingCustomer.setEmail(request.email().toLowerCase().trim());
        existingCustomer.setPhoneNumber(request.phoneNumber().trim());

        return CustomerResponse.fromEntity(customerRepository.save(existingCustomer));
    }

    @Override
    public void deleteCustomer(Integer id) {
        customerRepository.delete(findOrFail(id));
    }

    private Customer findOrFail(Integer id) {
        return customerRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Customer with id " + id + " was not found")
        );
    }
}
