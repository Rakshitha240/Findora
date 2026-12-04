package com.findora.dto;

import com.findora.domain.enums.ItemStatus;
import com.findora.domain.enums.ItemType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ItemResponse(
        Long id,
        ItemType itemType,
        String title,
        String description,
        Long categoryId,
        String categoryName,
        String location,
        LocalDate dateReported,
        String imagePath,
        ItemStatus status,
        Long reporterId,
        String reporterName,
        LocalDateTime createdAt
) {
}
