package com.findora.dto;

import com.findora.domain.enums.ItemStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @NotNull ItemStatus status
) {
}
