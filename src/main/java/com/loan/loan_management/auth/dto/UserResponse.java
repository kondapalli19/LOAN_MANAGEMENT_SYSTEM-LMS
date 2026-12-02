package com.loan.loan_management.auth.dto;

public record UserResponse(
        Long id,
        String username,
        String role
) {
}
