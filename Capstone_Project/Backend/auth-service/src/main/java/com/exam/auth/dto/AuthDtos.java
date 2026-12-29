package com.exam.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 120, message = "Full name must be 2–120 characters")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password,

            String department,
            String rollNumber,
            String phone
    ) {}

    public record CreateUserRequest(
            @NotBlank(message = "Full name is required")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password,

            @NotBlank(message = "Role is required")
            String role,

            String department,
            String rollNumber,
            String phone
    ) {}

    public record UpdateUserRequest(
            @NotBlank(message = "Full name is required")
            String fullName,
            String department,
            String rollNumber,
            String phone,
            String role
    ) {}

    public record UserStatusRequest(Boolean active) {}

    public record UserDto(
            Long id,
            String fullName,
            String email,
            String role,
            String department,
            String rollNumber,
            String phone,
            Boolean active,
            LocalDateTime createdAt
    ) {}

    public record AuthResponse(
            String token,
            String tokenType,
            long expiresInMs,
            UserDto user
    ) {}

    public record AuditCreateRequest(
            Long userId,
            String userEmail,
            String userRole,
            String action,
            String entityType,
            Long entityId,
            String details
    ) {}
}
