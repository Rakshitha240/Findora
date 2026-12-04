package com.findora.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
