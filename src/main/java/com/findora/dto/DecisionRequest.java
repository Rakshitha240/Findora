package com.findora.dto;

import jakarta.validation.constraints.NotNull;

public record DecisionRequest(
        @NotNull Boolean approved,
        String note
) {
}
