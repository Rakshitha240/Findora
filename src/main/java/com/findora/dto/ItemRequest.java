package com.findora.dto;

import com.findora.domain.enums.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ItemRequest(
        @NotNull ItemType itemType,
        @NotBlank @Size(max = 160) String title,
        @Size(max = 2000) String description,
        @NotNull Long categoryId,
        @NotBlank @Size(max = 160) String location,
        LocalDate dateReported,
        @Size(max = 500) String imagePath
) {
}
