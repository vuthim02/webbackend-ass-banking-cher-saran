package com.example.spring.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(min = 4, max = 150, message = "Full name must be between 4 to 150 characters long.")
        String fullName,

        @Email(message = "Your email is invalid")
        String email,

        @Pattern(
                regexp = "^0\\d{8,9}$",
                message = "Invalid phone number format"
        )
        String phoneNumber
) {
}
