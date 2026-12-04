package com.findora.dto;

import com.findora.domain.enums.Role;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        String email,
        String phone,
        String studentId,
        Role role
) {
}
