package com.findora.dto;

public record CategoryResponse(
        Long id,
        String name,
        Long parentId,
        String description
) {
}
