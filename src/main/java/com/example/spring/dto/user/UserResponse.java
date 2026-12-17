package com.example.spring.dto.user;

import com.example.spring.model.User;

import java.time.Instant;

public record UserResponse(
        Integer id,
        String full_name,
        String email,
        String phone_number,
        Instant created_at,
        Instant updated_at
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
