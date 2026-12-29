package com.exam.common.security;

public record UserPrincipal(
        Long id,
        String email,
        String fullName,
        String role
) {
    public boolean isAdmin() {
        return "ROLE_ADMIN".equals(role);
    }

    public boolean isFaculty() {
        return "ROLE_FACULTY".equals(role);
    }

    public boolean isStudent() {
        return "ROLE_STUDENT".equals(role);
    }
}
