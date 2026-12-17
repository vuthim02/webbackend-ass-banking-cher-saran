package com.example.spring.controller;

import com.example.spring.dto.customer.CustomerRequest;
import com.example.spring.dto.customer.CustomerResponse;
import com.example.spring.service.interfaces.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    @GetMapping
    public List<CustomerResponse> index() {
        return customerService.getCustomers();
    }

    @GetMapping("/{id}")
    public CustomerResponse show(@PathVariable Integer id) {
        return customerService.getCustomerById(id);
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse store(@Valid @RequestBody CustomerRequest request) {
        return customerService.createCustomer(request);
    }

    @PatchMapping("/{id}/update")
    public CustomerResponse update(@PathVariable Integer id, @Valid @RequestBody CustomerRequest request) {
        return customerService.updateCustomer(id, request);
    }

    @DeleteMapping("/{id}/delete")
    public Map<String, String> delete(@PathVariable Integer id) {
        customerService.deleteCustomer(id);

        return Map.of(
                "status", "success",
                "message", "Customer has been deleted successfully!"
        );
    }
}
