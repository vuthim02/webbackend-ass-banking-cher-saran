package com.example.spring.dto.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record CustomerRequest(
        @NotBlank(message = "Full name field is required")
        @Size(min = 4, max = 255, message = "Full name must be between 4 to 255 characters")
        String fullName,

        @NotBlank(message = "Email field is required")
        @Email(message = "Your email is invalid")
        String email,

        @NotBlank(message = "Phone number field is required")
        @Pattern(
                regexp = "^0\\d{8,9}$",
                message = "Invalid phone number format"
        )
        String phoneNumber
) {
}
