package com.example.spring.dto.account;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

public record AccountRequest(
        @NotBlank(message = "Account name is required.")
        @Size(min = 4, max = 255, message = "Account name must be between 4 and 255 characters")
        String accountName,

        @NotNull(message = "Balance is required")
        @DecimalMin(value = "0.00", message = "Balance cannot be negative")
        BigDecimal balance) {
}
